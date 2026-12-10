package com.eduvault.web;

import com.eduvault.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * "Check your email" page. Only works for the address this session registered
 * or signed in with.
 */
@WebServlet("/verify/resend")
public class ResendVerificationServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = (String) req.getSession().getAttribute("pendingEmail");
        if (email == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            req.setAttribute("waitSeconds", auth.secondsUntilResend(email));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/verify-pending.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = (String) req.getSession().getAttribute("pendingEmail");
        if (email == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            boolean ok = auth.resend(email);
            res.sendRedirect(req.getContextPath() + "/verify/resend" + (ok ? "" : "?failed=1"));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}