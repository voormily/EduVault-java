package com.eduvault.testutil;

import com.eduvault.util.Db;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the isolated H2 test database for integration and end-to-end tests.
 * Refuses to execute if Db.getConnection() ever points at a non-test database.
 */
public final class TestDatabase {
    private static volatile boolean schemaInitialized = false;
    private static final List<String> RESET_TABLES = List.of(
            "review_delegations",
            "material_reports",
            "materials",
            "password_resets",
            "email_tokens",
            "activity_logs",
            "role_assignments",
            "course_offerings",
            "program_courses",
            "academic_terms",
            "courses",
            "users",
            "programs",
            "departments",
            "colleges"
    );

    private TestDatabase() {
    }

    public static synchronized void reset() throws SQLException, IOException {
        try (Connection c = Db.getConnection()) {
            assertIsolatedTestDatabase(c);
            if (!schemaInitialized) {
                executeSqlScript(c, "/sql/test-schema-h2.sql");
                schemaInitialized = true;
            }
            try (Statement st = c.createStatement()) {
                st.execute("SET REFERENTIAL_INTEGRITY FALSE");
                for (String table : RESET_TABLES) {
                    st.execute("TRUNCATE TABLE " + table + " RESTART IDENTITY");
                }
                st.execute("SET REFERENTIAL_INTEGRITY TRUE");
            }
        }
        cleanTestUploads();
    }

    public static Connection openVerifiedConnection() throws SQLException {
        Connection c = Db.getConnection();
        assertIsolatedTestDatabase(c);
        return c;
    }

    public static void cleanTestUploads() throws IOException {
        String dir = System.getenv("EDUVAULT_UPLOAD_DIR");
        if (dir == null || dir.isBlank()) {
            dir = System.getProperty("eduvault.upload.dir");
        }
        if (dir != null && !dir.isBlank() && dir.contains("test-uploads")) {
            Path root = Paths.get(dir);
            if (Files.exists(root)) {
                try (var walk = Files.walk(root)) {
                    walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
                }
            }
        }
    }

    private static void assertIsolatedTestDatabase(Connection c) throws SQLException {
        String url = c.getMetaData().getURL();
        if (url == null || (!url.startsWith("jdbc:h2:") && !url.contains("_test"))) {
            throw new IllegalStateException("Refusing to run tests against non-test database URL: " + url);
        }
    }

    private static void executeSqlScript(Connection c, String resourcePath) throws SQLException, IOException {
        String raw;
        try (InputStream in = TestDatabase.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Missing SQL resource: " + resourcePath);
            }
            raw = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        // Strip single-line SQL comments cleanly before splitting statements
        StringBuilder cleaned = new StringBuilder();
        for (String line : raw.split("\\R")) {
            String trimmed = line.strip();
            if (!trimmed.startsWith("--") && !trimmed.isEmpty()) {
                cleaned.append(line).append('\n');
            }
        }
        try (Statement st = c.createStatement()) {
            for (String stmt : cleaned.toString().split(";")) {
                String sql = stmt.strip();
                if (!sql.isEmpty()) {
                    st.execute(sql);
                }
            }
        }
    }

    /** H2 alias implementing MySQL FIELD(value, arg1, arg2, ...). */
    public static int mysqlField(String value, String a, String b, String c, String d) {
        if (value == null) return 0;
        if (value.equals(a)) return 1;
        if (value.equals(b)) return 2;
        if (value.equals(c)) return 3;
        if (value.equals(d)) return 4;
        return 0;
    }

    /** H2 alias implementing MySQL UTC_TIMESTAMP(). */
    public static Timestamp utcTimestamp() {
        return Timestamp.from(Instant.now());
    }
}
