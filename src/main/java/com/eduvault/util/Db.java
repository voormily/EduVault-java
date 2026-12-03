package com.eduvault.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens MySQL connections. Settings come from environment variables. */
public final class Db {
    private static final String URL = env("DB_URL", "jdbc:mysql://localhost:3306/eduvault");
    private static final String USER = env("DB_USER", "eduvault");
    private static final String PASSWORD = env("DB_PASSWORD", "");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL driver not found", e);
        }
    }

    private Db() {
    }

    /** The caller must close the connection (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
