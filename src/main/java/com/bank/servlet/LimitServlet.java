package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.TransactionLimit;
import com.bank.model.User;
import com.bank.service.LimitService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LimitServlet.java        URL: /limits
 * Package: com.bank.servlet
 * Service used: LimitService (getAllLimits, getRemainingWithdrawLimit, getRemainingTransferLimit)
 *
 * GET only : shows the transaction limits and how much is still left TODAY
 *            -> views/customer/limits.jsp
 *            attributes: limits (SAVINGS and CURRENT rows), accounts (ACTIVE),
 *                        remainingWithdraw and remainingTransfer
 *                        (Maps: accountId -> amount left today)
 *            In the JSP:  ${remainingWithdraw[acc.accountId]}
 */
@WebServlet("/limits")
public class LimitServlet extends BaseServlet {

    private final LimitService limitService = new LimitService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        loadActiveAccounts(request, user.getUserId());
        try {
            List<TransactionLimit> limits = limitService.getAllLimits();
            request.setAttribute("limits", limits);

            Map<String, TransactionLimit> limitsMap = new HashMap<String, TransactionLimit>();
            for (int i = 0; i < limits.size(); i++) {
                limitsMap.put(limits.get(i).getAccountType(), limits.get(i));
            }
            request.setAttribute("limitsMap", limitsMap);

            Map<Integer, BigDecimal> remainingWithdraw = new HashMap<Integer, BigDecimal>();
            Map<Integer, BigDecimal> remainingTransfer = new HashMap<Integer, BigDecimal>();

            @SuppressWarnings("unchecked")
            List<Account> accounts = (List<Account>) request.getAttribute("accounts");
            if (accounts != null) {
                for (int i = 0; i < accounts.size(); i++) {
                    Account account = accounts.get(i);
                    remainingWithdraw.put(account.getAccountId(),
                            limitService.getRemainingWithdrawLimit(account));
                    remainingTransfer.put(account.getAccountId(),
                            limitService.getRemainingTransferLimit(account));
                }
            }
            request.setAttribute("remainingWithdraw", remainingWithdraw);
            request.setAttribute("remainingTransfer", remainingTransfer);

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/limits.jsp");
    }
}
