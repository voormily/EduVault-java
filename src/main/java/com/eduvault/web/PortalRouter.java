package com.eduvault.web;

import com.eduvault.model.Role;
import com.eduvault.service.RoleRouting;
import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Single post-authentication routing helper used by LoginServlet, VerifyServlet, and HomeServlet.
 * Never redirects to /home and avoids redirect loops for zero-role or unverified accounts.
 */
public final class PortalRouter {
    private PortalRouter() {
    }

    public static void redirectForUser(HttpServletRequest req, HttpServletResponse res, int userId, RoleService roleService)
            throws IOException, ServletException, SQLException {
        Optional<RoleService.Current> current = roleService.current(userId);
        if (current.isEmpty() || !current.get().user().emailVerified()) {
            HttpSession existing = req.getSession(false);
            if (existing != null) {
                existing.invalidate();
            }
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        List<Role> held = RoleRouting.orderedRoles(current.get().assignments());
        HttpSession session = req.getSession();
        if (held.isEmpty()) {
            session.removeAttribute("activeRole");
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("noRoles", true);
            req.setAttribute("roles", List.of());
            req.setAttribute("error", "Your account currently has no assigned roles. Please contact an administrator.");
            req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
            return;
        }

        Role sessionRole = Role.fromCodeOrNull((String) session.getAttribute("activeRole"));
        Role persistedLastRole = roleService.lastRole(userId).orElse(null);
        Role chosen = RoleRouting.resolveActiveRole(held, sessionRole, persistedLastRole).orElseThrow();

        session.setAttribute("activeRole", chosen.code());
        if (persistedLastRole != chosen) {
            roleService.saveLastRole(userId, chosen);
        }
        res.sendRedirect(req.getContextPath() + RoleRouting.targetPath(chosen));
    }
}
