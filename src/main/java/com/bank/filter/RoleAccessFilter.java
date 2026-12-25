package com.bank.filter;

import com.bank.util.Constants;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * RoleAccessFilter.java
 * Package: com.bank.filter
 * Place at: src/main/java/com/bank/filter/RoleAccessFilter.java
 *
 * PURPOSE: keeps the CUSTOMER area and the ADMIN area completely separate.
 *   - A logged-in CUSTOMER who types an /admin/... URL gets "403 Forbidden".
 *   - A logged-in ADMIN who types a customer URL (like /deposit) gets "403 Forbidden".
 *
 * WHAT THIS FILTER DOES NOT DO (because BaseServlet already does it):
 *   - It does not check "is anybody logged in?". A visitor who is not logged in is
 *     sent to the login page by requireCustomer() / requireAdmin() in BaseServlet.
 *   - It does not check the CSRF token. requireCustomerPost() / requireAdminPost()
 *     in BaseServlet do that.
 *
 * So the work is shared like this:
 *   Filter      -> "Is this the RIGHT KIND of user for this area?"  (role separation)
 *   BaseServlet -> "Is the user logged in? Is the CSRF token correct?"
 *
 * Mapped to "/*" in web.xml. It uses the same session attributes as BaseServlet:
 * Constants.SESSION_USER (customer) and Constants.SESSION_ADMIN (admin).
 */
public class RoleAccessFilter implements Filter {

    // Admin pages that must stay open for everybody (the admin has to log in first)
    private static final List<String> PUBLIC_ADMIN_URLS =
            Arrays.asList("/admin/login", "/admin/logout");

    // All customer pages that need a customer login.
    // (The public pages /login, /register, /forgot-password, /reset-password
    //  and /logout are NOT in this list.)
    private static final List<String> CUSTOMER_URLS = Arrays.asList(
            "/dashboard", "/accounts", "/deposit", "/withdraw", "/transfer",
            "/beneficiaries", "/transactions", "/receipt", "/statement-pdf", "/loans",
            "/requests", "/limits", "/profile", "/cards", "/deposits", "/kyc",
            "/documents", "/document-pdf", "/notifications", "/support",
            "/upi", "/upi-qr", "/api/upi/lookup");

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // The part of the URL after the project name, e.g. "/admin/dashboard"
        String path = request.getServletPath();

        // Who is logged in? (false = do not create a new session)
        HttpSession session = request.getSession(false);
        boolean customerLoggedIn = session != null
                && session.getAttribute(Constants.SESSION_USER) != null;
        boolean adminLoggedIn = session != null
                && session.getAttribute(Constants.SESSION_ADMIN) != null;

        // Rule 1: a customer must not enter the admin area
        if (isAdminArea(path) && customerLoggedIn && !adminLoggedIn) {
            denyAccess(request, response, "customer", path);
            return;
        }

        // Rule 2: an admin must not enter the customer area
        if (isCustomerArea(path) && adminLoggedIn && !customerLoggedIn) {
            denyAccess(request, response, "admin", path);
            return;
        }

        // Everything else is allowed to continue. The servlet (BaseServlet)
        // will do the normal login check.
        chain.doFilter(request, response);
    }

    // true for /admin/dashboard, /admin/customers ... but false for /admin/login
    private boolean isAdminArea(String path) {
        return path.startsWith("/admin/") && !PUBLIC_ADMIN_URLS.contains(path);
    }

    private boolean isCustomerArea(String path) {
        return CUSTOMER_URLS.contains(path);
    }

    // Writes a short line in the Tomcat log and shows the 403 error page
    private void denyAccess(HttpServletRequest request, HttpServletResponse response,
                            String role, String path) throws IOException {
        request.getServletContext().log("Access denied: a logged-in " + role
                + " tried to open " + path + " from IP " + request.getRemoteAddr());
        response.sendError(HttpServletResponse.SC_FORBIDDEN);
    }
}
