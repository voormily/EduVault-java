package com.eduvault.service;

import com.eduvault.dao.PasswordResetDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.User;
import com.eduvault.util.Db;
import com.eduvault.util.Mailer;
import com.eduvault.util.Passwords;
import com.eduvault.util.Tokens;
import com.eduvault.web.SessionRegistry;
import jakarta.mail.MessagingException;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.OptionalInt;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Student profile editing, password change, and signed-out password reset flows.
 */
public class AccountService {
    private static final Logger LOG = Logger.getLogger(AccountService.class.getName());
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserDao users = new UserDao();
    private final PasswordResetDao resets = new PasswordResetDao();
    private final StructureDao logs = new StructureDao();

    public String updateFullName(int userId, String fullName) throws SQLException {
        String clean = fullName == null ? "" : fullName.strip();
        if (clean.length() < 2 || clean.length() > 120) {
            throw new AuthException("Full name must be between 2 and 120 characters.");
        }
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                users.findById(c, userId).orElseThrow(() -> new AuthException("Account not found.", 404));
                users.updateFullName(c, userId, clean);
                logs.execute(c,
                        "INSERT INTO activity_logs (user_id, action, target_type, target_id, details) VALUES (?, ?, 'user', ?, ?)",
                        userId, "user.profile.update", userId, clean);
                c.commit();
                return clean;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void changePassword(int userId, String currentPassword, String newPassword, String confirmPassword,
                               String keepSessionId) throws SQLException {
        if (currentPassword == null || currentPassword.isEmpty() || currentPassword.length() > 128) {
            throw new AuthException("Enter your current password.");
        }
        validateNewPassword(newPassword, confirmPassword);
        try (Connection c = Db.getConnection()) {
            User user = users.findById(c, userId).orElseThrow(() -> new AuthException("Account not found.", 404));
            if (!Passwords.matches(currentPassword, user.passwordHash())) {
                throw new AuthException("Current password is incorrect.");
            }
            if (Passwords.matches(newPassword, user.passwordHash())) {
                throw new AuthException("New password must be different from your current password.");
            }
            String nextHash = Passwords.hash(newPassword);
            c.setAutoCommit(false);
            try {
                users.updatePasswordHash(c, userId, nextHash);
                logs.execute(c,
                        "INSERT INTO activity_logs (user_id, action, target_type, target_id) VALUES (?, ?, 'user', ?)",
                        userId, "user.password.change", userId);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        SessionRegistry.invalidateOthers(userId, keepSessionId);
    }

    /**
     * Always completes quietly without revealing whether the account exists or is
     * in cooldown. Sends a 30-minute reset link when eligible.
     */
    public void requestPasswordReset(String rawEmail) throws SQLException {
        String email = rawEmail == null ? "" : rawEmail.strip();
        if (email.isEmpty() || email.length() > 255 || !EMAIL.matcher(email).matches()) {
            throw new AuthException("Enter a valid email address.");
        }
        String rawToken = null;
        String recipient = null;
        try (Connection c = Db.getConnection()) {
            User user = users.findByEmail(c, email).orElse(null);
            if (user == null || !user.active() || !user.emailVerified()) {
                return;
            }
            if (resets.secondsUntilResend(c, user.id()) > 0) {
                return;
            }
            rawToken = Tokens.random();
            recipient = user.email();
            c.setAutoCommit(false);
            try {
                resets.insert(c, user.id(), Tokens.sha256(rawToken));
                logs.execute(c,
                        "INSERT INTO activity_logs (user_id, action, target_type, target_id) VALUES (?, ?, 'user', ?)",
                        user.id(), "user.password.reset_request", user.id());
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        sendResetEmail(recipient, rawToken);
    }

    public boolean isResetTokenValid(String rawToken) throws SQLException {
        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }
        try (Connection c = Db.getConnection()) {
            return resets.isValid(c, Tokens.sha256(rawToken.strip()));
        }
    }

    public void resetPassword(String rawToken, String newPassword, String confirmPassword) throws SQLException {
        if (rawToken == null || rawToken.isBlank()) {
            throw new AuthException("Reset link is invalid or has expired.", 400);
        }
        validateNewPassword(newPassword, confirmPassword);
        String nextHash = Passwords.hash(newPassword);
        int userId;
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                OptionalInt found = resets.consume(c, Tokens.sha256(rawToken.strip()));
                if (found.isEmpty()) {
                    c.rollback();
                    throw new AuthException("Reset link is invalid or has expired.", 410);
                }
                userId = found.getAsInt();
                users.updatePasswordHash(c, userId, nextHash);
                logs.execute(c,
                        "INSERT INTO activity_logs (user_id, action, target_type, target_id) VALUES (?, ?, 'user', ?)",
                        userId, "user.password.reset", userId);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        SessionRegistry.invalidateAll(userId);
    }

    private static void validateNewPassword(String password, String confirm) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new AuthException("New password must be 8 to 128 characters long.");
        }
        if (!password.equals(confirm)) {
            throw new AuthException("Passwords must match.");
        }
    }

    private static void sendResetEmail(String email, String token) {
        String link = Mailer.env("APP_URL", "http://localhost:8080/eduvault") + "/password/reset?token=" + token;
        try {
            Mailer.send(email, "Reset your EduVault password",
                    "Open this link within " + PasswordResetDao.LIFETIME_MINUTES
                            + " minutes to choose a new password:\n\n" + link
                            + "\n\nIf you did not request a password reset, you can safely ignore this message.");
        } catch (MessagingException e) {
            LOG.log(Level.WARNING, "Could not send password reset email", e);
        }
    }
}
