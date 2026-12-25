package com.bank.servlet;

import com.bank.model.User;
import com.bank.service.DashboardService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

/**
 * DashboardServlet.java        URL: /dashboard
 * Package: com.bank.servlet
 * Service used: DashboardService.getCustomerDashboardData()
 *
 * GET : request attribute "dash" (a Map) -> views/customer/dashboard.jsp
 *       JSP keys: ${dash.user} ${dash.accounts} ${dash.totalBalance}
 *       ${dash.activeAccountCount} ${dash.recentTransactions}
 *       ${dash.pendingLoanCount} ${dash.pendingRequestCount}
 */
@WebServlet("/dashboard")
public class DashboardServlet extends BaseServlet {

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            Map<String, Object> dash = dashboardService.getCustomerDashboardData(user.getUserId());
            request.setAttribute("dash", dash);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/dashboard.jsp");
    }
}
