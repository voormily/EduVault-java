package com.eduvault.dao;

import com.eduvault.model.Program;
import com.eduvault.model.Role;
import com.eduvault.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Locale;
import java.util.Optional;

/** Methods take a Connection so a service can group several calls in one transaction. */
public class UserDao {

    public Optional<User> findByEmail(Connection c, String email) throws SQLException {
        return find(c, "email = ?", normalize(email));
    }

    public Optional<User> findById(Connection c, int id) throws SQLException {
        return find(c, "id = ?", id);
    }

    private Optional<User> find(Connection c, String condition, Object value) throws SQLException {
        String sql = "SELECT id, email, full_name, password_hash, active, email_verified_at "
                + "FROM users WHERE " + condition;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("password_hash"),
                        rs.getBoolean("active"),
                        rs.getString("email_verified_at") != null));
            }
        }
    }

    public int insertStudent(Connection c, String email, String fullName, String passwordHash,
                             Program program, int entryYear) throws SQLException {
        String sql = "INSERT INTO users (email, full_name, password_hash, college_id, department_id, "
                + "program_id, entry_year) VALUES (?, ?, ?, ?, ?, ?, ?)";
        int id;
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, normalize(email));
            ps.setString(2, fullName.strip());
            ps.setString(3, passwordHash);
            ps.setInt(4, program.collegeId());
            ps.setInt(5, program.departmentId());
            ps.setInt(6, program.id());
            ps.setInt(7, entryYear);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                id = keys.getInt(1);
            }
        }
        update(c, "INSERT INTO role_assignments (user_id, role, scope_type, scope_id, granted_by_id) "
                + "VALUES (?, 'student', 'department', ?, ?)", id, program.departmentId(), id);
        update(c, "INSERT INTO activity_logs (user_id, action, target_type, target_id) "
                + "VALUES (?, 'user.register', 'user', ?)", id, id);
        return id;
    }

    public void markEmailVerified(Connection c, int userId) throws SQLException {
        update(c, "UPDATE users SET email_verified_at = UTC_TIMESTAMP() WHERE id = ?", userId);
    }

    public void touchLastLogin(Connection c, int userId) throws SQLException {
        update(c, "UPDATE users SET last_login_at = UTC_TIMESTAMP() WHERE id = ?", userId);
    }

    public Optional<Role> findLastRole(Connection c, int userId) throws SQLException {
        String sql = "SELECT last_role FROM users WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.ofNullable(Role.fromCodeOrNull(rs.getString(1)));
            }
        }
    }

    public void updateLastRole(Connection c, int userId, Role role) throws SQLException {
        String sql = "UPDATE users SET last_role = ? WHERE id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (role == null) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, role.code());
            }
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void updateFullName(Connection c, int userId, String fullName) throws SQLException {
        String clean = fullName == null ? "" : fullName.strip();
        if (clean.length() < 2 || clean.length() > 120) {
            throw new IllegalArgumentException("Full name must be between 2 and 120 characters.");
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE users SET full_name = ? WHERE id = ?")) {
            ps.setString(1, clean);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public void updatePasswordHash(Connection c, int userId, String passwordHash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    private static void update(Connection c, String sql, int... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setInt(i + 1, params[i]);
            }
            ps.executeUpdate();
        }
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
