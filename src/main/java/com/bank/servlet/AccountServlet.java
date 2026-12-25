package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.service.LimitService;
import com.bank.service.TransactionService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * AccountServlet.java        URL: /accounts
 * Package: com.bank.servlet
 * Services used: AccountService (openAccount, getMyAccounts, getMyAccount,
 *                calculateSavingsInterest), TransactionService.getMiniStatement
 *
 * GET /accounts            : list of my accounts      -> views/customer/accounts.jsp
 *                            attribute: accounts
 * GET /accounts?id=5       : details of one account   -> views/customer/account-details.jsp
 *                            attributes: account, miniStatement (last 5 transactions)
 * POST action=open         : fields accountType (SAVINGS / CURRENT). Creates a PENDING account
 *                            and an OPEN request for the admin.
 * POST action=interest     : fields accountId, months. Shows accounts.jsp again with
 *                            attributes interestAmount, interestAccountId, interestMonths
 */
@WebServlet("/accounts")
public class AccountServlet extends BaseServlet {

    private final AccountService accountService = new AccountService();
    private final TransactionService transactionService = new TransactionService();
    private final LimitService limitService = new LimitService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        int accountId = getIntParam(request, "id");
        if (accountId > 0) {
            showDetails(request, response, user, accountId);
        } else {
            showList(request, response, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String action = getText(request, "action");

        try {
            if ("open".equals(action)) {
                Account account = accountService.openAccount(user.getUserId(),
                        request.getParameter("accountType"));
                if (Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                    setSuccess(request, "Your starter account " + account.getAccountNumber()
                            + " & Unity Pay UPI ID are ACTIVE and ready to deposit or pay!");
                } else {
                    setSuccess(request, "Account request submitted. Your new account number is "
                            + account.getAccountNumber() + ". It will work after admin approval.");
                }
                redirect(request, response, "/accounts");
                return;
            }

            if ("interest".equals(action)) {
                int accountId = getIntParam(request, "accountId");
                int months = getIntParam(request, "months");
                BigDecimal interest = accountService.calculateSavingsInterest(
                        user.getUserId(), accountId, months);
                request.setAttribute("interestAmount", interest);
                request.setAttribute("interestAccountId", accountId);
                request.setAttribute("interestMonths", months);
                showList(request, response, user);
                return;
            }

            throw new BankException("Invalid action.");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showList(request, response, user);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        try {
            request.setAttribute("accounts", accountService.getMyAccounts(user.getUserId()));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/accounts.jsp");
    }

    private void showDetails(HttpServletRequest request, HttpServletResponse response,
                             User user, int accountId) throws ServletException, IOException {
        try {
            // both methods check that the account belongs to this customer
            Account account = accountService.getMyAccount(accountId, user.getUserId());
            request.setAttribute("account", account);
            request.setAttribute("miniStatement",
                    transactionService.getMiniStatement(user.getUserId(), accountId));
            request.setAttribute("accountLimit", limitService.getLimit(account.getAccountType()));
            if (Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                request.setAttribute("remainingWithdraw", limitService.getRemainingWithdrawLimit(account));
                request.setAttribute("remainingTransfer", limitService.getRemainingTransferLimit(account));
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
            redirect(request, response, "/accounts");
            return;
        }
        forward(request, response, "customer/account-details.jsp");
    }
}
