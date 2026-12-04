package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/roles")
public class RolesServlet extends HttpServlet {
    private final RoleService service = new RoleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int actorId = (Integer) req.getSession().getAttribute("userId");
        try {
            if ("grant".equals(req.getParameter("action"))) {
                service.grant(actorId, req.getParameter("email"), req.getParameter("choice"));
                req.setAttribute("notice", "Role granted.");
            } else if ("revoke".equals(req.getParameter("action"))) {
                service.revoke(actorId, req.getParameter("assignmentId"));
                req.setAttribute("notice", "Role revoked.");
            }
        } catch (AuthException e) {
            req.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        show(req, res);
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = req.getParameter("email");
        if (email != null && !email.isBlank()) {
            try {
                req.setAttribute("found", service.lookup((Integer) req.getSession().getAttribute("userId"), email));
            } catch (AuthException e) {
                req.setAttribute("error", e.getMessage());
            } catch (SQLException e) {
                throw new ServletException(e);
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/roles.jsp").forward(req, res);
    }
}
