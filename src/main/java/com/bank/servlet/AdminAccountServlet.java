package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.Admin;
import com.bank.service.AdminService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminAccountServlet.java        URL: /admin/accounts
 * Package: com.bank.servlet
 * Service used: AdminService (getAllAccounts, searchAccounts, blockAccount, activateAccount)
 *
 * GET  : all accounts, or /admin/accounts?keyword=... (account number or customer name)
 *        -> views/admin/accounts.jsp   (attribute: accounts)
 * POST : fields action = block | activate, accountId
 *        The action is written in the admin activity log by the service.
 *        After the POST the browser is redirected back to /admin/accounts.
 */
@WebServlet("/admin/accounts")
public class AdminAccountServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        String keyword = getText(request, "keyword");
        String statusFilter = getText(request, "status").toUpperCase();
        request.setAttribute("selectedStatus", statusFilter);
        try {
            List<Account> list = keyword.isEmpty()
                    ? adminService.getAllAccounts()
                    : adminService.searchAccounts(keyword);
            if (!statusFilter.isEmpty()) {
                List<Account> filtered = new ArrayList<Account>();
                for (int i = 0; i < list.size(); i++) {
                    if (statusFilter.equals(list.get(i).getStatus())) {
                        filtered.add(list.get(i));
                    }
                }
                list = filtered;
            }
            request.setAttribute("accounts", list);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/accounts.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        String action = getText(request, "action");
        int accountId = getIntParam(request, "accountId");
        String ip = request.getRemoteAddr();

        try {
            if ("block".equals(action)) {
                adminService.blockAccount(admin.getAdminId(), accountId, ip);
                setSuccess(request, "Account blocked.");

            } else if ("activate".equals(action)) {
                adminService.activateAccount(admin.getAdminId(), accountId, ip);
                setSuccess(request, "Account activated.");

            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/admin/accounts");
    }
}
