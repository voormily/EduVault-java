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

/**
 * JDBC data access for shared courses in the academic catalog.
 */
public class CourseDao {

    private static final String BASE_SELECT = """
            SELECT c.id, c.department_id, d.code AS department_code, d.name AS department_name,
                   d.college_id, c.code, c.title, c.credit_hours, c.description, c.active, c.created_at
            FROM courses c
            JOIN departments d ON d.id = c.department_id
            """;

    public static String normalizeCode(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    public List<Map<String, Object>> findAll(Connection c) throws SQLException {
        String sql = BASE_SELECT + " ORDER BY d.code, c.code";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readRows(rs);
        }
    }

    public Optional<Map<String, Object>> findById(Connection c, int id) throws SQLException {
        String sql = BASE_SELECT + " WHERE c.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public Optional<Map<String, Object>> findByCode(Connection c, String code) throws SQLException {
        String norm = normalizeCode(code);
        if (norm.isEmpty()) {
            return Optional.empty();
        }
        String sql = BASE_SELECT + " WHERE c.code = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, norm);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public List<Map<String, Object>> search(Connection c, String query) throws SQLException {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            return findAll(c);
        }
        String escaped = trimmed
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        String pattern = "%" + escaped + "%";
        String sql = BASE_SELECT + " WHERE c.code LIKE ? ESCAPE '\\\\' OR c.title LIKE ? ESCAPE '\\\\' ORDER BY d.code, c.code";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    public boolean codeExists(Connection c, String code) throws SQLException {
        String norm = normalizeCode(code);
        if (norm.isEmpty()) {
            return false;
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM courses WHERE code = ? LIMIT 1")) {
            ps.setString(1, norm);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Optional<Integer> departmentOf(Connection c, int courseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT department_id FROM courses WHERE id = ?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    public int insert(Connection c, int departmentId, String code, String title,
                      Integer creditHours, String description, boolean active) throws SQLException {
        if (departmentId <= 0) {
            throw new IllegalArgumentException("Department is required.");
        }
        String normCode = normalizeCode(code);
        if (normCode.isEmpty() || normCode.length() > 20) {
            throw new IllegalArgumentException("Course code is required and must be at most 20 characters.");
        }
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty() || cleanTitle.length() > 200) {
            throw new IllegalArgumentException("Course title is required and must be at most 200 characters.");
        }
        if (creditHours != null && creditHours <= 0) {
            throw new IllegalArgumentException("Credit hours must be a positive number.");
        }
        String cleanDesc = description == null || description.trim().isEmpty() ? null : description.trim();

        String sql = """
                INSERT INTO courses (department_id, code, title, credit_hours, description, active)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, departmentId);
            ps.setString(2, normCode);
            ps.setString(3, cleanTitle);
            if (creditHours == null) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, creditHours);
            }
            if (cleanDesc == null) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, cleanDesc);
            }
            ps.setBoolean(6, active);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating course failed: no generated ID returned.");
    }

    public int setActive(Connection c, int courseId, boolean active) throws SQLException {
        if (courseId <= 0) {
            throw new IllegalArgumentException("Invalid course.");
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE courses SET active = ? WHERE id = ?")) {
            ps.setBoolean(1, active);
            ps.setInt(2, courseId);
            return ps.executeUpdate();
        }
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getInt("id"));
            row.put("departmentId", rs.getInt("department_id"));
            row.put("departmentCode", rs.getString("department_code"));
            row.put("departmentName", rs.getString("department_name"));
            row.put("collegeId", rs.getInt("college_id"));
            row.put("code", rs.getString("code"));
            row.put("title", rs.getString("title"));
            row.put("creditHours", rs.getObject("credit_hours"));
            row.put("description", rs.getString("description"));
            row.put("active", rs.getBoolean("active"));
            row.put("createdAt", rs.getTimestamp("created_at"));
            rows.add(row);
        }
        return rows;
    }
}
