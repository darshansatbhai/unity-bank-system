package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.service.AdminService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * AdminLogServlet.java        URL: /admin/logs
 * Package: com.bank.servlet
 * Service used: AdminService.getActivityLogs()
 *
 * GET only : the latest 100 admin activity log entries -> views/admin/logs.jsp
 *            attribute: logs
 */
@WebServlet("/admin/logs")
public class AdminLogServlet extends BaseServlet {

    private static final int MAX_ROWS = 100;

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        try {
            request.setAttribute("logs", adminService.getActivityLogs(MAX_ROWS));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/logs.jsp");
    }
}
