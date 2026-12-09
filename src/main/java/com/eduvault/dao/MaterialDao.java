package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * JDBC data access for academic materials and review states.
 */
public class MaterialDao {

    public static final Set<String> TYPES = Set.of(
            "OFFICIAL_MODULE", "THIRD_PARTY_NOTES", "PAST_MID_EXAM", "PAST_FINAL_EXAM", "VIDEO_LINK");
    public static final Set<String> STATUSES = Set.of(
            "PENDING", "APPROVED", "REJECTED", "DEPRECATED");

    private static final String BASE_SELECT = """
            SELECT m.id, m.course_id, c.code AS course_code, c.title AS course_title,
                   c.department_id, d.code AS department_code, d.college_id,
                   m.type, m.title, m.description, m.status, m.is_official,
                   m.stored_path, m.original_filename, m.mime_type, m.size_bytes, m.sha256,
                   m.drive_url, m.external_url, m.academic_year, m.exam_semester,
                   m.submitted_by, su.full_name AS submitter_name, su.email AS submitter_email,
                   m.submitted_at, m.reviewed_by, ru.full_name AS reviewer_name,
                   m.reviewed_at, m.review_note, m.created_at, m.updated_at
            FROM materials m
            JOIN courses c ON c.id = m.course_id
            JOIN departments d ON d.id = c.department_id
            JOIN users su ON su.id = m.submitted_by
            LEFT JOIN users ru ON ru.id = m.reviewed_by
            """;

    public static String normalizeType(String type) {
        String norm = type == null ? "" : type.strip().toUpperCase(Locale.ROOT);
        if (!TYPES.contains(norm)) {
            throw new IllegalArgumentException("Unsupported material type.");
        }
        return norm;
    }

    public static String normalizeStatus(String status) {
        String norm = status == null ? "" : status.strip().toUpperCase(Locale.ROOT);
        if (!STATUSES.contains(norm)) {
            throw new IllegalArgumentException("Unsupported material status.");
        }
        return norm;
    }

    public int insert(Connection c, int courseId, String type, String title, String description,
                      String storedPath, String originalFilename, String mimeType, Long sizeBytes, String sha256,
                      String driveUrl, String externalUrl, String academicYear, Integer examSemester,
                      int submittedBy) throws SQLException {
        if (courseId <= 0 || submittedBy <= 0) {
            throw new IllegalArgumentException("Course and submitter are required.");
        }
        String normType = normalizeType(type);
        String cleanTitle = title == null ? "" : title.strip();
        if (cleanTitle.length() < 2 || cleanTitle.length() > 200) {
            throw new IllegalArgumentException("Title must be between 2 and 200 characters.");
        }
        String cleanDesc = blankToNull(description);
        String cleanStored = blankToNull(storedPath);
        String cleanOrig = blankToNull(originalFilename);
        String cleanMime = blankToNull(mimeType);
        String cleanSha = blankToNull(sha256);
        String cleanDrive = blankToNull(driveUrl);
        String cleanExt = blankToNull(externalUrl);
        String cleanYear = blankToNull(academicYear);
        if (cleanStored == null && cleanDrive == null && cleanExt == null) {
            throw new IllegalArgumentException("Provide a file upload, Drive URL, or external URL.");
        }
        if ("VIDEO_LINK".equals(normType) && (cleanExt == null || cleanStored != null || cleanDrive != null)) {
            throw new IllegalArgumentException("VIDEO_LINK submissions must provide an external URL only (no file upload).");
        }
        if (examSemester != null && examSemester != 1 && examSemester != 2) {
            throw new IllegalArgumentException("Exam semester must be 1 or 2.");
        }

        String sql = """
                INSERT INTO materials (
                    course_id, type, title, description, status, is_official,
                    stored_path, original_filename, mime_type, size_bytes, sha256,
                    drive_url, external_url, academic_year, exam_semester, submitted_by
                ) VALUES (?, ?, ?, ?, 'PENDING', FALSE, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setString(2, normType);
            ps.setString(3, cleanTitle);
            setNullableString(ps, 4, cleanDesc);
            setNullableString(ps, 5, cleanStored);
            setNullableString(ps, 6, cleanOrig);
            setNullableString(ps, 7, cleanMime);
            if (sizeBytes == null) {
                ps.setNull(8, Types.BIGINT);
            } else {
                ps.setLong(8, sizeBytes);
            }
            setNullableString(ps, 9, cleanSha);
            setNullableString(ps, 10, cleanDrive);
            setNullableString(ps, 11, cleanExt);
            setNullableString(ps, 12, cleanYear);
            if (examSemester == null) {
                ps.setNull(13, Types.INTEGER);
            } else {
                ps.setInt(13, examSemester);
            }
            ps.setInt(14, submittedBy);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating material failed: no generated ID returned.");
    }

    /**
     * Bulk-import hook for system-indexed Drive modules (e.g. DBU - Modules).
     * Idempotent per (courseId, driveUrl): returns existing ID if already imported.
     */
    public int importOfficial(Connection c, int courseId, String title, String description,
                              String driveUrl, int actorId) throws SQLException {
        if (courseId <= 0 || actorId <= 0) {
            throw new IllegalArgumentException("Course and actor are required.");
        }
        String cleanTitle = title == null ? "" : title.strip();
        String cleanDrive = blankToNull(driveUrl);
        if (cleanTitle.length() < 2 || cleanTitle.length() > 200 || cleanDrive == null) {
            throw new IllegalArgumentException("Valid title and Drive URL are required.");
        }
        String checkSql = "SELECT id FROM materials WHERE course_id = ? AND drive_url = ? AND type = 'OFFICIAL_MODULE' LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(checkSql)) {
            ps.setInt(1, courseId);
            ps.setString(2, cleanDrive);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        String sql = """
                INSERT INTO materials (
                    course_id, type, title, description, status, is_official,
                    drive_url, submitted_by, reviewed_by, reviewed_at
                ) VALUES (?, 'OFFICIAL_MODULE', ?, ?, 'APPROVED', TRUE, ?, ?, ?, UTC_TIMESTAMP())
                """;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setString(2, cleanTitle);
            setNullableString(ps, 3, blankToNull(description));
            ps.setString(4, cleanDrive);
            ps.setInt(5, actorId);
            ps.setInt(6, actorId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Importing official module failed: no generated ID returned.");
    }

    public Optional<Map<String, Object>> findById(Connection c, int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE m.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public Optional<Integer> findDuplicateBySha256(Connection c, int courseId, String sha256) throws SQLException {
        String cleanSha = blankToNull(sha256);
        if (cleanSha == null) {
            return Optional.empty();
        }
        String sql = "SELECT id FROM materials WHERE course_id = ? AND sha256 = ? LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setString(2, cleanSha);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    public List<Map<String, Object>> listApprovedByCourse(Connection c, int courseId) throws SQLException {
        String sql = BASE_SELECT + """
                 WHERE m.course_id = ? AND m.status IN ('APPROVED', 'DEPRECATED')
                 ORDER BY m.status ASC, m.is_official DESC, m.type, m.created_at DESC
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public Map<String, List<Map<String, Object>>> listApprovedByCourseGrouped(
            Connection c, int courseId) throws SQLException {
        Map<String, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> row : listApprovedByCourse(c, courseId)) {
            String type = String.valueOf(row.get("type"));
            grouped.computeIfAbsent(type, k -> new ArrayList<>()).add(row);
        }
        return grouped;
    }

    public List<Map<String, Object>> searchApproved(Connection c, String query) throws SQLException {
        String trimmed = query == null ? "" : query.strip();
        if (trimmed.isEmpty()) {
            String sql = BASE_SELECT + """
                     WHERE m.status IN ('APPROVED', 'DEPRECATED')
                     ORDER BY m.status ASC, c.code, m.is_official DESC, m.created_at DESC
                     LIMIT 100
                    """;
            try (PreparedStatement ps = c.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
        String escaped = trimmed
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        String pattern = "%" + escaped + "%";
        String sql = BASE_SELECT + """
                 WHERE m.status IN ('APPROVED', 'DEPRECATED')
                   AND (m.title LIKE ? ESCAPE '\\\\' OR c.code LIKE ? ESCAPE '\\\\' OR c.title LIKE ? ESCAPE '\\\\')
                 ORDER BY m.status ASC, c.code, m.is_official DESC, m.created_at DESC
                 LIMIT 100
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public List<Map<String, Object>> listBySubmitter(Connection c, int userId) throws SQLException {
        String sql = BASE_SELECT + " WHERE m.submitted_by = ? ORDER BY m.submitted_at DESC, m.id DESC";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public List<Map<String, Object>> listBySubmitter(Connection c, int userId, int limit) throws SQLException {
        String sql = BASE_SELECT + " WHERE m.submitted_by = ? ORDER BY m.submitted_at DESC, m.id DESC LIMIT ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, Math.max(1, Math.min(limit, 100)));
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public List<Map<String, Object>> listNewestApproved(Connection c, int limit) throws SQLException {
        String sql = BASE_SELECT + """
                 WHERE m.status = 'APPROVED'
                 ORDER BY COALESCE(m.reviewed_at, m.created_at) DESC, m.id DESC
                 LIMIT ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, Math.min(limit, 50)));
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public List<Map<String, Object>> listAllForScope(
            Connection c, boolean systemAdmin, Set<Integer> collegeIds,
            Set<Integer> departmentIds, Set<Integer> delegatedCourseIds) throws SQLException {
        if (!systemAdmin && collegeIds.isEmpty() && departmentIds.isEmpty() && delegatedCourseIds.isEmpty()) {
            return List.of();
        }
        String sql = BASE_SELECT + " ORDER BY FIELD(m.status, 'PENDING', 'APPROVED', 'DEPRECATED', 'REJECTED'), m.submitted_at DESC, m.id DESC";
        List<Map<String, Object>> all;
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            all = readRows(rs);
        }
        if (systemAdmin) {
            return all;
        }
        List<Map<String, Object>> filtered = new ArrayList<>();
        for (Map<String, Object> row : all) {
            int collegeId = ((Number) row.get("collegeId")).intValue();
            int deptId = ((Number) row.get("departmentId")).intValue();
            int courseId = ((Number) row.get("courseId")).intValue();
            if (collegeIds.contains(collegeId) || departmentIds.contains(deptId) || delegatedCourseIds.contains(courseId)) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    public int updateReviewDecision(Connection c, int materialId, String newStatus, boolean isOfficial,
                                    int reviewerId, String reviewNote) throws SQLException {
        String normStatus = normalizeStatus(newStatus);
        String sql = """
                UPDATE materials
                SET status = ?, is_official = ?, reviewed_by = ?, reviewed_at = UTC_TIMESTAMP(), review_note = ?
                WHERE id = ? AND status = 'PENDING'
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normStatus);
            ps.setBoolean(2, isOfficial);
            ps.setInt(3, reviewerId);
            setNullableString(ps, 4, blankToNull(reviewNote));
            ps.setInt(5, materialId);
            return ps.executeUpdate();
        }
    }

    public int updateStatusAndOfficial(Connection c, int materialId, String newStatus,
                                       boolean isOfficial, int actorId) throws SQLException {
        String normStatus = normalizeStatus(newStatus);
        String sql = """
                UPDATE materials
                SET status = ?, is_official = ?, reviewed_by = ?, reviewed_at = UTC_TIMESTAMP()
                WHERE id = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normStatus);
            ps.setBoolean(2, isOfficial);
            ps.setInt(3, actorId);
            ps.setInt(4, materialId);
            return ps.executeUpdate();
        }
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            String type = rs.getString("type");
            String status = rs.getString("status");
            boolean isOfficial = rs.getBoolean("is_official");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getInt("id"));
            row.put("courseId", rs.getInt("course_id"));
            row.put("courseCode", rs.getString("course_code"));
            row.put("courseTitle", rs.getString("course_title"));
            row.put("departmentId", rs.getInt("department_id"));
            row.put("departmentCode", rs.getString("department_code"));
            row.put("collegeId", rs.getInt("college_id"));
            row.put("type", type);
            row.put("title", rs.getString("title"));
            row.put("description", rs.getString("description"));
            row.put("status", status);
            row.put("isOfficial", isOfficial);
            row.put("unofficial", !isOfficial && ("THIRD_PARTY_NOTES".equals(type)
                    || "PAST_MID_EXAM".equals(type) || "PAST_FINAL_EXAM".equals(type)));
            row.put("pastMaterial", "PAST_MID_EXAM".equals(type) || "PAST_FINAL_EXAM".equals(type));
            row.put("storedPath", rs.getString("stored_path"));
            row.put("originalFilename", rs.getString("original_filename"));
            row.put("mimeType", rs.getString("mime_type"));
            row.put("sizeBytes", rs.getObject("size_bytes"));
            row.put("sha256", rs.getString("sha256"));
            row.put("driveUrl", rs.getString("drive_url"));
            row.put("externalUrl", rs.getString("external_url"));
            row.put("academicYear", rs.getString("academic_year"));
            row.put("examSemester", rs.getObject("exam_semester"));
            row.put("submittedBy", rs.getInt("submitted_by"));
            row.put("submitterName", rs.getString("submitter_name"));
            row.put("submitterEmail", rs.getString("submitter_email"));
            row.put("submittedAt", rs.getTimestamp("submitted_at"));
            row.put("reviewedBy", rs.getObject("reviewed_by"));
            row.put("reviewerName", rs.getString("reviewer_name"));
            row.put("reviewedAt", rs.getTimestamp("reviewed_at"));
            row.put("reviewNote", rs.getString("review_note"));
            row.put("createdAt", rs.getTimestamp("created_at"));
            row.put("updatedAt", rs.getTimestamp("updated_at"));
            rows.add(row);
        }
        return rows;
    }

    private static String blankToNull(String val) {
        if (val == null) {
            return null;
        }
        String trimmed = val.strip();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static void setNullableString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value);
        }
    }
}
