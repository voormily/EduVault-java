package com.eduvault.web;

import com.eduvault.util.Tokens;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/** Rejects form posts that do not carry this session's secret token. */
@WebFilter("/*")
public class CsrfFilter extends HttpFilter {
    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String token = (String) session.getAttribute("csrf");
        if (token == null) {
            token = Tokens.random();
            session.setAttribute("csrf", token);
        }
        if ("POST".equals(req.getMethod()) && !token.equals(req.getParameter("csrf"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload the page and try again.");
            return;
        }
        chain.doFilter(req, res);
    }
}
