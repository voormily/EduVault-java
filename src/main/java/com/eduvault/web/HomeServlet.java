package com.eduvault.web;

import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/** Keeps legacy /home links working by redirecting straight to the active role's landing page. */
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final RoleService roleService = new RoleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Integer userId = session != null ? (Integer) session.getAttribute("userId") : null;
        if (userId == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        try {
            PortalRouter.redirectForUser(req, res, userId, roleService);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
