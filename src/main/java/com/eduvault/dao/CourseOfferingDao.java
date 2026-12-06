package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC data access for term course offerings and assigned instructors.
 */
public class CourseOfferingDao {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";

    private static final String BASE_SELECT = """
            SELECT co.id, co.course_id, c.code AS course_code, c.title AS course_title,
                   c.department_id, d.code AS department_code, d.college_id,
                   co.term_id, t.academic_year, t.semester_number,
                   co.section, co.status, co.created_at
            FROM course_offerings co
            JOIN courses c ON c.id = co.course_id
            JOIN departments d ON d.id = c.department_id
            JOIN academic_terms t ON t.id = co.term_id
            """;

    public static String normalizeStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return STATUS_OPEN;
        }
        String norm = status.trim().toUpperCase(Locale.ROOT);
        if (!STATUS_OPEN.equals(norm) && !STATUS_CLOSED.equals(norm)) {
            throw new IllegalArgumentException("Offering status must be OPEN or CLOSED.");
        }
        return norm;
    }

    public static String normalizeSection(String section) {
        if (section == null || section.trim().isEmpty()) {
            return "A";
        }
        String norm = section.trim().toUpperCase(Locale.ROOT);
        if (norm.length() > 10) {
            throw new IllegalArgumentException("Section must be at most 10 characters.");
        }
        return norm;
    }

    public List<Map<String, Object>> findAll(Connection c) throws SQLException {
        String sql = BASE_SELECT + " ORDER BY t.academic_year DESC, t.semester_number, c.code, co.section";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readRows(rs);
        }
    }

    public Optional<Map<String, Object>> findById(Connection c, int offeringId) throws SQLException {
        String sql = BASE_SELECT + " WHERE co.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public List<Map<String, Object>> findByCourse(Connection c, int courseId) throws SQLException {
        String sql = BASE_SELECT + " WHERE co.course_id = ? ORDER BY t.academic_year DESC, t.semester_number, co.section";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public List<Map<String, Object>> findActiveByTerm(
            Connection c, String academicYear, int semesterNumber) throws SQLException {
        String year = academicYear == null ? "" : academicYear.trim();
        if (year.isEmpty()) {
            return List.of();
        }
        if (semesterNumber != 1 && semesterNumber != 2) {
            throw new IllegalArgumentException("Semester must be 1 or 2.");
        }
        String sql = BASE_SELECT + """
                 WHERE t.academic_year = ? AND t.semester_number = ?
                   AND co.status = 'OPEN' AND c.active = TRUE
                 ORDER BY c.code, co.section
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, year);
            ps.setInt(2, semesterNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public Optional<Integer> departmentOfOffering(Connection c, int offeringId) throws SQLException {
        String sql = """
                SELECT c.department_id
                FROM course_offerings co
                JOIN courses c ON c.id = co.course_id
                WHERE co.id = ?
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, offeringId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    public int insert(Connection c, int courseId, int termId,
                      String section, String status) throws SQLException {
        if (courseId <= 0 || termId <= 0) {
            throw new IllegalArgumentException("Course and term are required.");
        }
        String cleanSection = normalizeSection(section);
        String cleanStatus = normalizeStatus(status);

        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM courses WHERE id = ?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Selected course does not exist.");
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM academic_terms WHERE id = ?")) {
            ps.setInt(1, termId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Selected academic term does not exist.");
                }
            }
        }

        String sql = """
                INSERT INTO course_offerings (course_id, term_id, section, status)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setInt(2, termId);
            ps.setString(3, cleanSection);
            ps.setString(4, cleanStatus);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating course offering failed: no generated ID returned.");
    }

    public int updateStatus(Connection c, int offeringId, String status) throws SQLException {
        if (offeringId <= 0) {
            throw new IllegalArgumentException("Invalid offering.");
        }
        String cleanStatus = normalizeStatus(status);
        try (PreparedStatement ps = c.prepareStatement("UPDATE course_offerings SET status = ? WHERE id = ?")) {
            ps.setString(1, cleanStatus);
            ps.setInt(2, offeringId);
            return ps.executeUpdate();
        }
    }

    /**
     * Lists active instructor role assignments grouped by offering_id.
     */
    public Map<Integer, List<Map<String, Object>>> instructorsByOffering(Connection c) throws SQLException {
        String sql = """
                SELECT ra.id AS assignment_id, ra.scope_id AS offering_id,
                       u.id AS user_id, u.full_name, u.email
                FROM role_assignments ra
                JOIN users u ON u.id = ra.user_id
                WHERE ra.role = 'instructor'
                  AND ra.scope_type = 'offering'
                  AND ra.revoked_at IS NULL
                ORDER BY u.full_name, u.email
                """;
        Map<Integer, List<Map<String, Object>>> byOffering = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int offeringId = rs.getInt("offering_id");
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("assignmentId", rs.getInt("assignment_id"));
                item.put("offeringId", offeringId);
                item.put("userId", rs.getInt("user_id"));
                item.put("fullName", rs.getString("full_name"));
                item.put("email", rs.getString("email"));
                byOffering.computeIfAbsent(offeringId, k -> new ArrayList<>()).add(item);
            }
        }
        return byOffering;
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getInt("id"));
            row.put("courseId", rs.getInt("course_id"));
            row.put("courseCode", rs.getString("course_code"));
            row.put("courseTitle", rs.getString("course_title"));
            row.put("departmentId", rs.getInt("department_id"));
            row.put("departmentCode", rs.getString("department_code"));
            row.put("collegeId", rs.getInt("college_id"));
            row.put("termId", rs.getInt("term_id"));
            row.put("academicYear", rs.getString("academic_year"));
            row.put("semesterNumber", rs.getInt("semester_number"));
            row.put("section", rs.getString("section"));
            row.put("status", rs.getString("status"));
            row.put("createdAt", rs.getTimestamp("created_at"));
            rows.add(row);
        }
        return rows;
    }
}
