package com.bank.servlet;

import com.bank.service.AuthenticationService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * ResetPasswordServlet.java        URL: /reset-password
 * Package: com.bank.servlet
 * Services used: AuthenticationService.isResetTokenValid(), resetPassword()
 *
 * GET  /reset-password?token=...  : checks the token
 *        request attribute "tokenValid" (Boolean) and "token" are set
 *        -> views/auth/reset-password.jsp
 * POST : form fields: token, newPassword, confirmPassword
 *        success -> /login with a success message
 *        error   -> reset-password.jsp again with ${errorMessage}
 */
@WebServlet("/reset-password")
public class ResetPasswordServlet extends BaseServlet {

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = getText(request, "token");
        boolean valid = false;
        try {
            valid = authService.isResetTokenValid(token);
            if (!valid) {
                request.setAttribute("errorMessage", "This reset link is invalid or has expired.");
            }
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        request.setAttribute("tokenValid", valid);
        request.setAttribute("token", token);
        forward(request, response, "auth/reset-password.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = getText(request, "token");
        try {
            authService.resetPassword(token, request.getParameter("newPassword"),
                    request.getParameter("confirmPassword"));
            setSuccess(request, "Password changed successfully. Please login with your new password.");
            redirect(request, response, "/login");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("tokenValid", true);   // show the form again
            request.setAttribute("token", token);
            forward(request, response, "auth/reset-password.jsp");
        }
    }
}
