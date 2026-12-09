package com.eduvault.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/materials/submit")
@MultipartConfig(fileSizeThreshold = 65536, maxFileSize = 52428800L, maxRequestSize = 54525952L)
public class MaterialsSubmitServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(MaterialsSubmitServlet.class.getName());
    private final MaterialService service = new MaterialService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        try {
            Part filePart = req.getPart("file");
            service.submit(
                    userId,
                    req.getParameter("courseId"),
                    req.getParameter("type"),
                    req.getParameter("title"),
                    req.getParameter("description"),
                    filePart,
                    req.getParameter("driveUrl"),
                    req.getParameter("externalUrl"),
                    req.getParameter("academicYear"),
                    req.getParameter("examSemester"),
                    getServletContext());
            res.sendRedirect(req.getContextPath() + "/materials/mine?submitted=1");
        } catch (AuthException e) {
            res.setStatus(e.status());
            req.setAttribute("error", e.getMessage());
            show(req, res);
        } catch (IllegalStateException e) {
            LOG.log(Level.WARNING, "Multipart upload rejected", e);
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            req.setAttribute("error", "Upload exceeds the allowed request size.");
            show(req, res);
        } catch (SQLException | IOException e) {
            LOG.log(Level.SEVERE, "Error saving submitted material", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to save your submission right now.");
            show(req, res);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("activeNav", "submit");
        try {
            req.setAttribute("courses", service.listCoursesForSubmission());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to load courses for submission", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to load courses right now.");
        }
        req.getRequestDispatcher("/WEB-INF/views/materials-submit.jsp").forward(req, res);
    }
}
