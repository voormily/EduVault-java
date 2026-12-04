package com.eduvault.service;

import com.eduvault.dao.CatalogDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Map;

/** Terms: system admin. Courses: system or college admin. Offerings: also the department dean. */
public class CatalogService {
    private final CatalogDao dao = new CatalogDao();
    private final StructureDao writer = new StructureDao();

    public Map<String, Object> overview(List<Assignment> actor) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return Map.of(
                    "departments", dao.departments(c).stream()
                            .filter(d -> managesCollege(actor, id(d, "collegeId"))).toList(),
                    "programs", dao.programs(c).stream()
                            .filter(p -> managesCollege(actor, id(p, "collegeId"))).toList(),
                    "courses", dao.courses(c).stream()
                            .filter(co -> canOffer(actor, co)).toList(),
                    "placements", dao.placements(c),
                    "terms", dao.terms(c),
                    "offerings", dao.offerings(c),
                    "systemAdmin", StructureService.isSystemAdmin(actor));
        }
    }

    public void addTerm(int actorId, List<Assignment> actor, String year, String semester,
                        boolean current) throws SQLException {
        if (!StructureService.isSystemAdmin(actor)) {
            throw new AuthException("Only a system admin can create terms.");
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

    public void addCourse(int actorId, List<Assignment> actor, String departmentId, String code,
                          String title, String credits) throws SQLException {
        int department = range(departmentId, 1, Integer.MAX_VALUE, "Department");
        String k = text(code).toUpperCase();
        if (!k.matches("[A-Z0-9-]{2,20}")) {
            throw new AuthException("Course code must be 2 to 20 letters, numbers or hyphens.");
        }
        String t = text(title);
        if (t.length() < 2 || t.length() > 200) {
            throw new AuthException("Title must be 2 to 200 characters.");
        }
        int hours = range(credits, 1, 12, "Credit hours");
        try (Connection c = Db.getConnection()) {
            int college = writer.collegeOf(c, department);
            if (college == 0 || !managesCollege(actor, college)) {
                throw new AuthException("You cannot manage that department.");
            }
            c.setAutoCommit(false);
            try {
                writer.execute(c, "INSERT INTO courses (department_id, code, title, credit_hours) "
                        + "VALUES (?, ?, ?, ?)", department, k, t, hours);
                finish(c, actorId, "course.create", k);
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That course code is already used.");
            }
        }
    }

    public void placeCourse(int actorId, List<Assignment> actor, String courseId, String programId,
                            String year, String semester) throws SQLException {
        int course = range(courseId, 1, Integer.MAX_VALUE, "Course");
        int program = range(programId, 1, Integer.MAX_VALUE, "Program");
        int s = range(semester, 1, 2, "Semester");
        try (Connection c = Db.getConnection()) {
            Map<String, Object> p = find(dao.programs(c), program, "Program not found.");
            find(dao.courses(c), course, "Course not found.");
            if (!managesCollege(actor, id(p, "collegeId"))) {
                throw new AuthException("You cannot manage that program.");
            }
            int y = range(year, 1, Math.min(6, id(p, "years")), "Year");
            c.setAutoCommit(false);
            try {
                writer.execute(c, "INSERT INTO program_courses (program_id, course_id, year_level, semester_number) "
                        + "VALUES (?, ?, ?, ?)", program, course, y, s);
                finish(c, actorId, "course.place", "course " + course + " in program " + program);
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That course is already in the program.");
            }
        }
    }

    public void addOffering(int actorId, List<Assignment> actor, String courseId, String termId,
                            String section) throws SQLException {
        int course = range(courseId, 1, Integer.MAX_VALUE, "Course");
        int term = range(termId, 1, Integer.MAX_VALUE, "Term");
        String sec = text(section).toUpperCase();
        if (!sec.matches("[A-Z0-9-]{1,20}")) {
            throw new AuthException("Section must be 1 to 20 letters, numbers or hyphens.");
        }
        try (Connection c = Db.getConnection()) {
            if (!canOffer(actor, find(dao.courses(c), course, "Course not found."))) {
                throw new AuthException("You cannot create offerings for that course.");
            }
            find(dao.terms(c), term, "Term not found.");
            c.setAutoCommit(false);
            try {
                writer.execute(c, "INSERT INTO course_offerings (course_id, term_id, section) VALUES (?, ?, ?)",
                        course, term, sec);
                finish(c, actorId, "offering.create", "course " + course + " section " + sec);
            } catch (SQLException | RuntimeException e) {
                throw fail(c, e, "That offering already exists.");
            }
        }
    }

    private void finish(Connection c, int actorId, String action, String details) throws SQLException {
        writer.execute(c, "INSERT INTO activity_logs (user_id, action, details) VALUES (?, ?, ?)",
                actorId, action, details);
        c.commit();
    }

    /** Rolls back, and turns a duplicate into a readable message. */
    private static SQLException fail(Connection c, Exception e, String duplicate) throws SQLException {
        c.rollback();
        if (e instanceof SQLIntegrityConstraintViolationException) {
            throw new AuthException(duplicate);
        }
        if (e instanceof RuntimeException r) {
            throw r;
        }
        return (SQLException) e;
    }

    private static boolean managesCollege(List<Assignment> actor, int collegeId) {
        return StructureService.isSystemAdmin(actor) || Policy.holds(actor, Role.COLLEGE_ADMIN, collegeId);
    }

    private static boolean canOffer(List<Assignment> actor, Map<String, Object> course) {
        return managesCollege(actor, id(course, "collegeId"))
                || Policy.holds(actor, Role.DEPARTMENT_DEAN, id(course, "departmentId"));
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