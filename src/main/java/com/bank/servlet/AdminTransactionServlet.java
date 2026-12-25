package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.model.Transaction;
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
 * AdminTransactionServlet.java        URL: /admin/transactions
 * Package: com.bank.servlet
 * Service used: AdminService (getAllTransactions, searchTransactions)
 *
 * GET only : the latest 200 transactions of the whole bank, or
 *            /admin/transactions?keyword=...  (reference, account number, type, description)
 *            -> views/admin/transactions.jsp   (attribute: transactions)
 */
@WebServlet("/admin/transactions")
public class AdminTransactionServlet extends BaseServlet {

    private static final int MAX_ROWS = 200;

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        String keyword = getText(request, "keyword");
        String typeFilter = getText(request, "type").toUpperCase();
        int limit = getIntParam(request, "limit");
        if (limit != 50 && limit != 100 && limit != 250) {
            limit = MAX_ROWS;
        }
        request.setAttribute("selectedType", typeFilter);
        request.setAttribute("selectedLimit", limit);

        try {
            List<Transaction> list = keyword.isEmpty()
                    ? adminService.getAllTransactions(limit)
                    : adminService.searchTransactions(keyword, limit);

            if (!typeFilter.isEmpty()) {
                List<Transaction> filtered = new ArrayList<Transaction>();
                for (int i = 0; i < list.size(); i++) {
                    if (typeFilter.equals(list.get(i).getTransactionType())) {
                        filtered.add(list.get(i));
                    }
                }
                list = filtered;
            }
            request.setAttribute("transactions", list);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/transactions.jsp");
    }
}
