package com.eduvault.service;

import com.eduvault.dao.CatalogDao;
import com.eduvault.dao.CourseDao;
import com.eduvault.dao.CourseOfferingDao;
import com.eduvault.dao.ProgramCourseDao;
import com.eduvault.dao.RoleDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Coordinates academic terms, shared courses, program placements, course offerings, and instructors.
 * System/college admins manage all departments/programs in scope; department deans manage their own department.
 */
public class CatalogService {
    private final CatalogDao dao = new CatalogDao();
    private final CourseDao courseDao = new CourseDao();
    private final ProgramCourseDao programCourseDao = new ProgramCourseDao();
    private final CourseOfferingDao offeringDao = new CourseOfferingDao();
    private final RoleDao roleDao = new RoleDao();
    private final UserDao userDao = new UserDao();
    private final StructureDao writer = new StructureDao();

    public Map<String, Object> overview(List<Assignment> actor) throws SQLException {
        return overview(actor, null, null);
    }

    public Map<String, Object> overview(List<Assignment> actor, String query, Integer programId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            List<Map<String, Object>> allDepartments = dao.departments(c);
            List<Map<String, Object>> allPrograms = dao.programs(c);
            List<Map<String, Object>> allCourses = courseDao.findAll(c);
            String cleanQuery = text(query);
            List<Map<String, Object>> visibleCourses = cleanQuery.isEmpty()
                    ? allCourses
                    : courseDao.search(c, cleanQuery);

            for (Map<String, Object> course : visibleCourses) {
                course.put("canManage", canOffer(actor, course));
            }

            List<Map<String, Object>> manageableDepartments = allDepartments.stream()
                    .filter(d -> canManageDepartment(actor, id(d, "collegeId"), id(d, "id")))
                    .toList();
            List<Map<String, Object>> manageablePrograms = allPrograms.stream()
                    .filter(p -> canManageDepartment(actor, id(p, "collegeId"), id(p, "departmentId")))
                    .toList();
            List<Map<String, Object>> manageableCourses = allCourses.stream()
                    .filter(co -> canOffer(actor, co))
                    .toList();

            List<Map<String, Object>> placements = (programId != null && programId > 0)
                    ? programCourseDao.listByProgram(c, programId)
                    : programCourseDao.findAll(c);
            Map<Integer, Map<Integer, List<Map<String, Object>>>> groupedPlacements =
                    (programId != null && programId > 0)
                            ? programCourseDao.listByProgramGrouped(c, programId)
                            : Map.of();

            List<Map<String, Object>> offerings = offeringDao.findAll(c);
            Map<Integer, List<Map<String, Object>>> instructors = offeringDao.instructorsByOffering(c);
            for (Map<String, Object> offering : offerings) {
                int oid = id(offering, "id");
                offering.put("instructors", instructors.getOrDefault(oid, List.of()));
                offering.put("canManage", canManageDepartment(actor, id(offering, "collegeId"), id(offering, "departmentId")));
            }

            boolean systemAdmin = StructureService.isSystemAdmin(actor);
            boolean canWrite = systemAdmin || !manageableDepartments.isEmpty()
                    || !manageablePrograms.isEmpty() || !manageableCourses.isEmpty();

            Map<String, Object> model = new LinkedHashMap<>();
            model.put("departments", allDepartments);
            model.put("manageableDepartments", manageableDepartments);
            model.put("programs", allPrograms);
            model.put("manageablePrograms", manageablePrograms);
            model.put("allCourses", allCourses);
            model.put("courses", visibleCourses);
            model.put("manageableCourses", manageableCourses);
            model.put("placements", placements);
            model.put("groupedPlacements", groupedPlacements);
            model.put("selectedProgramId", programId == null ? 0 : programId);
            model.put("searchQuery", cleanQuery);
            model.put("terms", dao.terms(c));
            model.put("offerings", offerings);
            model.put("systemAdmin", systemAdmin);
            model.put("canWrite", canWrite);
            return model;
        }
    }

    public void addTerm(int actorId, List<Assignment> actor, String year, String semester,
                        boolean current) throws SQLException {
        if (!StructureService.isSystemAdmin(actor)) {
            throw AuthException.forbidden("Only a system admin can create terms.");
        }
        String y = text(year);
        if (!y.matches("\\d{4}/\\d{4}")
                || Integer.parseInt(y.substring(5)) != Integer.parseInt(y.substring(0, 4)) + 1) {
            throw new AuthException("Write the academic year like 2026/2027.");
        }
        int s = range(semester, 1, 2, "Semester");
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (current) {
                    writer.execute(c, "UPDATE academic_terms SET is_current = FALSE");
                }
                writer.execute(c, "INSERT INTO academic_terms (academic_year, semester_number, is_current) "
                        + "VALUES (?, ?, ?)", y, s, current);
                finish(c, actorId, "term.create", y + " semester " + s);
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That term already exists.");
            }
        }
    }

    public int addCourse(int actorId, List<Assignment> actor, String departmentId, String code,
                         String title, String credits) throws SQLException {
        return addCourse(actorId, actor, departmentId, code, title, credits, null);
    }

    public int addCourse(int actorId, List<Assignment> actor, String departmentId, String code,
                         String title, String credits, String description) throws SQLException {
        int department = range(departmentId, 1, Integer.MAX_VALUE, "Department");
        String k = CourseDao.normalizeCode(code);
        if (!k.matches("[A-Z0-9-]{2,20}")) {
            throw new AuthException("Course code must be 2 to 20 letters, numbers or hyphens.");
        }
        String t = text(title);
        if (t.length() < 2 || t.length() > 200) {
            throw new AuthException("Title must be 2 to 200 characters.");
        }
        Integer hours = text(credits).isEmpty() ? null : range(credits, 1, 12, "Credit hours");
        String desc = text(description).isEmpty() ? null : text(description);

        try (Connection c = Db.getConnection()) {
            int college = writer.collegeOf(c, department);
            if (college == 0) {
                throw new AuthException("Selected department was not found.");
            }
            if (!canManageDepartment(actor, college, department)) {
                throw AuthException.forbidden("You cannot manage courses for that department.");
            }
            if (courseDao.codeExists(c, k)) {
                throw new AuthException("That course code is already used.");
            }
            c.setAutoCommit(false);
            try {
                int createdId = courseDao.insert(c, department, k, t, hours, desc, true);
                finish(c, actorId, "course.create", k);
                return createdId;
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That course code is already used.");
            }
        }
    }

    public void setCourseActive(int actorId, List<Assignment> actor, String courseId, boolean active)
            throws SQLException {
        int course = range(courseId, 1, Integer.MAX_VALUE, "Course");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> existing = courseDao.findById(c, course)
                    .orElseThrow(() -> new AuthException("Course not found."));
            if (!canOffer(actor, existing)) {
                throw AuthException.forbidden("You cannot modify that course.");
            }
            c.setAutoCommit(false);
            try {
                courseDao.setActive(c, course, active);
                finish(c, actorId, active ? "course.activate" : "course.deactivate",
                        String.valueOf(existing.get("code")));
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not update course status.");
            }
        }
    }

    public void placeCourse(int actorId, List<Assignment> actor, String courseId, String programId,
                            String year, String semester) throws SQLException {
        placeCourse(actorId, actor, courseId, programId, year, semester, false);
    }

    public int placeCourse(int actorId, List<Assignment> actor, String courseId, String programId,
                           String year, String semester, boolean elective) throws SQLException {
        int course = range(courseId, 1, Integer.MAX_VALUE, "Course");
        int program = range(programId, 1, Integer.MAX_VALUE, "Program");
        int s = range(semester, 1, 2, "Semester");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> p = find(dao.programs(c), program, "Program not found.");
            courseDao.findById(c, course).orElseThrow(() -> new AuthException("Course not found."));
            if (!canManageDepartment(actor, id(p, "collegeId"), id(p, "departmentId"))) {
                throw AuthException.forbidden("You cannot manage placements for that program.");
            }
            int durationYears = id(p, "years");
            int y = range(year, 1, durationYears, "Year");
            c.setAutoCommit(false);
            try {
                int id = programCourseDao.insert(c, program, course, y, s, elective);
                finish(c, actorId, "course.place",
                        "course " + course + " in program " + program + " Y" + y + "S" + s);
                return id;
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That course is already in the program.");
            }
        }
    }

    public void addOffering(int actorId, List<Assignment> actor, String courseId, String termId,
                            String section) throws SQLException {
        addOffering(actorId, actor, courseId, termId, section, CourseOfferingDao.STATUS_OPEN);
    }

    public int addOffering(int actorId, List<Assignment> actor, String courseId, String termId,
                           String section, String status) throws SQLException {
        int course = range(courseId, 1, Integer.MAX_VALUE, "Course");
        int term = range(termId, 1, Integer.MAX_VALUE, "Term");
        String sec = text(section).isEmpty() ? "A" : text(section).toUpperCase(Locale.ROOT);
        if (!sec.matches("[A-Z0-9-]{1,10}")) {
            throw new AuthException("Section must be 1 to 10 letters, numbers or hyphens.");
        }
        String normStatus;
        try {
            normStatus = CourseOfferingDao.normalizeStatus(status);
        } catch (IllegalArgumentException e) {
            throw new AuthException(e.getMessage());
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> courseRow = courseDao.findById(c, course)
                    .orElseThrow(() -> new AuthException("Course not found."));
            if (!canOffer(actor, courseRow)) {
                throw AuthException.forbidden("You cannot create offerings for that course.");
            }
            find(dao.terms(c), term, "Term not found.");
            c.setAutoCommit(false);
            try {
                int id = offeringDao.insert(c, course, term, sec, normStatus);
                finish(c, actorId, "offering.create", "course " + course + " section " + sec);
                return id;
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That offering already exists.");
            }
        }
    }

    public void updateOfferingStatus(int actorId, List<Assignment> actor, String offeringId, String status)
            throws SQLException {
        int offering = range(offeringId, 1, Integer.MAX_VALUE, "Offering");
        String normStatus;
        try {
            normStatus = CourseOfferingDao.normalizeStatus(status);
        } catch (IllegalArgumentException e) {
            throw new AuthException(e.getMessage());
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> row = offeringDao.findById(c, offering)
                    .orElseThrow(() -> new AuthException("Offering not found."));
            if (!canManageDepartment(actor, id(row, "collegeId"), id(row, "departmentId"))) {
                throw AuthException.forbidden("You cannot update that offering.");
            }
            c.setAutoCommit(false);
            try {
                offeringDao.updateStatus(c, offering, normStatus);
                finish(c, actorId, "offering.status", "offering " + offering + " -> " + normStatus);
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not update offering status.");
            }
        }
    }

    public void assignInstructor(int actorId, List<Assignment> actor, String offeringId, String email)
            throws SQLException {
        int offering = range(offeringId, 1, Integer.MAX_VALUE, "Offering");
        String targetEmail = text(email).toLowerCase(Locale.ROOT);
        if (targetEmail.isEmpty()) {
            throw new AuthException("Instructor email is required.");
        }
        try (Connection c = Db.getConnection()) {
            Map<String, Object> offeringRow = offeringDao.findById(c, offering)
                    .orElseThrow(() -> new AuthException("Offering not found."));
            if (!canManageDepartment(actor, id(offeringRow, "collegeId"), id(offeringRow, "departmentId"))) {
                throw AuthException.forbidden("You cannot assign instructors for that offering.");
            }
            User target = userDao.findByEmail(c, targetEmail)
                    .orElseThrow(() -> new AuthException("No account found with that email."));
            if (!target.active()) {
                throw new AuthException("That user account is disabled.");
            }
            if (!target.emailVerified()) {
                throw new AuthException("That user has not verified their email address yet.");
            }
            Scope scope = roleDao.scopes(c, Role.INSTRUCTOR).get(offering);
            if (scope == null) {
                throw new AuthException("Offering scope could not be resolved.");
            }
            if (actorId == target.id()) {
                throw new AuthException("You cannot assign yourself as instructor; ask another admin or dean.");
            }
            if (!Policy.canGrant(actorId, actor, target.id(), Role.INSTRUCTOR, scope)) {
                throw AuthException.forbidden("You cannot assign an instructor to that offering.");
            }
            c.setAutoCommit(false);
            try {
                roleDao.grant(c, target.id(), Role.INSTRUCTOR, offering, actorId);
                roleDao.log(c, actorId, "offering.instructor.assign", target.id(),
                        "offering " + offering + " (" + offeringRow.get("courseCode") + ")");
                c.commit();
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That user is already assigned to this offering.");
            }
        }
    }

    public void revokeInstructor(int actorId, List<Assignment> actor, String assignmentId) throws SQLException {
        int id = range(assignmentId, 1, Integer.MAX_VALUE, "Assignment");
        try (Connection c = Db.getConnection()) {
            Assignment target = roleDao.findActive(c, id);
            if (target == null || target.role() != Role.INSTRUCTOR) {
                throw new AuthException("Instructor assignment not found.");
            }
            if (!Policy.canRevoke(actorId, actor, target, 0)) {
                throw AuthException.forbidden("You cannot remove that instructor assignment.");
            }
            c.setAutoCommit(false);
            try {
                roleDao.revoke(c, id, actorId);
                roleDao.log(c, actorId, "offering.instructor.revoke", target.userId(), target.scope().name());
                c.commit();
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "Could not remove instructor assignment.");
            }
        }
    }

    private void finish(Connection c, int actorId, String action, String details) throws SQLException {
        writer.execute(c, "INSERT INTO activity_logs (user_id, action, details) VALUES (?, ?, ?)",
                actorId, action, details);
        c.commit();
    }

    /** Rolls back, and turns a duplicate or invalid-argument failure into a user-safe message. */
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

    private static boolean managesCollege(List<Assignment> actor, int collegeId) {
        return StructureService.isSystemAdmin(actor) || Policy.holds(actor, Role.COLLEGE_ADMIN, collegeId);
    }

    private static boolean canManageDepartment(List<Assignment> actor, int collegeId, int departmentId) {
        return managesCollege(actor, collegeId) || Policy.holds(actor, Role.DEPARTMENT_DEAN, departmentId);
    }

    private static boolean canOffer(List<Assignment> actor, Map<String, Object> course) {
        return canManageDepartment(actor, id(course, "collegeId"), id(course, "departmentId"));
    }

    private static Map<String, Object> find(List<Map<String, Object>> rows, int wanted, String missing) {
        return rows.stream().filter(r -> id(r, "id") == wanted).findFirst()
                .orElseThrow(() -> new AuthException(missing));
    }

    private static int id(Map<String, Object> row, String key) {
        return ((Number) row.get(key)).intValue();
    }

    private static String text(String value) {
        return value == null ? "" : value.strip();
    }

    private static int range(String value, int min, int max, String what) {
        try {
            int n = Integer.parseInt(text(value));
            if (n >= min && n <= max) {
                return n;
            }
        } catch (NumberFormatException e) {
            // reported below
        }
        throw new AuthException(what + " is missing or out of range.");
    }
}
