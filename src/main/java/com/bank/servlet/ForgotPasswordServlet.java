package com.bank.servlet;

import com.bank.service.AuthenticationService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * ForgotPasswordServlet.java        URL: /forgot-password
 * Package: com.bank.servlet
 * Service used: AuthenticationService.createPasswordResetToken()
 *
 * GET  : shows the email form              -> views/auth/forgot-password.jsp
 * POST : form field: email
 *        The page always shows the same message (so nobody can find out which
 *        emails are registered).
 *        DEMO MODE: this project has no email server, so when the email exists the
 *        reset link is shown on the page in ${resetLink}. In a real bank this link
 *        would be sent by email and NOT shown on the screen.
 */
@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends BaseServlet {

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        forward(request, response, "auth/forgot-password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String token = authService.createPasswordResetToken(request.getParameter("email"));

            request.setAttribute("successMessage",
                    "If this email is registered, a password reset link has been created.");
            if (token != null) {
                // DEMO ONLY: shown on screen because there is no email service
                request.setAttribute("resetLink",
                        request.getContextPath() + "/reset-password?token=" + token);
            }
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "auth/forgot-password.jsp");
    }
}
