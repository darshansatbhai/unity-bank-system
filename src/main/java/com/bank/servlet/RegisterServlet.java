package com.bank.servlet;

import com.bank.service.AuthenticationService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * RegisterServlet.java        URL: /register
 * Package: com.bank.servlet
 * Service used: AuthenticationService.registerCustomer()
 *
 * GET  : shows the registration form       -> views/auth/register.jsp
 * POST : form fields: fullName, email, mobile, dateOfBirth, address,
 *        password, confirmPassword, pin, confirmPin
 *        success -> /login (with a success message)
 *        error   -> register.jsp again with ${errorMessage} (JSP refills fields with ${param.xxx})
 */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (getLoggedInUser(request) != null) {
            redirect(request, response, "/dashboard");   // already logged in
            return;
        }
        forward(request, response, "auth/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pin = request.getParameter("pin");
        String confirmPin = request.getParameter("confirmPin");

        try {
            if (pin == null || !pin.equals(confirmPin)) {
                throw new BankException("Transaction PIN and confirm PIN do not match.");
            }
            // The service does all the validation and saves the customer
            authService.registerCustomer(
                    request.getParameter("fullName"),
                    request.getParameter("email"),
                    request.getParameter("mobile"),
                    request.getParameter("password"),
                    request.getParameter("confirmPassword"),
                    pin,
                    request.getParameter("address"),
                    request.getParameter("dateOfBirth"));

            setSuccess(request, "Registration successful! Your starter Demo Savings account & Unity Pay UPI ID are ready. Please login.");
            redirect(request, response, "/login");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            forward(request, response, "auth/register.jsp");
        }
    }
}
