package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.service.AuthException;
import com.eduvault.service.CatalogService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/courses")
public class CoursesServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(CoursesServlet.class.getName());
    private final CatalogService service = new CatalogService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        List<Assignment> actor = actor(req);
        try {
            switch (String.valueOf(req.getParameter("action"))) {
                case "term" -> service.addTerm(userId, actor, req.getParameter("year"),
                        req.getParameter("semester"), req.getParameter("current") != null);
                case "course" -> service.addCourse(userId, actor, req.getParameter("departmentId"),
                        req.getParameter("code"), req.getParameter("title"),
                        req.getParameter("credits"), req.getParameter("description"));
                case "courseActive" -> service.setCourseActive(userId, actor, req.getParameter("courseId"),
                        "true".equalsIgnoreCase(req.getParameter("active")));
                case "place" -> service.placeCourse(userId, actor, req.getParameter("courseId"),
                        req.getParameter("programId"), req.getParameter("year"),
                        req.getParameter("semester"), req.getParameter("elective") != null);
                case "offering" -> service.addOffering(userId, actor, req.getParameter("courseId"),
                        req.getParameter("termId"), req.getParameter("section"), req.getParameter("status"));
                case "offeringStatus" -> service.updateOfferingStatus(userId, actor,
                        req.getParameter("offeringId"), req.getParameter("status"));
                case "assignInstructor" -> service.assignInstructor(userId, actor,
                        req.getParameter("offeringId"), req.getParameter("email"));
                case "revokeInstructor" -> service.revokeInstructor(userId, actor,
                        req.getParameter("assignmentId"));
                default -> throw new AuthException("Unknown action.");
            }
            res.sendRedirect(req.getContextPath() + "/courses?saved=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error handling POST /courses", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "A database error occurred. Please check your input or try again.");
            show(req, res);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String query = req.getParameter("q");
        Integer programId = parseOptionalInt(req.getParameter("programId"));
        try {
            service.overview(actor(req), query, programId).forEach(req::setAttribute);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error loading /courses overview", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to load courses right now.");
        }
        req.getRequestDispatcher("/WEB-INF/views/courses.jsp").forward(req, res);
    }

    private static Integer parseOptionalInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Set by AccessFilter. */
    @SuppressWarnings("unchecked")
    private static List<Assignment> actor(HttpServletRequest req) {
        return (List<Assignment>) req.getAttribute("assignments");
    }
}
