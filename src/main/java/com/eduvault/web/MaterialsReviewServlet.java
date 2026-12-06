package com.eduvault.web;

import com.eduvault.model.Assignment;
import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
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

@WebServlet("/materials/review")
public class MaterialsReviewServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(MaterialsReviewServlet.class.getName());
    private final MaterialService service = new MaterialService();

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
                case "approve" -> service.reviewDecision(userId, actor, req.getParameter("materialId"),
                        true, req.getParameter("reviewNote"));
                case "reject" -> service.reviewDecision(userId, actor, req.getParameter("materialId"),
                        false, req.getParameter("reviewNote"));
                case "markOfficial" -> service.markOfficial(userId, actor, req.getParameter("materialId"));
                case "deprecate" -> service.deprecate(userId, actor, req.getParameter("materialId"));
                case "restore" -> service.restore(userId, actor, req.getParameter("materialId"));
                case "delegate" -> service.grantDelegation(userId, actor,
                        req.getParameter("courseId"), req.getParameter("email"));
                case "revokeDelegation" -> service.revokeDelegation(userId, actor, req.getParameter("delegationId"));
                case "reportDeprecate" -> service.resolveReport(userId, actor, req.getParameter("reportId"), true);
                case "reportDismiss" -> service.resolveReport(userId, actor, req.getParameter("reportId"), false);
                default -> throw new AuthException("Unknown review action.");
            }
            res.sendRedirect(req.getContextPath() + "/materials/review?saved=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error in /materials/review", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "A database error occurred while processing the review action.");
            show(req, res);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        try {
            service.reviewOverview(userId, actor(req)).forEach(req::setAttribute);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error loading /materials/review", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to load the review queue right now.");
        }
        req.getRequestDispatcher("/WEB-INF/views/materials-review.jsp").forward(req, res);
    }

    @SuppressWarnings("unchecked")
    private static List<Assignment> actor(HttpServletRequest req) {
        return (List<Assignment>) req.getAttribute("assignments");
    }
}
