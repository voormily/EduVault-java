package com.eduvault.web;

import com.eduvault.model.Role;
import com.eduvault.service.RoleRouting;
import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * CSRF-protected POST endpoint for switching the active role when a user holds 2+ roles.
 */
@WebServlet("/role/switch")
public class RoleSwitchServlet extends HttpServlet {
    private final RoleService roleService = new RoleService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            Optional<RoleService.Current> current = roleService.current(userId);
            if (current.isEmpty() || !current.get().user().emailVerified()) {
                session.invalidate();
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }
            List<Role> held = RoleRouting.orderedRoles(current.get().assignments());
            Role requested = Role.fromCodeOrNull(req.getParameter("role"));
            if (requested == null || !held.contains(requested)) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.setAttribute("roles", held);
                req.setAttribute("noRoles", held.isEmpty());
                req.setAttribute("error", "You do not hold the selected role.");
                req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
                return;
            }

            roleService.saveLastRole(userId, requested);
            session.setAttribute("activeRole", requested.code());
            res.sendRedirect(req.getContextPath() + RoleRouting.targetPath(requested));
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
