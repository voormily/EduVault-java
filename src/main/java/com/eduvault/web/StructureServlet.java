package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.service.AuthException;
import com.eduvault.service.StructureService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/structure")
public class StructureServlet extends HttpServlet {
    private final StructureService service = new StructureService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        List<Assignment> actor = actor(req);
        try {
            String action = String.valueOf(req.getParameter("action"));
            switch (action) {
                case "college" -> service.addCollege(userId, actor,
                        req.getParameter("name"), req.getParameter("code"));
                case "department" -> service.addDepartment(userId, actor,
                        req.getParameter("collegeId"), req.getParameter("name"), req.getParameter("code"));
                case "program" -> service.addProgram(userId, actor,
                        req.getParameter("departmentId"), req.getParameter("name"), req.getParameter("code"),
                        req.getParameter("level"), req.getParameter("years"));
                default -> throw new AuthException("Unknown action.");
            }
            // redirect so that refreshing the page does not submit the form again
            res.sendRedirect(req.getContextPath() + "/structure?saved=1");
        } catch (AuthException e) {
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            service.overview(actor(req)).forEach(req::setAttribute);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
        req.setAttribute("systemAdmin", StructureService.isSystemAdmin(actor(req)));
        req.getRequestDispatcher("/WEB-INF/views/structure.jsp").forward(req, res);
    }

    /** Set by AccessFilter. */
    @SuppressWarnings("unchecked")
    private static List<Assignment> actor(HttpServletRequest req) {
        return (List<Assignment>) req.getAttribute("assignments");
    }
}