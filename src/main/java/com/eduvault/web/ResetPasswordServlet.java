package com.eduvault.web;

import com.eduvault.service.AccountService;
import com.eduvault.service.AuthException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/password/reset")
public class ResetPasswordServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ResetPasswordServlet.class.getName());
    private final AccountService accounts = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String token = req.getParameter("token");
        try {
            boolean valid = accounts.isResetTokenValid(token);
            req.setAttribute("validToken", valid);
            req.setAttribute("token", token == null ? "" : token.strip());
            req.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error loading /password/reset", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String token = req.getParameter("token");
        try {
            accounts.resetPassword(token, req.getParameter("password"), req.getParameter("confirm"));
            res.sendRedirect(req.getContextPath() + "/login?reset=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            if (e.status() == HttpServletResponse.SC_GONE) {
                req.setAttribute("validToken", false);
            } else {
                req.setAttribute("validToken", true);
                req.setAttribute("token", token == null ? "" : token.strip());
                req.setAttribute("error", e.getMessage());
            }
            req.getRequestDispatcher("/WEB-INF/views/reset-password.jsp").forward(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error processing /password/reset", e);
            throw new ServletException(e);
        }
    }
}
