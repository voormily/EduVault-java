package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.service.RoleRouting;
import com.eduvault.service.RoleService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Requires a login for protected pages and the matching role for each area. */
@WebFilter(urlPatterns = { "/home", "/staff", "/staff/*", "/role/switch", "/roles", "/structure", "/courses", "/materials/*",
        "/student/*", "/instructor/*", "/dean/*", "/college/*", "/admin/*" })
public class AccessFilter extends HttpFilter {
    private final RoleService service = new RoleService();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        Optional<RoleService.Current> current;
        try {
            // read on every request, so revoking a role takes effect immediately
            current = userId == null ? Optional.empty() : service.current(userId);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        if (current.isEmpty() || !current.get().user().emailVerified()) {
            session.invalidate();
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        List<Assignment> assignments = current.get().assignments();
        List<Role> held = RoleRouting.orderedRoles(assignments);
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
        Role activeRole;
        if (sessionRole != null && held.contains(sessionRole)) {
            activeRole = sessionRole;
        } else {
            Role persisted;
            try {
                persisted = service.lastRole(userId).orElse(null);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            activeRole = RoleRouting.resolveActiveRole(held, null, persisted).orElseThrow();
            session.setAttribute("activeRole", activeRole.code());
            if (persisted != null && !held.contains(persisted)) {
                try {
                    service.saveLastRole(userId, activeRole);
                } catch (SQLException e) {
                    throw new ServletException(e);
                }
            }
        }

        boolean manager = held.stream().anyMatch(
                r -> r == Role.SYSTEM_ADMIN || r == Role.COLLEGE_ADMIN || r == Role.DEPARTMENT_DEAN);
        boolean hasStaff = RoleRouting.hasStaffRole(held);

        String path = req.getServletPath();
        if ("/roles".equals(path) || "/structure".equals(path)
                || "/courses".equals(path) || "/materials/review".equals(path)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("roles", held);
            req.setAttribute("activeRole", activeRole);
            req.setAttribute("error", "Management tools are only available in the EduVault desktop app.");
            req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
            return;
        }

        Role area = Arrays.stream(Role.values())
                .filter(r -> r.getArea().equals(path))
                .findFirst()
                .orElse(null);
        boolean structure = held.contains(Role.SYSTEM_ADMIN) || held.contains(Role.COLLEGE_ADMIN);
        boolean reviewerOrAdmin = held.stream().anyMatch(r -> r == Role.SYSTEM_ADMIN || r == Role.COLLEGE_ADMIN
                || r == Role.DEPARTMENT_DEAN || r == Role.INSTRUCTOR);
        if ((area != null && !held.contains(area)) || ("/staff".equals(path) && !hasStaff)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("roles", held);
            req.setAttribute("activeRole", activeRole);
            req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
            return;
        }

        Role effectiveRole = activeRole;
        if ("/student".equals(path) && activeRole != Role.STUDENT) {
            effectiveRole = Role.STUDENT;
            session.setAttribute("activeRole", effectiveRole.code());
        } else if (area != null && area.isStaff()) {
            effectiveRole = area;
            session.setAttribute("activeRole", effectiveRole.code());
        } else if ("/staff".equals(path) && !activeRole.isStaff()) {
            effectiveRole = RoleRouting.resolveStaffRole(held, null, null).orElse(activeRole);
            session.setAttribute("activeRole", effectiveRole.code());
        }

        req.setAttribute("assignments", assignments);
        req.setAttribute("roles", held);
        req.setAttribute("activeRole", effectiveRole);
        req.setAttribute("manager", manager);
        req.setAttribute("structure", structure);
        req.setAttribute("reviewerOrAdmin", reviewerOrAdmin);
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, res);
    }
}
