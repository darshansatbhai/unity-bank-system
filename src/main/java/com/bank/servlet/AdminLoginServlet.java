package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.service.AuthenticationService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * AdminLoginServlet.java        URL: /admin/login
 * Package: com.bank.servlet
 * Service used: AuthenticationService.loginAdmin()  (also writes the login in admin logs)
 *
 * GET  : shows the admin login form       -> views/auth/admin-login.jsp
 * POST : form fields: username, password
 *        success -> new session, admin saved in session, redirect to /admin/dashboard
 *        error   -> admin-login.jsp again with ${errorMessage}
 */
@WebServlet("/admin/login")
public class AdminLoginServlet extends BaseServlet {

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (getLoggedInAdmin(request) != null) {
            redirect(request, response, "/admin/dashboard");
            return;
        }
        forward(request, response, "auth/admin-login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Admin admin = authService.loginAdmin(request.getParameter("username"),
                    request.getParameter("password"), request.getRemoteAddr());

            HttpSession session = startNewSession(request);
            session.setAttribute(Constants.SESSION_ADMIN, admin);
            redirect(request, response, "/admin/dashboard");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            forward(request, response, "auth/admin-login.jsp");
        }
    }
}
