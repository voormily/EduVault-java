package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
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
        try {
            service.reportMaterial(userId, req.getParameter("materialId"), req.getParameter("reason"));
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

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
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
