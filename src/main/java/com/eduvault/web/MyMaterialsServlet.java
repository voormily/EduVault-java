package com.eduvault.web;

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

@WebServlet("/materials/mine")
public class MyMaterialsServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(MyMaterialsServlet.class.getName());
    private final MaterialService service = new MaterialService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("activeNav", "submissions");
        int userId = (Integer) req.getSession().getAttribute("userId");
        try {
            req.setAttribute("submissions", service.mySubmissions(userId));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Failed to load user submissions", e);
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            req.setAttribute("error", "Unable to load your submissions right now.");
        }
        req.getRequestDispatcher("/WEB-INF/views/materials-mine.jsp").forward(req, res);
    }
}
