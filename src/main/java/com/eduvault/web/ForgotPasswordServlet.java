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

@WebServlet("/password/forgot")
public class ForgotPasswordServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(ForgotPasswordServlet.class.getName());
    private final AccountService accounts = new AccountService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/forgot-password.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            accounts.requestPasswordReset(req.getParameter("email"));
            res.sendRedirect(req.getContextPath() + "/password/forgot?sent=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            doGet(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error in /password/forgot", e);
            throw new ServletException(e);
        }
    }
}
