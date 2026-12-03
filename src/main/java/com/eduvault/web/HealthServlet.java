package com.eduvault.web;

import com.eduvault.util.Db;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@WebServlet("/health")
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try (Connection c = Db.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                     "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE()")) {
            rs.next();
            res.setContentType("text/plain");
            res.getWriter().println("Database connected. Tables: " + rs.getInt(1));
        } catch (SQLException e) {
            log("Database check failed", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Database connection failed");
        }
    }
}
