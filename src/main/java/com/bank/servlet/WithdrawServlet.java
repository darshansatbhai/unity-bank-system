package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.LimitService;
import com.bank.service.TransactionService;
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
 * WithdrawServlet.java        URL: /withdraw
 * Package: com.bank.servlet
 * Service used: TransactionService.withdraw()
 *
 * GET  : shows the form           -> views/customer/withdraw.jsp
 *        attributes: accounts (ACTIVE accounts only), formToken
 * POST : fields: accountId, amount, pin, formToken, csrfToken
 *        The service checks the transaction PIN, balance and daily limit.
 *        success -> redirect to /withdraw with a message
 *        error   -> withdraw.jsp again with ${errorMessage}
 */
@WebServlet("/withdraw")
public class WithdrawServlet extends BaseServlet {

    private final TransactionService transactionService = new TransactionService();
    private final LimitService limitService = new LimitService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        showForm(request, response, user);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        if (!useFormToken(request)) {
            request.setAttribute("errorMessage",
                    "This form was already submitted or has expired. Please try again.");
            showForm(request, response, user);
            return;
        }
        try {
            Transaction txn = transactionService.withdraw(user.getUserId(),
                    getIntParam(request, "accountId"), request.getParameter("amount"),
                    request.getParameter("pin"));

            setSuccess(request, "Withdrawal successful. Reference: " + txn.getReferenceNumber()
                    + ". New balance: Rs. " + txn.getBalanceAfter());
            redirect(request, response, "/withdraw");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showForm(request, response, user);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        loadActiveAccounts(request, user.getUserId());
        try {
            @SuppressWarnings("unchecked")
            List<Account> accounts = (List<Account>) request.getAttribute("accounts");
            Map<Integer, BigDecimal> remainingWithdraw = new HashMap<Integer, BigDecimal>();
            if (accounts != null) {
                for (int i = 0; i < accounts.size(); i++) {
                    Account a = accounts.get(i);
                    remainingWithdraw.put(a.getAccountId(), limitService.getRemainingWithdrawLimit(a));
                }
            }
            request.setAttribute("remainingWithdraw", remainingWithdraw);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        createFormToken(request);
        forward(request, response, "customer/withdraw.jsp");
    }
}
