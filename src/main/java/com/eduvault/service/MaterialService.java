package com.eduvault.service;

import com.eduvault.dao.CourseDao;
import com.eduvault.dao.MaterialDao;
import com.eduvault.dao.MaterialReportDao;
import com.eduvault.dao.ReviewDelegationDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.User;
import com.eduvault.util.Db;
import com.eduvault.util.MaterialStorage;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Coordinates material submissions, file validation, review workflow, delegations, downloads, and reports.
 */
public class MaterialService {
    private final MaterialDao materialDao = new MaterialDao();
    private final MaterialReportDao reportDao = new MaterialReportDao();
    private final ReviewDelegationDao delegationDao = new ReviewDelegationDao();
    private final CourseDao courseDao = new CourseDao();
    private final UserDao userDao = new UserDao();
    private final StructureDao writer = new StructureDao();
    private final MaterialStorage storage = new MaterialStorage();

    public record DownloadPayload(Path file, String mimeType, String downloadFilename, long sizeBytes) {
    }

    public List<Map<String, Object>> listCoursesForSubmission() throws SQLException {
        try (Connection c = Db.getConnection()) {
            return courseDao.findAll(c).stream()
                    .filter(row -> Boolean.TRUE.equals(row.get("active")))
                    .toList();
        }
    }

    public int submit(int actorId, String courseIdParam, String typeParam, String title, String description,
                      Part filePart, String driveUrl, String externalUrl,
                      String academicYear, String examSemesterParam, ServletContext context)
            throws SQLException, IOException {
        int courseId = parsePositiveId(courseIdParam, "Course");
        String type = parseType(typeParam);
        String cleanTitle = text(title);
        if (cleanTitle.length() < 2 || cleanTitle.length() > 200) {
            throw new AuthException("Title must be between 2 and 200 characters.");
        }
        String cleanDesc = blankToNull(description);
        String cleanDrive = validateHttpUrl(driveUrl, "Drive URL");
        String cleanExternal = validateHttpUrl(externalUrl, "External URL");
        String cleanYear = validateAcademicYear(academicYear);
        Integer cleanSem = parseOptionalSemester(examSemesterParam);

        boolean hasFilePart = filePart != null
                && filePart.getSubmittedFileName() != null
                && !filePart.getSubmittedFileName().isBlank();
        if ("VIDEO_LINK".equals(type)) {
            if (hasFilePart || cleanDrive != null) {
                throw new AuthException("VIDEO_LINK submissions cannot include an uploaded file or Drive URL; provide an external URL only.");
            }
            if (cleanExternal == null) {
                throw new AuthException("VIDEO_LINK submissions require an external URL.");
            }
        } else if (!hasFilePart && cleanDrive == null && cleanExternal == null) {
            throw new AuthException("Provide an uploaded file, Drive URL, or external URL.");
        }

        if (hasFilePart && filePart.getSize() == 0) {
            throw new AuthException("Uploaded file is empty.");
        }

        MaterialStorage.StoredFile stored = null;
        if (hasFilePart) {
            stored = storage.storePart(filePart, context);
        }

        try (Connection c = Db.getConnection()) {
            courseDao.findById(c, courseId)
                    .orElseThrow(() -> new AuthException("Selected course was not found.", 404));

            if (stored != null && materialDao.findDuplicateBySha256(c, courseId, stored.sha256()).isPresent()) {
                storage.deleteQuietly(stored.storedPath());
                throw new AuthException("A file with the exact same content (SHA-256) already exists for this course.");
            }

            c.setAutoCommit(false);
            try {
                int id = materialDao.insert(
                        c, courseId, type, cleanTitle, cleanDesc,
                        stored != null ? stored.storedPath() : null,
                        stored != null ? stored.originalFilename() : null,
                        stored != null ? stored.mimeType() : null,
                        stored != null ? stored.sizeBytes() : null,
                        stored != null ? stored.sha256() : null,
                        cleanDrive, cleanExternal, cleanYear, cleanSem, actorId);
                finish(c, actorId, "material.submit", "material", id, type + " - " + cleanTitle);
                return id;
            } catch (SQLException | RuntimeException e) {
                if (stored != null) {
                    storage.deleteQuietly(stored.storedPath());
                }
                throw fail(c, e, "A duplicate upload already exists for this course.");
            }
        } catch (SQLException | RuntimeException e) {
            if (stored != null) {
                storage.deleteQuietly(stored.storedPath());
            }
            throw e;
        }
    }

    public List<Map<String, Object>> mySubmissions(int actorId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return materialDao.listBySubmitter(c, actorId);
        }
    }

    public Map<String, List<Map<String, Object>>> approvedByCourseGrouped(int courseId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return materialDao.listApprovedByCourseGrouped(c, courseId);
        }
    }

    public List<Map<String, Object>> searchApproved(String query) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return materialDao.searchApproved(c, query);
        }
    }

    public Map<String, Object> getForView(int actorId, List<Assignment> actor, int materialId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = materialDao.findById(c, materialId)
                    .orElseThrow(() -> new AuthException("Material not found.", 404));
            String status = String.valueOf(row.get("status"));
            if ("APPROVED".equals(status) || "DEPRECATED".equals(status)) {
                return row;
            }
            int submittedBy = ((Number) row.get("submittedBy")).intValue();
            if (submittedBy == actorId) {
                return row;
            }
            int collegeId = ((Number) row.get("collegeId")).intValue();
            int deptId = ((Number) row.get("departmentId")).intValue();
            int courseId = ((Number) row.get("courseId")).intValue();
            boolean inScope = StructureService.isSystemAdmin(actor)
                    || Policy.holds(actor, Role.COLLEGE_ADMIN, collegeId)
                    || Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId)
                    || delegationDao.isDelegatedForCourse(c, courseId, actorId);
            if (!inScope) {
                throw AuthException.forbidden("You do not have permission to view this submission.");
            }
            return row;
        }
    }

    public DownloadPayload prepareDownload(int actorId, List<Assignment> actor,
                                           String materialIdParam, ServletContext context) throws SQLException {
        int id = parsePositiveId(materialIdParam, "Material");
        storage.ensureSafeStorageLocation(context);
        Map<String, Object> row = getForView(actorId, actor, id);
        String storedPath = (String) row.get("storedPath");
        Path file = storage.resolveForDownload(storedPath);
        String mime = (String) row.get("mimeType");
        if (mime == null || mime.isBlank()) {
            mime = "application/octet-stream";
        }
        String downloadName = MaterialStorage.sanitizeDownloadFilename((String) row.get("originalFilename"));
        long size = row.get("sizeBytes") instanceof Number n ? n.longValue() : file.toFile().length();
        return new DownloadPayload(file, mime, downloadName, size);
    }

    public Map<String, Object> reviewOverview(int actorId, List<Assignment> actor) throws SQLException {
        try (Connection c = Db.getConnection()) {
            boolean systemAdmin = StructureService.isSystemAdmin(actor);
            Set<Integer> collegeIds = scopeIds(actor, Role.COLLEGE_ADMIN);
            Set<Integer> deptIds = scopeIds(actor, Role.DEPARTMENT_DEAN);
            Set<Integer> delegatedCourses = delegationDao.delegatedCourseIds(c, actorId);

            List<Map<String, Object>> scopedMaterials = materialDao.listAllForScope(
                    c, systemAdmin, collegeIds, deptIds, delegatedCourses);

            for (Map<String, Object> m : scopedMaterials) {
                int deptId = ((Number) m.get("departmentId")).intValue();
                int courseId = ((Number) m.get("courseId")).intValue();
                int submittedBy = ((Number) m.get("submittedBy")).intValue();
                String type = String.valueOf(m.get("type"));
                boolean isDean = deptIds.contains(deptId);
                boolean isDelegated = delegatedCourses.contains(courseId);
                boolean canApproveReject = submittedBy != actorId
                        && (isDean || (isDelegated && !"OFFICIAL_MODULE".equals(type)));
                m.put("canApproveReject", canApproveReject);
                m.put("canDeanManage", isDean);
            }

            List<Map<String, Object>> pendingItems = scopedMaterials.stream()
                    .filter(m -> "PENDING".equals(m.get("status")))
                    .toList();
            List<Map<String, Object>> managedItems = scopedMaterials.stream()
                    .filter(m -> "APPROVED".equals(m.get("status")) || "DEPRECATED".equals(m.get("status")))
                    .toList();

            List<Map<String, Object>> openReports = reportDao.listOpenForScope(c, systemAdmin, collegeIds, deptIds);
            for (Map<String, Object> r : openReports) {
                int deptId = ((Number) r.get("departmentId")).intValue();
                int collegeId = ((Number) r.get("collegeId")).intValue();
                boolean isDean = deptIds.contains(deptId);
                r.put("canDeprecate", isDean);
                r.put("canDismiss", isDean || systemAdmin || collegeIds.contains(collegeId));
            }

            List<Map<String, Object>> delegations = delegationDao.listForScope(c, systemAdmin, collegeIds, deptIds);
            List<Map<String, Object>> deanCourses = courseDao.findAll(c).stream()
                    .filter(co -> deptIds.contains(((Number) co.get("departmentId")).intValue()))
                    .toList();

            Map<String, Object> model = new LinkedHashMap<>();
            model.put("pendingItems", pendingItems);
            model.put("managedItems", managedItems);
            model.put("openReports", openReports);
            model.put("delegations", delegations);
            model.put("deanCourses", deanCourses);
            model.put("isDean", !deptIds.isEmpty());
            model.put("isAdmin", systemAdmin || !collegeIds.isEmpty());
            model.put("isDelegatedInstructor", !delegatedCourses.isEmpty());
            return model;
        }
    }

    public void reviewDecision(int actorId, List<Assignment> actor, String materialIdParam,
                               boolean approve, String reviewNote) throws SQLException {
        int materialId = parsePositiveId(materialIdParam, "Material");
        String note = blankToNull(reviewNote);
        if (!approve && note == null) {
            throw new AuthException("A review note is required when rejecting a submission.");
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = materialDao.findById(c, materialId)
                    .orElseThrow(() -> new AuthException("Material not found.", 404));
            if (!"PENDING".equals(row.get("status"))) {
                throw new AuthException("Only PENDING materials can be reviewed.");
            }
            int submittedBy = ((Number) row.get("submittedBy")).intValue();
            if (submittedBy == actorId) {
                throw AuthException.forbidden("You cannot review your own submission.");
            }
            int deptId = ((Number) row.get("departmentId")).intValue();
            int courseId = ((Number) row.get("courseId")).intValue();
            String type = String.valueOf(row.get("type"));

            boolean isDean = Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId);
            if (!isDean) {
                if (!delegationDao.isDelegatedForCourse(c, courseId, actorId)) {
                    throw AuthException.forbidden("You do not have review permission for this course.");
                }
                if ("OFFICIAL_MODULE".equals(type)) {
                    throw AuthException.forbidden("Only the department dean can approve or reject OFFICIAL_MODULE.");
                }
            }

            String newStatus = approve ? "APPROVED" : "REJECTED";
            boolean official = approve && "OFFICIAL_MODULE".equals(type) && isDean;

            c.setAutoCommit(false);
            try {
                int updated = materialDao.updateReviewDecision(c, materialId, newStatus, official, actorId, note);
                if (updated == 0) {
                    throw new AuthException("Material is no longer pending.");
                }
                finish(c, actorId, approve ? "material.approve" : "material.reject",
                        "material", materialId, String.valueOf(row.get("title")));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not update review decision.");
            }
        }
    }

    public void markOfficial(int actorId, List<Assignment> actor, String materialIdParam) throws SQLException {
        int materialId = parsePositiveId(materialIdParam, "Material");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = materialDao.findById(c, materialId)
                    .orElseThrow(() -> new AuthException("Material not found.", 404));
            int deptId = ((Number) row.get("departmentId")).intValue();
            if (!Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId)) {
                throw AuthException.forbidden("Only the department dean can mark material as official.");
            }
            if (!"APPROVED".equals(row.get("status"))) {
                throw new AuthException("Only APPROVED materials can be marked official.");
            }
            c.setAutoCommit(false);
            try {
                materialDao.updateStatusAndOfficial(c, materialId, "APPROVED", true, actorId);
                finish(c, actorId, "material.mark_official", "material", materialId, String.valueOf(row.get("title")));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not mark material official.");
            }
        }
    }

    public void deprecate(int actorId, List<Assignment> actor, String materialIdParam) throws SQLException {
        changeLifecycleStatus(actorId, actor, materialIdParam, "APPROVED", "DEPRECATED", "material.deprecate");
    }

    public void restore(int actorId, List<Assignment> actor, String materialIdParam) throws SQLException {
        changeLifecycleStatus(actorId, actor, materialIdParam, "DEPRECATED", "APPROVED", "material.restore");
    }

    private void changeLifecycleStatus(int actorId, List<Assignment> actor, String materialIdParam,
                                       String expectedCurrent, String nextStatus, String logAction)
            throws SQLException {
        int materialId = parsePositiveId(materialIdParam, "Material");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = materialDao.findById(c, materialId)
                    .orElseThrow(() -> new AuthException("Material not found.", 404));
            int deptId = ((Number) row.get("departmentId")).intValue();
            if (!Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId)) {
                throw AuthException.forbidden("Only the department dean can change material lifecycle status.");
            }
            if (!expectedCurrent.equals(row.get("status"))) {
                throw new AuthException("Material must be " + expectedCurrent + " to transition to " + nextStatus + ".");
            }
            boolean keepOfficial = Boolean.TRUE.equals(row.get("isOfficial"));
            c.setAutoCommit(false);
            try {
                materialDao.updateStatusAndOfficial(c, materialId, nextStatus, keepOfficial, actorId);
                finish(c, actorId, logAction, "material", materialId, String.valueOf(row.get("title")));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not update material status.");
            }
        }
    }

    public int grantDelegation(int actorId, List<Assignment> actor, String courseIdParam, String email)
            throws SQLException {
        int courseId = parsePositiveId(courseIdParam, "Course");
        String targetEmail = text(email).toLowerCase(Locale.ROOT);
        if (targetEmail.isEmpty()) {
            throw new AuthException("Instructor email is required.");
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> course = courseDao.findById(c, courseId)
                    .orElseThrow(() -> new AuthException("Course not found.", 404));
            int deptId = ((Number) course.get("departmentId")).intValue();
            if (!Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId)) {
                throw AuthException.forbidden("Only the department dean can delegate course review.");
            }
            User target = userDao.findByEmail(c, targetEmail)
                    .orElseThrow(() -> new AuthException("No account found with that email."));
            if (!target.active() || !target.emailVerified()) {
                throw new AuthException("Only active, email-verified accounts can be delegated.");
            }
            if (!delegationDao.holdsInstructorOnCourse(c, courseId, target.id())) {
                throw new AuthException("User must hold the instructor role on an offering of this course before delegation.");
            }
            c.setAutoCommit(false);
            try {
                int id = delegationDao.grant(c, courseId, target.id(), actorId);
                finish(c, actorId, "delegation.grant", "course", courseId,
                        course.get("code") + " -> " + target.email());
                return id;
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "This instructor is already delegated for that course.");
            }
        }
    }

    public void revokeDelegation(int actorId, List<Assignment> actor, String delegationIdParam) throws SQLException {
        int delegationId = parsePositiveId(delegationIdParam, "Delegation");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = delegationDao.findById(c, delegationId)
                    .orElseThrow(() -> new AuthException("Delegation not found.", 404));
            int deptId = ((Number) row.get("departmentId")).intValue();
            if (!Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId)) {
                throw AuthException.forbidden("Only the department dean can revoke course delegation.");
            }
            c.setAutoCommit(false);
            try {
                delegationDao.revoke(c, delegationId);
                finish(c, actorId, "delegation.revoke", "course",
                        ((Number) row.get("courseId")).intValue(),
                        row.get("courseCode") + " -> " + row.get("instructorEmail"));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not revoke delegation.");
            }
        }
    }

    public int reportMaterial(int actorId, String materialIdParam, String reason) throws SQLException {
        int materialId = parsePositiveId(materialIdParam, "Material");
        String cleanReason = text(reason);
        if (cleanReason.length() < 3 || cleanReason.length() > 1000) {
            throw new AuthException("Report reason must be between 3 and 1000 characters.");
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = materialDao.findById(c, materialId)
                    .orElseThrow(() -> new AuthException("Material not found.", 404));
            if (!"APPROVED".equals(row.get("status"))) {
                throw new AuthException("Only APPROVED materials can be reported.");
            }
            c.setAutoCommit(false);
            try {
                int reportId = reportDao.insert(c, materialId, actorId, cleanReason);
                finish(c, actorId, "material.report", "material", materialId, cleanReason);
                return reportId;
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not submit report.");
            }
        }
    }

    public void resolveReport(int actorId, List<Assignment> actor, String reportIdParam, boolean deprecateMaterial)
            throws SQLException {
        int reportId = parsePositiveId(reportIdParam, "Report");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> report = reportDao.findById(c, reportId)
                    .orElseThrow(() -> new AuthException("Report not found.", 404));
            if (Boolean.TRUE.equals(report.get("resolved"))) {
                throw new AuthException("That report is already resolved.");
            }
            int deptId = ((Number) report.get("departmentId")).intValue();
            int collegeId = ((Number) report.get("collegeId")).intValue();
            int materialId = ((Number) report.get("materialId")).intValue();

            boolean isDean = Policy.holds(actor, Role.DEPARTMENT_DEAN, deptId);
            boolean isAdminInScope = StructureService.isSystemAdmin(actor)
                    || Policy.holds(actor, Role.COLLEGE_ADMIN, collegeId);

            if (deprecateMaterial) {
                if (!isDean) {
                    throw AuthException.forbidden("Only the department dean can deprecate material from a report.");
                }
            } else if (!isDean && !isAdminInScope) {
                throw AuthException.forbidden("You do not have permission to handle this report.");
            }

            c.setAutoCommit(false);
            try {
                reportDao.resolve(c, reportId, actorId);
                if (deprecateMaterial && "APPROVED".equals(report.get("materialStatus"))) {
                    boolean keepOfficial = Boolean.TRUE.equals(report.get("materialOfficial"));
                    materialDao.updateStatusAndOfficial(c, materialId, "DEPRECATED", keepOfficial, actorId);
                    writer.execute(c,
                            "INSERT INTO activity_logs (user_id, action, target_type, target_id, details) VALUES (?, ?, ?, ?, ?)",
                            actorId, "material.deprecate", "material", materialId,
                            "Deprecated via report #" + reportId);
                }
                finish(c, actorId, "material.report.resolve", "material", materialId,
                        (deprecateMaterial ? "deprecated: " : "dismissed: ") + report.get("materialTitle"));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not resolve report.");
            }
        }
    }

    private void finish(Connection c, int actorId, String action, String targetType, int targetId, String details)
            throws SQLException {
        writer.execute(c,
                "INSERT INTO activity_logs (user_id, action, target_type, target_id, details) VALUES (?, ?, ?, ?, ?)",
                actorId, action, targetType, targetId, details);
        c.commit();
    }

    private static SQLException fail(Connection c, Exception e, String duplicate) throws SQLException {
        c.rollback();
        if (e instanceof SQLIntegrityConstraintViolationException) {
            throw new AuthException(duplicate);
        }
        if (e instanceof IllegalArgumentException iae) {
            throw new AuthException(iae.getMessage());
        }
        if (e instanceof RuntimeException r) {
            throw r;
        }
        return (SQLException) e;
    }

    private static Set<Integer> scopeIds(List<Assignment> actor, Role role) {
        Set<Integer> ids = new LinkedHashSet<>();
        for (Assignment a : actor) {
            if (a.role() == role) {
                ids.add(a.scope().id());
            }
        }
        return ids;
    }

    private static String parseType(String type) {
        try {
            return MaterialDao.normalizeType(type);
        } catch (IllegalArgumentException e) {
            throw new AuthException(e.getMessage());
        }
    }

    private static int parsePositiveId(String raw, String label) {
        try {
            int val = Integer.parseInt(text(raw));
            if (val > 0) {
                return val;
            }
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new AuthException(label + " is missing or invalid.");
    }

    private static String validateHttpUrl(String raw, String label) {
        String clean = blankToNull(raw);
        if (clean == null) {
            return null;
        }
        if (clean.length() > 1000) {
            throw new AuthException(label + " must be at most 1000 characters.");
        }
        String lower = clean.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw new AuthException(label + " must start with http:// or https://.");
        }
        return clean;
    }

    private static String validateAcademicYear(String raw) {
        String clean = blankToNull(raw);
        if (clean == null) {
            return null;
        }
        if (!clean.matches("\\d{4}/\\d{4}")
                || Integer.parseInt(clean.substring(5)) != Integer.parseInt(clean.substring(0, 4)) + 1) {
            throw new AuthException("Academic year must look like 2025/2026.");
        }
        return clean;
    }

    private static Integer parseOptionalSemester(String raw) {
        String clean = blankToNull(raw);
        if (clean == null) {
            return null;
        }
        try {
            int sem = Integer.parseInt(clean);
            if (sem == 1 || sem == 2) {
                return sem;
            }
        } catch (NumberFormatException ignored) {
            // reported below
        }
        throw new AuthException("Exam semester must be 1 or 2.");
    }

    private static String text(String value) {
        return value == null ? "" : value.strip();
    }

    private static String blankToNull(String value) {
        String trimmed = text(value);
        return trimmed.isEmpty() ? null : trimmed;
    }
}
