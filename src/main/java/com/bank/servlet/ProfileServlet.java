package com.bank.servlet;

import com.bank.model.User;
import com.bank.service.AuthenticationService;
import com.bank.service.UserService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * ProfileServlet.java        URL: /profile
 * Package: com.bank.servlet
 * Services used: UserService (getUserById, updateProfile, changeMobile, changeAddress,
 *                changeTransactionPin), AuthenticationService.changePassword
 *
 * GET  : shows the profile        -> views/customer/profile.jsp   (attribute: profile)
 * POST : field "action" decides what is changed:
 *   updateProfile   : fullName, address
 *   changeMobile    : mobile
 *   changeAddress   : address
 *   changePin       : currentPin, newPin, confirmPin
 *   changePassword  : currentPassword, newPassword, confirmPassword
 * After every POST the browser is redirected back to /profile with a message.
 */
@WebServlet("/profile")
public class ProfileServlet extends BaseServlet {

    private final UserService userService = new UserService();
    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            request.setAttribute("profile", userService.getUserById(user.getUserId()));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        int userId = user.getUserId();
        String action = getText(request, "action");

        try {
            if ("updateProfile".equals(action)) {
                userService.updateProfile(userId, request.getParameter("fullName"),
                        request.getParameter("address"));
                setSuccess(request, "Profile updated successfully.");

            } else if ("changeMobile".equals(action)) {
                userService.changeMobile(userId, request.getParameter("mobile"));
                setSuccess(request, "Mobile number changed successfully.");

            } else if ("changeAddress".equals(action)) {
                userService.changeAddress(userId, request.getParameter("address"));
                setSuccess(request, "Address changed successfully.");

            } else if ("changePin".equals(action)) {
                userService.changeTransactionPin(userId, request.getParameter("currentPin"),
                        request.getParameter("newPin"), request.getParameter("confirmPin"));
                setSuccess(request, "Transaction PIN changed successfully.");

            } else if ("changePassword".equals(action)) {
                authService.changePassword(userId, request.getParameter("currentPassword"),
                        request.getParameter("newPassword"), request.getParameter("confirmPassword"));
                setSuccess(request, "Password changed successfully.");

            } else {
                throw new BankException("Invalid action.");
            }

            // keep the customer saved in the session up to date (name, mobile ...)
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute(Constants.SESSION_USER, userService.getUserById(userId));
            }

        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/profile");
    }
}
