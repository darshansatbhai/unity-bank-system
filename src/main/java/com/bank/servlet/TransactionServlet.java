package com.bank.servlet;

import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.service.TransactionService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionServlet.java        URL: /transactions
 * Package: com.bank.servlet
 * Services used: TransactionService (getTransactionHistory, getMiniStatement, getStatement,
 *                searchMyTransactions, getRecentTransactions), AccountService.getMyAccounts
 *
 * GET only (it only READS data). One page, four views, chosen by the parameters:
 *   /transactions                                   : 20 recent transactions of all accounts
 *   /transactions?accountId=3                       : full history of account 3
 *   /transactions?accountId=3&mode=mini             : mini statement (last 5)
 *   /transactions?accountId=3&from=2026-12-01&to=2026-12-31 : date-wise statement
 *   /transactions?keyword=salary                    : search in all my transactions
 *
 * -> views/customer/transactions.jsp
 *    attributes: accounts, transactions, resultTitle, selectedAccountId
 *    (the JSP must print resultTitle with <c:out>, because it can contain the search text)
 */
@WebServlet("/transactions")
public class TransactionServlet extends BaseServlet {

    private static final int RECENT_COUNT = 20;

    private final TransactionService transactionService = new TransactionService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        int userId = user.getUserId();
        int accountId = getIntParam(request, "accountId");
        String keyword = getText(request, "keyword");
        String from = getText(request, "from");
        String to = getText(request, "to");
        String mode = getText(request, "mode");
        String typeFilter = getText(request, "type").toUpperCase();

        try {
            request.setAttribute("accounts", accountService.getMyAccounts(userId));
            request.setAttribute("selectedAccountId", accountId);
            request.setAttribute("selectedType", typeFilter);

            List<Transaction> list;
            String title;

            if (!keyword.isEmpty()) {
                list = transactionService.searchMyTransactions(userId, keyword);
                title = "Search results for: " + keyword;

            } else if (!from.isEmpty() || !to.isEmpty()) {
                if (accountId <= 0) {
                    throw new BankException("Select an account to see a date-wise statement.");
                }
                list = transactionService.getStatement(userId, accountId, from, to);
                title = "Statement from " + from + " to " + to;

            } else if (accountId > 0 && "mini".equals(mode)) {
                list = transactionService.getMiniStatement(userId, accountId);
                title = "Mini statement (last 5 transactions)";

            } else if (accountId > 0) {
                list = transactionService.getTransactionHistory(userId, accountId);
                title = "Transaction history";

            } else {
                list = transactionService.getRecentTransactions(userId, RECENT_COUNT);
                title = "Recent transactions";
            }

            if (!typeFilter.isEmpty()) {
                List<Transaction> filtered = new ArrayList<Transaction>();
                for (int i = 0; i < list.size(); i++) {
                    if (typeFilter.equals(list.get(i).getTransactionType())) {
                        filtered.add(list.get(i));
                    }
                }
                list = filtered;
            }

            BigDecimal totalCredits = BigDecimal.ZERO.setScale(2);
            BigDecimal totalDebits = BigDecimal.ZERO.setScale(2);
            for (int i = 0; i < list.size(); i++) {
                Transaction t = list.get(i);
                if (Constants.TXN_DEPOSIT.equals(t.getTransactionType())
                        || Constants.TXN_TRANSFER_CREDIT.equals(t.getTransactionType())) {
                    totalCredits = totalCredits.add(t.getAmount());
                } else {
                    totalDebits = totalDebits.add(t.getAmount());
                }
            }
            request.setAttribute("transactions", list);
            request.setAttribute("resultTitle", title);
            request.setAttribute("totalCredits", totalCredits);
            request.setAttribute("totalDebits", totalDebits);
            request.setAttribute("netFlow", totalCredits.subtract(totalDebits));

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/transactions.jsp");
    }
}
