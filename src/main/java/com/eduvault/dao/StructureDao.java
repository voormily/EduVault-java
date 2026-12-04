package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Colleges, departments and programs. Rows are returned as maps so JSP can read them directly. */
public class StructureDao {

    public List<Map<String, Object>> colleges(Connection c) throws SQLException {
        return rows(c, "SELECT id, name, code FROM colleges ORDER BY name");
    }

    public List<Map<String, Object>> departments(Connection c) throws SQLException {
        return rows(c, "SELECT id, college_id AS collegeId, name, code FROM departments ORDER BY name");
    }

    public List<Map<String, Object>> programs(Connection c) throws SQLException {
        return rows(c, "SELECT id, department_id AS departmentId, name, code, "
                + "degree_level AS level, duration_years AS years FROM programs ORDER BY name");
    }

    /** The college a department belongs to, or 0 if the department does not exist. */
    public int collegeOf(Connection c, int departmentId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT college_id FROM departments WHERE id = ?")) {
            ps.setInt(1, departmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean collegeExists(Connection c, int collegeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM colleges WHERE id = ?")) {
            ps.setInt(1, collegeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void execute(Connection c, String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            ps.executeUpdate();
        }
    }

    private List<Map<String, Object>> rows(Connection c, String sql) throws SQLException {
        List<Map<String, Object>> result = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    row.put(meta.getColumnLabel(i), rs.getObject(i));
                }
                result.add(row);
            }
        }
        return result;
    }
}