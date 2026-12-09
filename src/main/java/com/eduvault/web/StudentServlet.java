package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.StudentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Student portal routes:
 *   GET /student                  -> dashboard (or course if ?courseId= / search if ?q=)
 *   GET /student/courses          -> grouped curriculum
 *   GET /student/course?id=       -> single course materials + report dialog
 *   GET /student/search?q=        -> search approved materials
 */
@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(StudentServlet.class.getName());
    private final StudentService service = new StudentService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        String path = req.getPathInfo();
        try {
            if ("/courses".equals(path)) {
                req.setAttribute("activeNav", "courses");
                req.setAttribute("studentInfo", service.studentProfileSummary(userId));
                req.setAttribute("curriculum", service.curriculum(userId));
                req.getRequestDispatcher("/WEB-INF/views/student-courses.jsp").forward(req, res);
                return;
            }
            if ("/course".equals(path)) {
                String idParam = firstNonBlank(req.getParameter("id"), req.getParameter("courseId"));
                showCourse(req, res, idParam);
                return;
            }
            if ("/search".equals(path)) {
                showSearch(req, res, req.getParameter("q"));
                return;
            }
            if (path == null || "/".equals(path)) {
                String courseId = req.getParameter("courseId");
                if (courseId != null && !courseId.isBlank()) {
                    showCourse(req, res, courseId);
                    return;
                }
                String query = req.getParameter("q");
                if (query != null && !query.isBlank()) {
                    showSearch(req, res, query);
                    return;
                }
                req.setAttribute("activeNav", "dashboard");
                service.dashboard(userId).forEach(req::setAttribute);
                req.getRequestDispatcher("/WEB-INF/views/student-dashboard.jsp").forward(req, res);
                return;
            }
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (AuthException e) {
            res.sendError(e.status(), e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error in StudentServlet", e);
            throw new ServletException(e);
        }
    }

    private void showCourse(HttpServletRequest req, HttpServletResponse res, String courseId)
            throws ServletException, IOException, SQLException {
        req.setAttribute("activeNav", "courses");
        service.course(courseId).forEach(req::setAttribute);
        req.getRequestDispatcher("/WEB-INF/views/student-course.jsp").forward(req, res);
    }

    private void showSearch(HttpServletRequest req, HttpServletResponse res, String q)
            throws ServletException, IOException, SQLException {
        req.setAttribute("activeNav", "search");
        req.setAttribute("query", q == null ? "" : q.strip());
        req.setAttribute("materials", service.searchApproved(q));
        req.getRequestDispatcher("/WEB-INF/views/student-search.jsp").forward(req, res);
    }

    private static String firstNonBlank(String a, String b) {
        if (a != null && !a.isBlank()) {
            return a;
        }
        return b;
    }
}
