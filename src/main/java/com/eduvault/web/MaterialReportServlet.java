package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/materials/report")
public class MaterialReportServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(MaterialReportServlet.class.getName());
    private final MaterialService service = new MaterialService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        String returnTo = req.getParameter("returnTo");
        String returnCourseId = req.getParameter("courseId");
        String returnQuery = req.getParameter("q");
        try {
            service.reportMaterial(userId, req.getParameter("materialId"), req.getParameter("reason"));
            if ("course".equals(returnTo) && isPositiveInt(returnCourseId)) {
                res.sendRedirect(req.getContextPath() + "/student/course?id=" + returnCourseId.strip() + "&reported=1");
                return;
            }
            if ("search".equals(returnTo)) {
                String qSuffix = (returnQuery != null && !returnQuery.isBlank())
                        ? "&q=" + URLEncoder.encode(returnQuery.strip(), StandardCharsets.UTF_8)
                        : "";
                res.sendRedirect(req.getContextPath() + "/student/search?reported=1" + qSuffix);
                return;
            }
            res.sendRedirect(req.getContextPath() + "/materials/report?reported=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error submitting material report", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to submit report right now.");
            show(req, res);
        }
    }

    private static boolean isPositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        try {
            return Integer.parseInt(raw.strip()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("activeNav", "search");
        String q = req.getParameter("q");
        try {
            req.setAttribute("query", q == null ? "" : q.strip());
            req.setAttribute("materials", service.searchApproved(q));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error loading approved materials", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to load materials right now.");
        }
        req.getRequestDispatcher("/WEB-INF/views/materials-report.jsp").forward(req, res);
    }
}
