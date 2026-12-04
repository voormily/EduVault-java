package com.eduvault.dao;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RoleDao {

    /** Every scope a role can be attached to, keyed by id. */
    public Map<Integer, Scope> scopes(Connection c, Role role) throws SQLException {
        Map<Integer, Scope> result = new LinkedHashMap<>();
        String sql = switch (role.scopeType()) {
            case "college" -> "SELECT id, 0, id, name FROM colleges ORDER BY name";
            case "department" -> "SELECT id, id, college_id, name FROM departments ORDER BY name";
            case "offering" -> "SELECT o.id, d.id, d.college_id, "
                    + "CONCAT(c.code, ' ', c.title, ' (', t.academic_year, ' semester ', t.semester_number, "
                    + "', section ', o.section, ')') "
                    + "FROM course_offerings o JOIN courses c ON c.id = o.course_id "
                    + "JOIN departments d ON d.id = c.department_id "
                    + "JOIN academic_terms t ON t.id = o.term_id ORDER BY c.code, o.section";
            default -> null;
        };
        if (sql == null) {
            result.put(0, Scope.PLATFORM);
            return result;
        }
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getInt(1), new Scope(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4)));
            }
        }
        return result;
    }

    public List<Assignment> activeFor(Connection c, int userId) throws SQLException {
        return query(c, "user_id = ?", userId);
    }

    public Assignment findActive(Connection c, int assignmentId) throws SQLException {
        List<Assignment> found = query(c, "id = ?", assignmentId);
        return found.isEmpty() ? null : found.get(0);
    }

    private List<Assignment> query(Connection c, String condition, int value) throws SQLException {
        String sql = "SELECT id, user_id, role, scope_id FROM role_assignments "
                + "WHERE revoked_at IS NULL AND " + condition + " ORDER BY id";
        List<int[]> rows = new ArrayList<>();
        List<Role> roles = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new int[]{rs.getInt(1), rs.getInt(2), rs.getInt(4)});
                    roles.add(Role.fromCode(rs.getString(3)));
                }
            }
        }
        Map<Role, Map<Integer, Scope>> cache = new LinkedHashMap<>();
        List<Assignment> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Role role = roles.get(i);
            if (!cache.containsKey(role)) {
                cache.put(role, scopes(c, role));
            }
            int scopeId = rows.get(i)[2];
            // A deleted scope gets id -1 so that it grants nothing
            Scope scope = cache.get(role).getOrDefault(scopeId, new Scope(-1, -1, -1, "Removed item"));
            result.add(new Assignment(rows.get(i)[0], rows.get(i)[1], role, scope));
        }
        return result;
    }

    /** Locks the system admin rows so two revocations cannot remove the last two at once. */
    public int lockSystemAdmins(Connection c) throws SQLException {
        String sql = "SELECT ra.id FROM role_assignments ra JOIN users u ON u.id = ra.user_id "
                + "WHERE ra.role = 'system_admin' AND ra.revoked_at IS NULL AND u.active FOR UPDATE";
        int count = 0;
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                count++;
            }
        }
        return count;
    }

    public void grant(Connection c, int userId, Role role, int scopeId, int actorId) throws SQLException {
        String sql = "INSERT INTO role_assignments (user_id, role, scope_type, scope_id, granted_by_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, role.code());
            ps.setString(3, role.scopeType());
            if (role == Role.SYSTEM_ADMIN) {
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(4, scopeId);
            }
            ps.setInt(5, actorId);
            ps.executeUpdate();
        }
    }

    public void revoke(Connection c, int assignmentId, int actorId) throws SQLException {
        String sql = "UPDATE role_assignments SET revoked_at = UTC_TIMESTAMP(), revoked_by_id = ? "
                + "WHERE id = ? AND revoked_at IS NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, actorId);
            ps.setInt(2, assignmentId);
            ps.executeUpdate();
        }
    }

    public void log(Connection c, int actorId, String action, int targetUserId, String details) throws SQLException {
        String sql = "INSERT INTO activity_logs (user_id, action, target_type, target_id, details) "
                + "VALUES (?, ?, 'user', ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, actorId);
            ps.setString(2, action);
            ps.setInt(3, targetUserId);
            ps.setString(4, details);
            ps.executeUpdate();
        }
    }
}
