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

/** Read queries for courses, terms and offerings. */
public class CatalogDao {

    public List<Map<String, Object>> departments(Connection c) throws SQLException {
        return rows(c, "SELECT d.id, d.college_id AS collegeId, d.code, CONCAT(col.code, ' / ', d.name) AS name "
                + "FROM departments d JOIN colleges col ON col.id = d.college_id ORDER BY col.code, d.name");
    }

    public List<Map<String, Object>> programs(Connection c) throws SQLException {
        return rows(c, "SELECT p.id, p.department_id AS departmentId, d.college_id AS collegeId, "
                + "p.duration_years AS years, p.name, p.code "
                + "FROM programs p JOIN departments d ON d.id = p.department_id ORDER BY p.name");
    }

    public List<Map<String, Object>> courses(Connection c) throws SQLException {
        return rows(c, "SELECT co.id, co.code, co.title, co.credit_hours AS credits, "
                + "co.department_id AS departmentId, d.college_id AS collegeId "
                + "FROM courses co JOIN departments d ON d.id = co.department_id ORDER BY co.code");
    }

    public List<Map<String, Object>> placements(Connection c) throws SQLException {
        return rows(c, "SELECT pc.course_id AS courseId, "
                + "CONCAT(p.code, ' year ', pc.year_level, ' semester ', pc.semester_number) AS label "
                + "FROM program_courses pc JOIN programs p ON p.id = pc.program_id ORDER BY p.code");
    }

    public List<Map<String, Object>> terms(Connection c) throws SQLException {
        return rows(c, "SELECT id, CONCAT(academic_year, ' semester ', semester_number) AS name, "
                + "is_current AS isCurrent FROM academic_terms ORDER BY academic_year DESC, semester_number DESC");
    }

    public List<Map<String, Object>> offerings(Connection c) throws SQLException {
        return rows(c, "SELECT o.course_id AS courseId, "
                + "CONCAT(t.academic_year, ' semester ', t.semester_number, ', section ', o.section) AS label, "
                + "(SELECT GROUP_CONCAT(u.full_name SEPARATOR ', ') FROM role_assignments ra "
                + "JOIN users u ON u.id = ra.user_id WHERE ra.role = 'instructor' "
                + "AND ra.scope_id = o.id AND ra.revoked_at IS NULL) AS instructors "
                + "FROM course_offerings o JOIN academic_terms t ON t.id = o.term_id "
                + "ORDER BY t.academic_year DESC, t.semester_number DESC, o.section");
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