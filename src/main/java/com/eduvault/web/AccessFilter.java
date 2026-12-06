package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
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
@WebFilter(urlPatterns = { "/home", "/roles", "/structure", "/courses", "/materials/*",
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
        if (current.isEmpty()) {
            session.invalidate();
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        List<Assignment> assignments = current.get().assignments();
        List<Role> held = assignments.stream().map(Assignment::role).distinct().toList();
        boolean manager = held.stream().anyMatch(
                r -> r == Role.SYSTEM_ADMIN || r == Role.COLLEGE_ADMIN || r == Role.DEPARTMENT_DEAN);

        String path = req.getServletPath();
        Role area = Arrays.stream(Role.values())
                .filter(r -> r.getArea().equals(path))
                .findFirst()
                .orElse(null);
        boolean structure = held.contains(Role.SYSTEM_ADMIN) || held.contains(Role.COLLEGE_ADMIN);
        boolean reviewerOrAdmin = held.stream().anyMatch(r -> r == Role.SYSTEM_ADMIN || r == Role.COLLEGE_ADMIN
                || r == Role.DEPARTMENT_DEAN || r == Role.INSTRUCTOR);
        boolean readMethod = "GET".equalsIgnoreCase(req.getMethod()) || "HEAD".equalsIgnoreCase(req.getMethod());
        if ((area != null && !held.contains(area)) || (path.equals("/roles") && !manager)
                || (path.equals("/structure") && !structure)
                || (path.equals("/courses") && !readMethod && !manager)
                || (path.equals("/materials/review") && !reviewerOrAdmin)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
            return;
        }
        req.setAttribute("assignments", assignments);
        req.setAttribute("roles", held);
        req.setAttribute("manager", manager);
        req.setAttribute("structure", structure);
        req.setAttribute("reviewerOrAdmin", reviewerOrAdmin);
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(req, res);
    }
}
