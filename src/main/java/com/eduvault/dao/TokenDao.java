package com.eduvault.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.OptionalInt;

public class TokenDao {

    public void insert(Connection c, int userId, String tokenHash) throws SQLException {
        String sql = "INSERT INTO email_tokens (user_id, token_hash, expires_at) "
                + "VALUES (?, ?, UTC_TIMESTAMP() + INTERVAL 24 HOUR)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, tokenHash);
            ps.executeUpdate();
        }
    }

    /** Marks a valid token as used and returns its user id. Call inside a transaction. */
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
