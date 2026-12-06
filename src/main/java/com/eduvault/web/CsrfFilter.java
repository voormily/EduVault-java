package com.eduvault.web;

import com.eduvault.util.Tokens;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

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
        if ("POST".equals(req.getMethod())) {
            String supplied = req.getParameter("csrf");
            String contentType = req.getContentType();
            if (supplied == null && contentType != null && contentType.toLowerCase().startsWith("multipart/form-data")) {
                try {
                    Part csrfPart = req.getPart("csrf");
                    if (csrfPart != null) {
                        try (InputStream in = csrfPart.getInputStream()) {
                            supplied = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                        }
                    }
                } catch (IllegalStateException e) {
                    res.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "Upload request could not be processed or exceeds size limits.");
                    return;
                }
            }
            if (!token.equals(supplied)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Form expired. Reload the page and try again.");
                return;
            }
        }
        chain.doFilter(req, res);
    }
}
