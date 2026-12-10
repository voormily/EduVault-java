package com.eduvault.web;

import com.eduvault.model.User;
import com.eduvault.service.AuthException;
import com.eduvault.service.AuthService;
import com.eduvault.service.RoleService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final RoleService roleService = new RoleService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            User user = auth.login(req.getParameter("email"), req.getParameter("password"));
            req.changeSessionId(); // prevents session fixation
            HttpSession session = req.getSession();
            session.setAttribute("userId", user.id());
            session.setAttribute("userName", user.fullName());
            session.removeAttribute("activeRole");
            PortalRouter.redirectForUser(req, res, user.id(), roleService);
        } catch (AuthService.UnverifiedException e) {
            req.getSession().setAttribute("pendingEmail", req.getParameter("email").strip());
            res.sendRedirect(req.getContextPath() + "/verify/resend" + (e.emailFailed() ? "?failed=1" : ""));
        } catch (AuthException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, res);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
