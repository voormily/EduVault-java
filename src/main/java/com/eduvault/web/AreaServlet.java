package com.eduvault.web;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Redirects legacy staff area bookmarks to the read-only /staff overview. */
@WebServlet(urlPatterns = { "/instructor/*", "/dean/*", "/college/*", "/admin/*" })
public class AreaServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.sendRedirect(req.getContextPath() + "/staff");
    }
}
