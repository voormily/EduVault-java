package com.eduvault.web;

import com.eduvault.service.AccountService;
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
 *   GET       /student                  -> dashboard (or course if ?courseId= / search if ?q=)
 *   GET       /student/courses          -> grouped curriculum
 *   GET       /student/course?id=       -> single course materials + report dialog
 *   GET       /student/search?q=        -> search approved materials
 *   GET/POST  /student/profile          -> edit display name (read-only academic details)
 *   GET/POST  /student/settings         -> change password, theme preference, logout
 */
@WebServlet("/student/*")
public class StudentServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(StudentServlet.class.getName());
    private final StudentService service = new StudentService();
    private final AccountService accounts = new AccountService();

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
            if ("/profile".equals(path)) {
                showProfile(req, res, userId);
                return;
            }
            if ("/settings".equals(path)) {
                showSettings(req, res, userId);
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
            LOG.log(Level.SEVERE, "Database error in StudentServlet GET", e);
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        String path = req.getPathInfo();
        try {
            if ("/profile".equals(path)) {
                String updatedName = accounts.updateFullName(userId, req.getParameter("fullName"));
                req.getSession().setAttribute("userName", updatedName);
                res.sendRedirect(req.getContextPath() + "/student/profile?saved=1");
                return;
            }
            if ("/settings".equals(path)) {
                accounts.changePassword(
                        userId,
                        req.getParameter("currentPassword"),
                        req.getParameter("newPassword"),
                        req.getParameter("confirmPassword"),
                        req.getSession().getId());
                res.sendRedirect(req.getContextPath() + "/student/settings?saved=1");
                return;
            }
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            try {
                if ("/profile".equals(path)) {
                    showProfile(req, res, userId);
                } else {
                    showSettings(req, res, userId);
                }
            } catch (SQLException se) {
                LOG.log(Level.SEVERE, "Database error reloading student view after validation failure", se);
                throw new ServletException(se);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error in StudentServlet POST", e);
            throw new ServletException(e);
        }
    }

    private void showProfile(HttpServletRequest req, HttpServletResponse res, int userId)
            throws ServletException, IOException, SQLException {
        req.setAttribute("activeNav", "profile");
        req.setAttribute("studentInfo", service.studentProfileSummary(userId));
        req.getRequestDispatcher("/WEB-INF/views/student-profile.jsp").forward(req, res);
    }

    private void showSettings(HttpServletRequest req, HttpServletResponse res, int userId)
            throws ServletException, IOException, SQLException {
        req.setAttribute("activeNav", "settings");
        req.setAttribute("studentInfo", service.studentProfileSummary(userId));
        req.getRequestDispatcher("/WEB-INF/views/student-settings.jsp").forward(req, res);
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
