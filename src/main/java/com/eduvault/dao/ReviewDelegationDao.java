package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * JDBC data access for course-level review delegations granted by department deans to offering instructors.
 */
public class ReviewDelegationDao {

    private static final String BASE_SELECT = """
            SELECT rd.id, rd.course_id, c.code AS course_code, c.title AS course_title,
                   c.department_id, d.college_id,
                   rd.user_id, u.full_name AS instructor_name, u.email AS instructor_email,
                   rd.delegated_by, du.full_name AS delegated_by_name, rd.created_at
            FROM review_delegations rd
            JOIN courses c ON c.id = rd.course_id
            JOIN departments d ON d.id = c.department_id
            JOIN users u ON u.id = rd.user_id
            JOIN users du ON du.id = rd.delegated_by
            """;

    public Optional<Map<String, Object>> findById(Connection c, int delegationId) throws SQLException {
        String sql = BASE_SELECT + " WHERE rd.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, delegationId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public List<Map<String, Object>> listForScope(
            Connection c, boolean systemAdmin, Set<Integer> collegeIds, Set<Integer> departmentIds)
            throws SQLException {
        if (!systemAdmin && collegeIds.isEmpty() && departmentIds.isEmpty()) {
            return List.of();
        }
        String sql = BASE_SELECT + " ORDER BY c.code, u.full_name";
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
            if (collegeIds.contains(collegeId) || departmentIds.contains(deptId)) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    public Set<Integer> delegatedCourseIds(Connection c, int userId) throws SQLException {
        String sql = """
                SELECT DISTINCT rd.course_id
                FROM review_delegations rd
                JOIN course_offerings co ON co.course_id = rd.course_id
                JOIN role_assignments ra ON ra.scope_id = co.id
                WHERE rd.user_id = ?
                  AND ra.user_id = rd.user_id
                  AND ra.role = 'instructor'
                  AND ra.scope_type = 'offering'
                  AND ra.revoked_at IS NULL
                """;
        Set<Integer> ids = new LinkedHashSet<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    public boolean isDelegatedForCourse(Connection c, int courseId, int userId) throws SQLException {
        return holdsInstructorOnCourse(c, courseId, userId) && delegationRowExists(c, courseId, userId);
    }

    public boolean holdsInstructorOnCourse(Connection c, int courseId, int userId) throws SQLException {
        String sql = """
                SELECT 1
                FROM role_assignments ra
                JOIN course_offerings co ON co.id = ra.scope_id
                WHERE ra.user_id = ?
                  AND ra.role = 'instructor'
                  AND ra.scope_type = 'offering'
                  AND ra.revoked_at IS NULL
                  AND co.course_id = ?
                LIMIT 1
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean delegationRowExists(Connection c, int courseId, int userId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM review_delegations WHERE course_id = ? AND user_id = ? LIMIT 1")) {
            ps.setInt(1, courseId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int grant(Connection c, int courseId, int userId, int delegatedBy) throws SQLException {
        if (courseId <= 0 || userId <= 0 || delegatedBy <= 0) {
            throw new IllegalArgumentException("Course, instructor, and dean are required.");
        }
        String sql = "INSERT INTO review_delegations (course_id, user_id, delegated_by) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setInt(2, userId);
            ps.setInt(3, delegatedBy);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating delegation failed: no generated ID returned.");
    }

    public int revoke(Connection c, int delegationId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM review_delegations WHERE id = ?")) {
            ps.setInt(1, delegationId);
            return ps.executeUpdate();
        }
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
            row.put("collegeId", rs.getInt("college_id"));
            row.put("userId", rs.getInt("user_id"));
            row.put("instructorName", rs.getString("instructor_name"));
            row.put("instructorEmail", rs.getString("instructor_email"));
            row.put("delegatedBy", rs.getInt("delegated_by"));
            row.put("delegatedByName", rs.getString("delegated_by_name"));
            row.put("createdAt", rs.getTimestamp("created_at"));
            rows.add(row);
        }
        return rows;
    }
}
