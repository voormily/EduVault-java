package com.eduvault.dao;

import com.eduvault.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Locale;
import java.util.Optional;

/** Methods take a Connection so a service can group several calls in one transaction. */
public class UserDao {

    public Optional<User> findByEmail(Connection c, String email) throws SQLException {
        String sql = "SELECT id, email, full_name, password_hash, active FROM users WHERE email = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, normalize(email));
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("password_hash"),
                        rs.getBoolean("active")));
            }
        }
    }

    /** Inserts a user and returns the new id. */
    public int insert(Connection c, String email, String fullName, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (email, full_name, password_hash) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, normalize(email));
            ps.setString(2, fullName.strip());
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
