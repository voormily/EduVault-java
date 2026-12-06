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
import java.util.Set;

/**
 * JDBC data access for takedown/quality reports against approved materials.
 */
public class MaterialReportDao {

    private static final String BASE_SELECT = """
            SELECT mr.id, mr.material_id, mr.reported_by, mr.reason, mr.created_at,
                   mr.resolved, mr.resolved_by, mr.resolved_at,
                   ru.full_name AS reporter_name, ru.email AS reporter_email,
                   res.full_name AS resolver_name,
                   m.title AS material_title, m.type AS material_type, m.status AS material_status,
                   m.is_official AS material_official, m.course_id,
                   c.code AS course_code, c.department_id, d.college_id
            FROM material_reports mr
            JOIN users ru ON ru.id = mr.reported_by
            LEFT JOIN users res ON res.id = mr.resolved_by
            JOIN materials m ON m.id = mr.material_id
            JOIN courses c ON c.id = m.course_id
            JOIN departments d ON d.id = c.department_id
            """;

    public int insert(Connection c, int materialId, int reportedBy, String reason) throws SQLException {
        if (materialId <= 0 || reportedBy <= 0) {
            throw new IllegalArgumentException("Material and reporter are required.");
        }
        String cleanReason = reason == null ? "" : reason.strip();
        if (cleanReason.length() < 3 || cleanReason.length() > 1000) {
            throw new IllegalArgumentException("Report reason must be between 3 and 1000 characters.");
        }
        String sql = "INSERT INTO material_reports (material_id, reported_by, reason) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, materialId);
            ps.setInt(2, reportedBy);
            ps.setString(3, cleanReason);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating report failed: no generated ID returned.");
    }

    public Optional<Map<String, Object>> findById(Connection c, int reportId) throws SQLException {
        String sql = BASE_SELECT + " WHERE mr.id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> rows = readRows(rs);
                return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
            }
        }
    }

    public List<Map<String, Object>> listOpenForScope(
            Connection c, boolean systemAdmin, Set<Integer> collegeIds, Set<Integer> departmentIds)
            throws SQLException {
        if (!systemAdmin && collegeIds.isEmpty() && departmentIds.isEmpty()) {
            return List.of();
        }
        String sql = BASE_SELECT + " WHERE mr.resolved = FALSE ORDER BY mr.created_at DESC, mr.id DESC";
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
            int colId = ((Number) row.get("collegeId")).intValue();
            int deptId = ((Number) row.get("departmentId")).intValue();
            if (collegeIds.contains(colId) || departmentIds.contains(deptId)) {
                filtered.add(row);
            }
        }
        return filtered;
    }

    public int resolve(Connection c, int reportId, int resolvedBy) throws SQLException {
        String sql = """
                UPDATE material_reports
                SET resolved = TRUE, resolved_by = ?, resolved_at = UTC_TIMESTAMP()
                WHERE id = ? AND resolved = FALSE
                """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, resolvedBy);
            ps.setInt(2, reportId);
            return ps.executeUpdate();
        }
    }

    private static List<Map<String, Object>> readRows(ResultSet rs) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<>();
        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", rs.getInt("id"));
            row.put("materialId", rs.getInt("material_id"));
            row.put("reportedBy", rs.getInt("reported_by"));
            row.put("reason", rs.getString("reason"));
            row.put("createdAt", rs.getTimestamp("created_at"));
            row.put("resolved", rs.getBoolean("resolved"));
            row.put("resolvedBy", rs.getObject("resolved_by"));
            row.put("resolvedAt", rs.getTimestamp("resolved_at"));
            row.put("reporterName", rs.getString("reporter_name"));
            row.put("reporterEmail", rs.getString("reporter_email"));
            row.put("resolverName", rs.getString("resolver_name"));
            row.put("materialTitle", rs.getString("material_title"));
            row.put("materialType", rs.getString("material_type"));
            row.put("materialStatus", rs.getString("material_status"));
            row.put("materialOfficial", rs.getBoolean("material_official"));
            row.put("courseId", rs.getInt("course_id"));
            row.put("courseCode", rs.getString("course_code"));
            row.put("departmentId", rs.getInt("department_id"));
            row.put("collegeId", rs.getInt("college_id"));
            rows.add(row);
        }
        return rows;
    }
}
