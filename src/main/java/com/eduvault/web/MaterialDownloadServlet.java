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
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/materials/download")
public class MaterialDownloadServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(MaterialDownloadServlet.class.getName());
    private final MaterialService service = new MaterialService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int userId = (Integer) req.getSession().getAttribute("userId");
        @SuppressWarnings("unchecked")
        List<Assignment> actor = (List<Assignment>) req.getAttribute("assignments");
        try {
            MaterialService.DownloadPayload payload = service.prepareDownload(
                    userId, actor, req.getParameter("id"), getServletContext());
            res.setContentType(payload.mimeType());
            res.setHeader("X-Content-Type-Options", "nosniff");
            res.setHeader("Content-Disposition", "attachment; filename=\"" + payload.downloadFilename() + "\"");
            if (payload.sizeBytes() >= 0 && payload.sizeBytes() <= Integer.MAX_VALUE) {
                res.setContentLengthLong(payload.sizeBytes());
            }
            Files.copy(payload.file(), res.getOutputStream());
        } catch (AuthException e) {
            if (e.status() == HttpServletResponse.SC_FORBIDDEN) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.setAttribute("error", e.getMessage());
                req.getRequestDispatcher("/WEB-INF/views/forbidden.jsp").forward(req, res);
            } else {
                res.sendError(e.status(), e.getMessage());
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error during download", e);
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to download file.");
        }
    }
}
