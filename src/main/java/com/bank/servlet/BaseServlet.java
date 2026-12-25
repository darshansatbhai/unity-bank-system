package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.Admin;
import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * BaseServlet.java
 * Package: com.bank.servlet
 * Place at: src/main/java/com/bank/servlet/BaseServlet.java
 *
 * Parent class of ALL our servlets. It has no URL of its own (no @WebServlet).
 * It keeps the code that every servlet needs in ONE place, so it is not repeated:
 *   1. service()            : UTF-8 encoding + "do not cache" headers for every request
 *   2. Login checks         : requireCustomer / requireAdmin  (GET pages)
 *                             requireCustomerPost / requireAdminPost (POST = login + CSRF token)
 *   3. Session handling     : startNewSession() on login
 *   4. Messages             : setSuccess / setError (shown once after a redirect)
 *   5. Small helpers        : forward, redirect, getText, getIntParam
 *   6. One-time form token  : stops a money form from being submitted twice
 *
 * HOW A PAGE IS SHOWN:  Servlet -> forward() -> JSP inside /WEB-INF/views/
 * (JSP files inside WEB-INF can NOT be opened directly from the browser,
 *  so every page must go through a servlet, and the servlet checks the login.)
 */
public abstract class BaseServlet extends HttpServlet {

    // All JSP pages are kept here (not reachable directly from the browser)
    protected static final String VIEW_FOLDER = "/WEB-INF/views/";

    // Session ends after 15 minutes without any request
    private static final int SESSION_TIMEOUT_SECONDS = 15 * 60;

    private static final String CSRF_ATTRIBUTE = "csrfToken";
    private static final String FORM_TOKEN_ATTRIBUTE = "formToken";
    private static final String FLASH_SUCCESS = "flashSuccess";
    private static final String FLASH_ERROR = "flashError";

    private final AccountService accountService = new AccountService();

    // Runs before doGet() / doPost() of every servlet
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");   // must be done before reading any parameter
        // Banking pages must not be cached, otherwise the Back button can show
        // old private pages even after logout
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        super.service(request, response);
    }

    // ================= WHO IS LOGGED IN? =================

    protected User getLoggedInUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);   // false = do not create a session
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(Constants.SESSION_USER);
    }

    protected Admin getLoggedInAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (Admin) session.getAttribute(Constants.SESSION_ADMIN);
    }

    // Use at the start of doGet() of customer pages.
    // Returns the customer, or null (after redirecting to the login page).
    protected User requireCustomer(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = getLoggedInUser(request);
        if (user == null) {
            redirect(request, response, "/login");
            return null;
        }
        return user;
    }

    // Use at the start of doGet() of admin pages
    protected Admin requireAdmin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Admin admin = getLoggedInAdmin(request);
        if (admin == null) {
            redirect(request, response, "/admin/login");
            return null;
        }
        return admin;
    }

    // Use at the start of doPost() of customer pages: login check + CSRF token check
    protected User requireCustomerPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return null;
        }
        if (!isValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
            return null;
        }
        return user;
    }

    // Use at the start of doPost() of admin pages: login check + CSRF token check
    protected Admin requireAdminPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return null;
        }
        if (!isValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing security token.");
            return null;
        }
        return admin;
    }

    // CSRF protection: every POST form of a logged-in user must send the secret
    // token of the session in a hidden field named csrfToken.
    // A fake form on another website does not know this token.
    private boolean isValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String saved = (String) session.getAttribute(CSRF_ATTRIBUTE);
        String sent = request.getParameter(CSRF_ATTRIBUTE);
        return saved != null && saved.equals(sent);
    }

    // Called after a successful login. The old session is destroyed and a NEW one is
    // created (new session id), so an attacker cannot reuse an old session id.
    protected HttpSession startNewSession(HttpServletRequest request) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        session.setAttribute(CSRF_ATTRIBUTE, PasswordUtil.generateResetToken());
        return session;
    }

    // ================= ONE-TIME FORM TOKEN (deposit / withdraw / transfer) =================

    // Call when the form page is shown. The JSP puts ${formToken} in a hidden field.
    protected void createFormToken(HttpServletRequest request) {
        String token = PasswordUtil.generateResetToken();
        request.getSession(true).setAttribute(FORM_TOKEN_ATTRIBUTE, token);
        request.setAttribute(FORM_TOKEN_ATTRIBUTE, token);
    }

    // Call when the form is submitted. Works only ONCE per token, so a double click
    // or a page refresh can not repeat the same money transaction.
    protected boolean useFormToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        String saved = (String) session.getAttribute(FORM_TOKEN_ATTRIBUTE);
        session.removeAttribute(FORM_TOKEN_ATTRIBUTE);          // token is used up
        String sent = request.getParameter(FORM_TOKEN_ATTRIBUTE);
        return saved != null && saved.equals(sent);
    }

    // ================= MESSAGES =================

    // Message that survives ONE redirect (shown on the next page, then removed)
    protected void setSuccess(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_SUCCESS, message);
    }

    protected void setError(HttpServletRequest request, String message) {
        request.getSession(true).setAttribute(FLASH_ERROR, message);
    }

    // Moves the saved messages to request attributes: ${successMessage}, ${errorMessage}
    private void loadMessages(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return;
        }
        String success = (String) session.getAttribute(FLASH_SUCCESS);
        if (success != null) {
            request.setAttribute("successMessage", success);
            session.removeAttribute(FLASH_SUCCESS);
        }
        String error = (String) session.getAttribute(FLASH_ERROR);
        if (error != null) {
            if (request.getAttribute("errorMessage") == null) {
                request.setAttribute("errorMessage", error);
            }
            session.removeAttribute(FLASH_ERROR);
        }
    }

    // ================= SMALL HELPERS =================

    // Shows a JSP page. Example: forward(request, response, "customer/deposit.jsp")
    protected void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        loadMessages(request);
        request.getRequestDispatcher(VIEW_FOLDER + view).forward(request, response);
    }

    // Sends the browser to another URL. Example: redirect(request, response, "/dashboard")
    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    // Text parameter without spaces at the ends ("" if missing)
    protected String getText(HttpServletRequest request, String name) {
        return ValidationUtil.clean(request.getParameter(name));
    }

    // Number parameter. Returns 0 if it is missing or not a number (ids start from 1)
    protected int getIntParam(HttpServletRequest request, String name) {
        String text = request.getParameter(name);
        if (text == null) {
            return 0;
        }
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Only ACTIVE accounts can be used for deposit, withdraw, transfer and loans
    protected List<Account> filterActive(List<Account> accounts) {
        List<Account> activeList = new ArrayList<Account>();
        for (int i = 0; i < accounts.size(); i++) {
            if (Constants.ACCOUNT_ACTIVE.equals(accounts.get(i).getStatus())) {
                activeList.add(accounts.get(i));
            }
        }
        return activeList;
    }

    // Puts the customer's ACTIVE accounts in request attribute "accounts"
    protected void loadActiveAccounts(HttpServletRequest request, int userId) {
        try {
            request.setAttribute("accounts", filterActive(accountService.getMyAccounts(userId)));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
    }
}
