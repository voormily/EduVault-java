package com.eduvault.testutil;

import com.eduvault.dao.CourseDao;
import com.eduvault.dao.CourseOfferingDao;
import com.eduvault.dao.MaterialDao;
import com.eduvault.dao.ProgramCourseDao;
import com.eduvault.dao.RoleDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.util.Passwords;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

/**
 * Reusable domain test fixtures and synthetic role accounts for EduVault tests.
 * Never uses real user credentials or production accounts.
 */
public final class TestFixtures {
    public static final String DEFAULT_TEST_PASSWORD = "TestPassword!2026";
    private static final StructureDao STRUCTURE = new StructureDao();
    private static final RoleDao ROLES = new RoleDao();

    private TestFixtures() {
    }

    public static int insertCollege(Connection c, String name, String code) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO colleges (name, code) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, code);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int insertDepartment(Connection c, int collegeId, String name, String code) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO departments (college_id, name, code) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, collegeId);
            ps.setString(2, name);
            ps.setString(3, code);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int insertProgram(Connection c, int departmentId, String name, String code,
                                    String level, int durationYears) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO programs (department_id, name, code, degree_level, duration_years) VALUES (?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, departmentId);
            ps.setString(2, name);
            ps.setString(3, code);
            ps.setString(4, level);
            ps.setInt(5, durationYears);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int insertTerm(Connection c, String year, int semester, boolean current) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO academic_terms (academic_year, semester_number, is_current) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, year);
            ps.setInt(2, semester);
            ps.setBoolean(3, current);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static int insertCourse(Connection c, int deptId, String code, String title, Integer credits)
            throws SQLException {
        return new CourseDao().insert(c, deptId, code, title, credits, "Test description for " + code, true);
    }

    public static int placeCourse(Connection c, int programId, int courseId, int year, int sem, boolean elective)
            throws SQLException {
        return new ProgramCourseDao().insert(c, programId, courseId, year, sem, elective);
    }

    public static int insertOffering(Connection c, int courseId, int termId, String section) throws SQLException {
        return new CourseOfferingDao().insert(c, courseId, termId, section, CourseOfferingDao.STATUS_OPEN);
    }

    public static int insertVerifiedUser(Connection c, String email, String fullName, String rawPassword,
                                         Integer collegeId, Integer deptId, Integer programId, Integer entryYear)
            throws SQLException {
        String sql = "INSERT INTO users (email, full_name, password_hash, active, email_verified_at, "
                + "college_id, department_id, program_id, entry_year) "
                + "VALUES (?, ?, ?, TRUE, CURRENT_TIMESTAMP, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, fullName);
            ps.setString(3, Passwords.hash(rawPassword));
            ps.setObject(4, collegeId);
            ps.setObject(5, deptId);
            ps.setObject(6, programId);
            ps.setObject(7, entryYear);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public static void grantRole(Connection c, int userId, Role role, int scopeId, int grantedById)
            throws SQLException {
        ROLES.grant(c, userId, role, scopeId, grantedById);
    }

    public static List<Assignment> activeRoles(Connection c, int userId) throws SQLException {
        return ROLES.activeFor(c, userId);
    }

    public static int insertMaterial(Connection c, int courseId, String type, String title,
                                     String externalUrl, int submittedBy) throws SQLException {
        return new MaterialDao().insert(c, courseId, type, title, "Test material",
                null, null, null, null, null, null, externalUrl, null, null, submittedBy);
    }

    public static void logActivity(Connection c, int userId, String action, String details) throws SQLException {
        STRUCTURE.execute(c, "INSERT INTO activity_logs (user_id, action, details) VALUES (?, ?, ?)",
                userId, action, details);
    }

    /** Standard Software Engineering academic baseline used across tests. */
    public record AcademicSeed(
            int collegeId,
            int seDeptId,
            int otherDeptId,
            int seProgramId,
            int termId,
            int se101Id,
            int se301Id,
            int se301OfferingId,
            int systemAdminId,
            int collegeAdminId,
            int seDeanId,
            int otherDeanId,
            int instructorId,
            int studentId
    ) {
    }

    public static AcademicSeed seedStandardUniverse(Connection c) throws SQLException {
        int colId = insertCollege(c, "College of Technology", "COT");
        int seDeptId = insertDepartment(c, colId, "Software Engineering", "SE");
        int csDeptId = insertDepartment(c, colId, "Computer Science", "CS");
        int seProgId = insertProgram(c, seDeptId, "B.Sc. in Software Engineering", "BSc-SE", "BSc", 5);
        int termId = insertTerm(c, "2026/2027", 1, true);
        int se101 = insertCourse(c, seDeptId, "SE101", "Intro to Software Engineering", 3);
        int se301 = insertCourse(c, seDeptId, "SEng3041", "Software Architecture & Design", 4);
        placeCourse(c, seProgId, se101, 1, 1, false);
        placeCourse(c, seProgId, se301, 3, 1, false);
        int se301Off = insertOffering(c, se301, termId, "A");

        int sysAdmin = insertVerifiedUser(c, "sysadmin@test.eduvault.local", "System Admin",
                DEFAULT_TEST_PASSWORD, null, null, null, null);
        int colAdmin = insertVerifiedUser(c, "collegeadmin@test.eduvault.local", "College Admin",
                DEFAULT_TEST_PASSWORD, colId, null, null, null);
        int seDean = insertVerifiedUser(c, "sedean@test.eduvault.local", "SE Dean",
                DEFAULT_TEST_PASSWORD, colId, seDeptId, null, null);
        int otherDean = insertVerifiedUser(c, "csdean@test.eduvault.local", "CS Dean",
                DEFAULT_TEST_PASSWORD, colId, csDeptId, null, null);
        int instructor = insertVerifiedUser(c, "instructor@test.eduvault.local", "Course Instructor",
                DEFAULT_TEST_PASSWORD, colId, seDeptId, null, null);
        int student = insertVerifiedUser(c, "student@test.eduvault.local", "Test Student",
                DEFAULT_TEST_PASSWORD, colId, seDeptId, seProgId, 2024);

        grantRole(c, sysAdmin, Role.SYSTEM_ADMIN, 0, sysAdmin);
        grantRole(c, colAdmin, Role.COLLEGE_ADMIN, colId, sysAdmin);
        grantRole(c, seDean, Role.DEPARTMENT_DEAN, seDeptId, colAdmin);
        grantRole(c, otherDean, Role.DEPARTMENT_DEAN, csDeptId, colAdmin);
        grantRole(c, instructor, Role.INSTRUCTOR, se301Off, seDean);
        grantRole(c, student, Role.STUDENT, seDeptId, student);

        return new AcademicSeed(
                colId, seDeptId, csDeptId, seProgId, termId,
                se101, se301, se301Off,
                sysAdmin, colAdmin, seDean, otherDean, instructor, student
        );
    }
}
