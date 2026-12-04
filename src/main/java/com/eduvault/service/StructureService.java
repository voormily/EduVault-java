package com.eduvault.service;

import com.eduvault.dao.StructureDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Map;

public class StructureService {
    private final StructureDao dao = new StructureDao();

    /** System admins see every college; college admins see only their own. */
    public Map<String, Object> overview(List<Assignment> actor) throws SQLException {
        try (Connection c = Db.getConnection()) {
            List<Map<String, Object>> colleges = dao.colleges(c).stream()
                    .filter(row -> canManage(actor, ((Number) row.get("id")).intValue()))
                    .toList();
            return Map.of(
                    "colleges", colleges,
                    "departments", dao.departments(c),
                    "programs", dao.programs(c));
        }
    }

    public void addCollege(int actorId, List<Assignment> actor, String name, String code) throws SQLException {
        if (!isSystemAdmin(actor)) {
            throw new AuthException("Only a system admin can create colleges.");
        }
        String n = name(name);
        String k = code(code);
        try (Connection c = Db.getConnection()) {
            save(c, actorId, "college.create", k,
                    "INSERT INTO colleges (name, code) VALUES (?, ?)", n, k);
        }
    }

    public void addDepartment(int actorId, List<Assignment> actor, String collegeId,
                              String name, String code) throws SQLException {
        int college = number(collegeId);
        if (!canManage(actor, college)) {
            throw new AuthException("You cannot manage that college.");
        }
        String n = name(name);
        String k = code(code);
        try (Connection c = Db.getConnection()) {
            if (!dao.collegeExists(c, college)) {
                throw new AuthException("College not found.");
            }
            save(c, actorId, "department.create", k,
                    "INSERT INTO departments (college_id, name, code) VALUES (?, ?, ?)", college, n, k);
        }
    }

    public void addProgram(int actorId, List<Assignment> actor, String departmentId, String name,
                           String code, String level, String years) throws SQLException {
        int department = number(departmentId);
        int duration = number(years);
        if (duration < 1 || duration > 7) {
            throw new AuthException("Duration must be 1 to 7 years.");
        }
        String n = name(name);
        String k = code(code);
        String l = level == null ? "" : level.strip();
        if (l.isEmpty() || l.length() > 50) {
            throw new AuthException("Enter a degree level, for example BSc.");
        }
        try (Connection c = Db.getConnection()) {
            int college = dao.collegeOf(c, department);
            if (college == 0 || !canManage(actor, college)) {
                throw new AuthException("You cannot manage that department.");
            }
            save(c, actorId, "program.create", k,
                    "INSERT INTO programs (department_id, name, code, degree_level, duration_years) "
                            + "VALUES (?, ?, ?, ?, ?)", department, n, k, l, duration);
        }
    }

    /** Saves the change and its log entry together. */
    private void save(Connection c, int actorId, String action, String details,
                      String sql, Object... values) throws SQLException {
        c.setAutoCommit(false);
        try {
            dao.execute(c, sql, values);
            dao.execute(c, "INSERT INTO activity_logs (user_id, action, details) VALUES (?, ?, ?)",
                    actorId, action, details);
            c.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            c.rollback();
            throw new AuthException("That name or code is already used.");
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
    }

    public static boolean isSystemAdmin(List<Assignment> actor) {
        return Policy.holds(actor, Role.SYSTEM_ADMIN, 0);
    }

    private static boolean canManage(List<Assignment> actor, int collegeId) {
        return isSystemAdmin(actor) || Policy.holds(actor, Role.COLLEGE_ADMIN, collegeId);
    }

    private static String name(String value) {
        String v = value == null ? "" : value.strip();
        if (v.length() < 2 || v.length() > 150) {
            throw new AuthException("Name must be 2 to 150 characters.");
        }
        return v;
    }

    private static String code(String value) {
        String v = value == null ? "" : value.strip();
        if (!v.matches("[A-Za-z0-9-]{2,20}")) {
            throw new AuthException("Code must be 2 to 20 letters, numbers or hyphens.");
        }
        return v;
    }

    private static int number(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new AuthException("Enter a valid number.");
        }
    }
}