package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalInt;

public class TokenDao {
    public static final int LIFETIME_MINUTES = 10;

    public void insert(Connection c, int userId, String tokenHash) throws SQLException {
        String sql = "INSERT INTO email_tokens (user_id, token_hash, expires_at) "
                + "VALUES (?, ?, UTC_TIMESTAMP() + INTERVAL ? MINUTE)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, tokenHash);
            ps.setInt(3, LIFETIME_MINUTES);
            ps.executeUpdate();
        }
    }

    /**
     * 0 if a new email may be sent now. The wait grows with each email sent in the
     * last hour:
     * 60s, 2 min, 4 min, 8 min, then 15 min. An email's send time is expires_at
     * minus the lifetime.
     */
    public int secondsUntilResend(Connection c, int userId) throws SQLException {
        String sql = "SELECT COUNT(*), TIMESTAMPDIFF(SECOND, MAX(expires_at) - INTERVAL ? MINUTE, UTC_TIMESTAMP()) "
                + "FROM email_tokens WHERE user_id = ? "
                + "AND expires_at > UTC_TIMESTAMP() - INTERVAL ? MINUTE "
                + "AND expires_at <= UTC_TIMESTAMP() + INTERVAL ? MINUTE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, LIFETIME_MINUTES);
            ps.setInt(2, userId);
            ps.setInt(3, 60 - LIFETIME_MINUTES);
            ps.setInt(4, LIFETIME_MINUTES);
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

    /**
     * Marks a valid token as used and returns its user id. Call inside a
     * transaction.
     */
    public OptionalInt consume(Connection c, String tokenHash) throws SQLException {
        String find = "SELECT user_id FROM email_tokens WHERE token_hash = ? "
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
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE email_tokens SET used_at = UTC_TIMESTAMP() WHERE token_hash = ?")) {
            ps.setString(1, tokenHash);
            ps.executeUpdate();
        }
        return OptionalInt.of(userId);
    }
}