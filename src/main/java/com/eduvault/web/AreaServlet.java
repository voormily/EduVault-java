package com.eduvault.web;

import com.eduvault.model.Role;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;

/** Placeholder dashboards; AccessFilter decides who gets in. */
@WebServlet(urlPatterns = {"/student/*", "/instructor/*", "/dean/*", "/college/*", "/admin/*"})
public class AreaServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Role area = Arrays.stream(Role.values())
                .filter(r -> r.getArea().equals(req.getServletPath()))
                .findFirst()
                .orElseThrow();
        req.setAttribute("area", area);
        req.getRequestDispatcher("/WEB-INF/views/area.jsp").forward(req, res);
    }
}
