package com.eduvault.service;

import com.eduvault.dao.ProgramDao;
import com.eduvault.dao.TokenDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Program;
import com.eduvault.model.User;
import com.eduvault.util.Db;
import com.eduvault.util.Mailer;
import com.eduvault.util.Passwords;
import com.eduvault.util.Tokens;
import jakarta.mail.MessagingException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Year;
import java.util.List;
import java.util.OptionalInt;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/** Registration, verification and login rules. Safe to share between request threads. */
public class AuthService {
    private static final Logger LOG = Logger.getLogger(AuthService.class.getName());
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final String BAD_LOGIN = "Invalid email or password.";

    private final UserDao users = new UserDao();
    private final TokenDao tokens = new TokenDao();
    private final ProgramDao programs = new ProgramDao();

    public List<Program> listPrograms() throws SQLException {
        try (Connection c = Db.getConnection()) {
            return programs.findAll(c);
        }
    }

    /** Creates a student account and emails a verification link. Returns a message for the user. */
    public String register(String fullName, String email, String password, String confirm,
                           String programId, String entryYear) throws SQLException {
        String name = clean(fullName);
        String address = clean(email);
        if (name.length() < 2 || name.length() > 120) {
            throw new AuthException("Full name must be between 2 and 120 characters.");
        }
        if (address.length() > 255 || !EMAIL.matcher(address).matches()) {
            throw new AuthException("Enter a valid email address.");
        }
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new AuthException("Password must be 8 to 128 characters long.");
        }
        if (!password.equals(confirm)) {
            throw new AuthException("Passwords must match.");
        }
        int year = number(entryYear, "Select your entry year.");
        if (year < 2015 || year > Year.now().getValue()) {
            throw new AuthException("Select a valid entry year.");
        }
        int chosen = number(programId, "Select your program.");
        String passwordHash = Passwords.hash(password);
        String token = Tokens.random();

        try (Connection c = Db.getConnection()) {
            Program program = programs.findAll(c).stream()
                    .filter(p -> p.id() == chosen)
                    .findFirst()
                    .orElseThrow(() -> new AuthException("Selected program was not found."));
            c.setAutoCommit(false);
            try {
                if (users.findByEmail(c, address).isPresent()) {
                    throw new AuthException("A user with this email address already exists.");
                }
                int id = users.insertStudent(c, address, name, passwordHash, program, year);
                tokens.insert(c, id, Tokens.sha256(token));
                c.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                throw new AuthException("A user with this email address already exists.");
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        return sendLink(address, token)
                ? "Account created. Check your email for the verification link."
                : "Account created, but the email could not be sent. Try logging in to get a new link.";
    }

    public boolean verify(String token) throws SQLException {
        if (token == null || token.isBlank()) {
            return false;
        }
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                OptionalInt userId = tokens.consume(c, Tokens.sha256(token));
                if (userId.isPresent()) {
                    users.markEmailVerified(c, userId.getAsInt());
                }
                c.commit();
                return userId.isPresent();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public User login(String email, String password) throws SQLException {
        if (clean(email).isEmpty() || password == null || password.length() > 128) {
            throw new AuthException(BAD_LOGIN);
        }
        try (Connection c = Db.getConnection()) {
            User user = users.findByEmail(c, email).orElseThrow(() -> new AuthException(BAD_LOGIN));
            if (!Passwords.matches(password, user.passwordHash())) {
                throw new AuthException(BAD_LOGIN);
            }
            if (!user.active()) {
                throw new AuthException("Your account has been deactivated. Please contact an administrator.");
            }
            if (!user.emailVerified()) {
                String token = Tokens.random();
                tokens.insert(c, user.id(), Tokens.sha256(token));
                throw new AuthException(sendLink(user.email(), token)
                        ? "Verify your email first. We sent you a new link."
                        : "Verify your email first. The email could not be sent, try again later.");
            }
            users.touchLastLogin(c, user.id());
            return user;
        }
    }

    private boolean sendLink(String email, String token) {
        String link = Mailer.env("APP_URL", "http://localhost:8080/eduvault") + "/verify?token=" + token;
        try {
            Mailer.send(email, "Verify your EduVault account",
                    "Open this link within 24 hours to verify your account:\n\n" + link);
            return true;
        } catch (MessagingException e) {
            LOG.log(Level.WARNING, "Could not send verification email", e);
            return false;
        }
    }

    private static String clean(String value) {
        return value == null ? "" : value.strip();
    }

    private static int number(String value, String error) {
        try {
            return Integer.parseInt(clean(value));
        } catch (NumberFormatException e) {
            throw new AuthException(error);
        }
    }
}
