package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JDBC data access for placing shared courses into degree programs by year and semester.
 */
public class ProgramCourseDao {

    private static final String BASE_SELECT = """
            SELECT pc.id, pc.program_id, p.code AS program_code, p.name AS program_name,
                   p.department_id, p.duration_years,
                   pc.course_id, c.code AS course_code, c.title AS course_title,
                   c.credit_hours, c.active AS course_active,
                   pc.year_level, pc.semester_number, pc.is_required
            FROM program_courses pc
            JOIN programs p ON p.id = pc.program_id
            JOIN courses c ON c.id = pc.course_id
            """;

    public List<Map<String, Object>> findAll(Connection c) throws SQLException {
        String sql = BASE_SELECT + " ORDER BY p.code, pc.year_level, pc.semester_number, c.code";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return readRows(rs);
        }
    }

    public List<Map<String, Object>> listByProgram(Connection c, int programId) throws SQLException {
        if (programId <= 0) {
            return List.of();
        }
        String sql = BASE_SELECT + " WHERE pc.program_id = ? ORDER BY pc.year_level, pc.semester_number, c.code";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                return readRows(rs);
            }
        }
    }

    /**
     * Groups a program's courses by year_level -> semester_number for curriculum views.
     */
    public Map<Integer, Map<Integer, List<Map<String, Object>>>> listByProgramGrouped(
            Connection c, int programId) throws SQLException {
        Map<Integer, Map<Integer, List<Map<String, Object>>>> grouped = new LinkedHashMap<>();
        for (Map<String, Object> row : listByProgram(c, programId)) {
            int year = ((Number) row.get("yearLevel")).intValue();
            int semester = ((Number) row.get("semesterNumber")).intValue();
            grouped.computeIfAbsent(year, k -> new LinkedHashMap<>())
                    .computeIfAbsent(semester, k -> new ArrayList<>())
                    .add(row);
        }
        return grouped;
    }

    public Optional<Integer> departmentOfProgram(Connection c, int programId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT department_id FROM programs WHERE id = ?")) {
            ps.setInt(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getInt(1)) : Optional.empty();
            }
        }
    }

    public int insert(Connection c, int programId, int courseId,
                      int yearLevel, int semesterNumber, boolean elective) throws SQLException {
        if (programId <= 0 || courseId <= 0) {
            throw new IllegalArgumentException("Program and course are required.");
        }
        if (semesterNumber != 1 && semesterNumber != 2) {
            throw new IllegalArgumentException("Semester must be 1 or 2.");
        }

        int durationYears;
        try (PreparedStatement ps = c.prepareStatement("SELECT duration_years FROM programs WHERE id = ?")) {
            ps.setInt(1, programId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Selected program does not exist.");
                }
                durationYears = rs.getInt(1);
            }
        }
        if (yearLevel < 1 || yearLevel > durationYears) {
            throw new IllegalArgumentException(
                    "Year of study must be between 1 and " + durationYears + " for this program.");
        }

        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM courses WHERE id = ?")) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Selected course does not exist.");
                }
            }
        }

        String sql = """
                INSERT INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, programId);
            ps.setInt(2, courseId);
            ps.setInt(3, yearLevel);
            ps.setInt(4, semesterNumber);
            ps.setBoolean(5, !elective);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Placing course into program failed: no generated ID returned.");
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            boolean required = rs.getBoolean("is_required");
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getInt("id"));
            row.put("programId", rs.getInt("program_id"));
            row.put("programCode", rs.getString("program_code"));
            row.put("programName", rs.getString("program_name"));
            row.put("departmentId", rs.getInt("department_id"));
            row.put("durationYears", rs.getInt("duration_years"));
            row.put("courseId", rs.getInt("course_id"));
            row.put("courseCode", rs.getString("course_code"));
            row.put("courseTitle", rs.getString("course_title"));
            row.put("creditHours", rs.getObject("credit_hours"));
            row.put("courseActive", rs.getBoolean("course_active"));
            row.put("yearLevel", rs.getInt("year_level"));
            row.put("semesterNumber", rs.getInt("semester_number"));
            row.put("isRequired", required);
            row.put("elective", !required);
            rows.add(row);
        }
        return rows;
    }
}
