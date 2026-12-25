package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.service.AdminService;
import com.bank.service.LimitService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * AdminLimitServlet.java        URL: /admin/limits
 * Package: com.bank.servlet
 * Services used: LimitService.getAllLimits(), AdminService.updateTransactionLimit()
 *
 * GET  : displays configured limits for SAVINGS and CURRENT -> views/admin/limits.jsp
 * POST : updates limits for one accountType with audit logging
 */
@WebServlet("/admin/limits")
public class AdminLimitServlet extends BaseServlet {

    private final LimitService limitService = new LimitService();
    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        try {
            request.setAttribute("limits", limitService.getAllLimits());
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/limits.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        // Strict RBAC (Practice #18): only ADMIN role may modify global bank limits
        if (admin.getRole() != null && !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only ADMIN role can modify global transaction limits.");
            return;
        }
        String accountType = getText(request, "accountType");
        String perTxn = request.getParameter("perTransactionLimit");
        String dailyWithdraw = request.getParameter("dailyWithdrawLimit");
        String dailyTransfer = request.getParameter("dailyTransferLimit");

        try {
            adminService.updateTransactionLimit(admin.getAdminId(), accountType,
                    perTxn, dailyWithdraw, dailyTransfer, request.getRemoteAddr());
            setSuccess(request, "Transaction limits updated for " + accountType + ".");
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/admin/limits");
    }
}
