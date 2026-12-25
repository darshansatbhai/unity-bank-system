package com.bank.servlet;

import com.bank.model.User;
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
 * LoginServlet.java        URL: /login
 * Package: com.bank.servlet
 * Service used: AuthenticationService.loginCustomer()
 *
 * GET  : shows the login form             -> views/auth/login.jsp
 * POST : form fields: email, password
 *        success -> new session, customer saved in session, redirect to /dashboard
 *        error   -> login.jsp again with ${errorMessage}
 */
@WebServlet("/login")
public class LoginServlet extends BaseServlet {

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (getLoggedInUser(request) != null) {
            redirect(request, response, "/dashboard");
            return;
        }
        forward(request, response, "auth/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            User user = authService.loginCustomer(
                    request.getParameter("email"), request.getParameter("password"));

            // login is correct: create a fresh session and remember the customer
            HttpSession session = startNewSession(request);
            session.setAttribute(Constants.SESSION_USER, user);
            redirect(request, response, "/dashboard");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            forward(request, response, "auth/login.jsp");
        }
    }
}
