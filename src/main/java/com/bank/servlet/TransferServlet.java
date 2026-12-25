package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.BeneficiaryService;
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
 * TransferServlet.java        URL: /transfer
 * Package: com.bank.servlet
 * Services used: TransactionService.transfer(), BeneficiaryService.getMyBeneficiaries()
 *
 * GET  : shows the form           -> views/customer/transfer.jsp
 *        attributes: accounts (ACTIVE accounts only), beneficiaries, formToken
 *        optional /transfer?to=123456789012 : the JSP can pre-fill the receiver with ${param.to}
 * POST : fields: fromAccountId, toAccountNumber, amount, pin, remark, formToken, csrfToken
 *        The service runs the whole transfer as ONE JDBC transaction (commit / rollback).
 *        success -> redirect to /transfer with a message
 *        error   -> transfer.jsp again with ${errorMessage}
 */
@WebServlet("/transfer")
public class TransferServlet extends BaseServlet {

    private final TransactionService transactionService = new TransactionService();
    private final BeneficiaryService beneficiaryService = new BeneficiaryService();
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
        // one-time token: a double click can not send the same transfer twice
        if (!useFormToken(request)) {
            request.setAttribute("errorMessage",
                    "This form was already submitted or has expired. Please check your "
                    + "transaction history before trying again.");
            showForm(request, response, user);
            return;
        }
        try {
            Transaction txn = transactionService.transfer(user.getUserId(),
                    getIntParam(request, "fromAccountId"),
                    request.getParameter("toAccountNumber"),
                    request.getParameter("amount"),
                    request.getParameter("pin"),
                    request.getParameter("remark"));

            setSuccess(request, "Transfer successful. Reference: " + txn.getReferenceNumber()
                    + ". Amount: Rs. " + txn.getAmount() + " sent to account "
                    + txn.getRelatedAccountNumber() + ". Balance: Rs. " + txn.getBalanceAfter());
            redirect(request, response, "/transfer");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showForm(request, response, user);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        loadActiveAccounts(request, user.getUserId());
        try {
            request.setAttribute("beneficiaries",
                    beneficiaryService.getMyBeneficiaries(user.getUserId()));
            @SuppressWarnings("unchecked")
            List<Account> accounts = (List<Account>) request.getAttribute("accounts");
            Map<Integer, BigDecimal> remainingTransfer = new HashMap<Integer, BigDecimal>();
            if (accounts != null) {
                for (int i = 0; i < accounts.size(); i++) {
                    Account a = accounts.get(i);
                    remainingTransfer.put(a.getAccountId(), limitService.getRemainingTransferLimit(a));
                }
            }
            request.setAttribute("remainingTransfer", remainingTransfer);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        createFormToken(request);
        forward(request, response, "customer/transfer.jsp");
    }
}
