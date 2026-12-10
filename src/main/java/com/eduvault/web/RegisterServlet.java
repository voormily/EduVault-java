package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            boolean sent = auth.register(
                    req.getParameter("fullName"), req.getParameter("email"),
                    req.getParameter("password"), req.getParameter("confirm"),
                    req.getParameter("programId"), req.getParameter("entryYear"));
            req.getSession().setAttribute("pendingEmail", req.getParameter("email").strip());
            res.sendRedirect(req.getContextPath() + "/verify/resend" + (sent ? "" : "?failed=1"));
        } catch (AuthException e) {
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("programs", auth.listPrograms());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("thisYear", java.time.Year.now().getValue());
        req.getRequestDispatcher("/WEB-INF/views/register.jsp").forward(req, res);
    }
}
