package com.eduvault.web;

import com.eduvault.service.AuthService;
import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/verify")
public class VerifyServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final RoleService roleService = new RoleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            boolean verified = auth.verify(req.getParameter("token"));
            HttpSession session = req.getSession(false);
            Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
            if (verified && userId != null) {
                PortalRouter.redirectForUser(req, res, userId, roleService);
                return;
            }
            req.setAttribute("message", verified
                    ? "Email verified. You can now log in."
                    : "This link is invalid or expired. Log in to get a new one.");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.getRequestDispatcher("/WEB-INF/views/message.jsp").forward(req, res);
    }
}
