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

@WebServlet("/courses")
public class CoursesServlet extends HttpServlet {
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
                        req.getParameter("code"), req.getParameter("title"), req.getParameter("credits"));
                case "place" -> service.placeCourse(userId, actor, req.getParameter("courseId"),
                        req.getParameter("programId"), req.getParameter("year"), req.getParameter("semester"));
                case "offering" -> service.addOffering(userId, actor, req.getParameter("courseId"),
                        req.getParameter("termId"), req.getParameter("section"));
                default -> throw new AuthException("Unknown action.");
            }
            res.sendRedirect(req.getContextPath() + "/courses?saved=1");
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
        req.getRequestDispatcher("/WEB-INF/views/courses.jsp").forward(req, res);
    }

    /** Set by AccessFilter. */
    @SuppressWarnings("unchecked")
    private static List<Assignment> actor(HttpServletRequest req) {
        return (List<Assignment>) req.getAttribute("assignments");
    }
}