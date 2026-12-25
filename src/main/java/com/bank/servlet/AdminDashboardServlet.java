package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.service.DashboardService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * AdminDashboardServlet.java        URL: /admin/dashboard
 * Package: com.bank.servlet
 * Service used: DashboardService.getAdminDashboardData()
 *
 * GET : request attribute "dash" (a Map) -> views/admin/dashboard.jsp
 *   Cards : ${dash.totalCustomers} ${dash.totalAccounts} ${dash.activeAccounts}
 *           ${dash.blockedAccounts} ${dash.totalTransactions} ${dash.totalDeposits}
 *           ${dash.totalWithdrawals} ${dash.totalTransfers} ${dash.totalLoans}
 *           ${dash.pendingLoans} ${dash.pendingAccountRequests} ${dash.pendingClosureRequests}
 *   Charts (Maps, label -> number, for Chart.js): ${dash.accountsByStatus}
 *           ${dash.accountsByType} ${dash.loansByStatus} ${dash.transactionsLast7Days}
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        try {
            Map<String, Object> dash = dashboardService.getAdminDashboardData();
            request.setAttribute("dash", dash);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/dashboard.jsp");
    }
}
