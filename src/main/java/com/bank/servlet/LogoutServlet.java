package com.bank.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * LogoutServlet.java        URLs: /logout (customer) and /admin/logout (admin)
 * Package: com.bank.servlet
 * No service needed.
 *
 * Destroys the whole session (invalidate), so the customer/admin and the CSRF
 * token are removed. Then the browser goes to the matching login page.
 * Works with a link (GET) and with a form button (POST).
 */
@WebServlet(urlPatterns = {"/logout", "/admin/logout"})
public class LogoutServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logout(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        logout(request, response);
    }

    private void logout(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        boolean wasAdmin = getLoggedInAdmin(request) != null;

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();                        // SESSION DESTROYED
        }

        // a new empty session only to carry the "logged out" message to the login page
        setSuccess(request, "You have been logged out successfully.");
        if (wasAdmin) {
            redirect(request, response, "/admin/login");
        } else {
            redirect(request, response, "/login");
        }
    }
}
