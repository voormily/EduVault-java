package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalInt;

/**
 * JDBC data access for signed-out password reset tokens.
 */
public class PasswordResetDao {
    public static final int LIFETIME_MINUTES = 30;

    public void insert(Connection c, int userId, String tokenHash) throws SQLException {
        try (PreparedStatement revokeOld = c.prepareStatement(
                "UPDATE password_resets SET used_at = UTC_TIMESTAMP() WHERE user_id = ? AND used_at IS NULL")) {
            revokeOld.setInt(1, userId);
            revokeOld.executeUpdate();
        }
        String sql = "INSERT INTO password_resets (user_id, token_hash, expires_at, created_at) "
                + "VALUES (?, ?, UTC_TIMESTAMP() + INTERVAL ? MINUTE, UTC_TIMESTAMP())";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, tokenHash);
            ps.setInt(3, LIFETIME_MINUTES);
            ps.executeUpdate();
        }
    }

    /**
     * Exponential cooldown matching email verification: 60s, 2m, 4m, 8m, max 15m.
     */
    public int secondsUntilResend(Connection c, int userId) throws SQLException {
        String sql = "SELECT COUNT(*), TIMESTAMPDIFF(SECOND, MAX(created_at), UTC_TIMESTAMP()) "
                + "FROM password_resets WHERE user_id = ? "
                + "AND created_at > UTC_TIMESTAMP() - INTERVAL 60 MINUTE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int sent = rs.getInt(1);
                if (sent == 0) {
                    return 0;
                }
                int cooldown = Math.min(60 << Math.min(sent - 1, 4), 900);
                return Math.max(0, cooldown - rs.getInt(2));
            }
        }
    }

    public boolean isValid(Connection c, String tokenHash) throws SQLException {
        String sql = "SELECT 1 FROM password_resets "
                + "WHERE token_hash = ? AND used_at IS NULL AND expires_at > UTC_TIMESTAMP() LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Marks a valid reset token as used and returns its user id. Call inside a transaction. */
    public OptionalInt consume(Connection c, String tokenHash) throws SQLException {
        String find = "SELECT user_id FROM password_resets WHERE token_hash = ? "
                + "AND used_at IS NULL AND expires_at > UTC_TIMESTAMP() FOR UPDATE";
        int userId;
        try (PreparedStatement ps = c.prepareStatement(find)) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return OptionalInt.empty();
                }
                userId = rs.getInt(1);
            }
        }
        String use = "UPDATE password_resets SET used_at = UTC_TIMESTAMP() WHERE token_hash = ? AND used_at IS NULL";
        try (PreparedStatement ps = c.prepareStatement(use)) {
            ps.setString(1, tokenHash);
            if (ps.executeUpdate() != 1) {
                return OptionalInt.empty();
            }
        }
        return OptionalInt.of(userId);
    }
}
