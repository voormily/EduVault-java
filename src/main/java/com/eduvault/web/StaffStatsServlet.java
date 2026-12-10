package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.service.AuthException;
import com.eduvault.service.RoleRouting;
import com.eduvault.service.RoleService;
import com.eduvault.service.StaffStatsService;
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
 * Read-only web overview for staff roles. All management operations stay in the desktop app.
 */
@WebServlet("/staff")
public class StaffStatsServlet extends HttpServlet {
    private final RoleService roleService = new RoleService();
    private final StaffStatsService statsService = new StaffStatsService();

    @Override
    @SuppressWarnings("unchecked")
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try {
            List<Assignment> assignments = (List<Assignment>) req.getAttribute("assignments");
            if (assignments == null) {
                Optional<RoleService.Current> current = roleService.current(userId);
                if (current.isEmpty() || !current.get().user().emailVerified()) {
                    session.invalidate();
                    res.sendRedirect(req.getContextPath() + "/login");
                    return;
                }
                assignments = current.get().assignments();
            }

            List<Role> held = RoleRouting.orderedRoles(assignments);
            Role requestedRole = (Role) req.getAttribute("activeRole");
            if (requestedRole == null || !requestedRole.isStaff() || !held.contains(requestedRole)) {
                Role sessionRole = Role.fromCodeOrNull((String) session.getAttribute("activeRole"));
                Optional<Role> staffRole = RoleRouting.resolveStaffRole(held, sessionRole, null);
                if (staffRole.isEmpty()) {
                    res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    req.setAttribute("roles", held);
                    req.setAttribute("noRoles", held.isEmpty());
                    req.setAttribute("error", "A staff role is required to access the staff overview.");
                    req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
                    return;
                }
                requestedRole = staffRole.get();
                session.setAttribute("activeRole", requestedRole.code());
            }

            StaffStatsService.StaffOverview overview = statsService.loadOverview(requestedRole, assignments);
            req.setAttribute("roles", held);
            req.setAttribute("activeRole", requestedRole);
            req.setAttribute("overview", overview);
            req.getRequestDispatcher("/WEB-INF/views/staff-stats.jsp").forward(req, res);
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
