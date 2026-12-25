package com.bank.servlet;

import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.TransactionService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * DepositServlet.java        URL: /deposit
 * Package: com.bank.servlet
 * Service used: TransactionService.deposit()
 *
 * GET  : shows the form           -> views/customer/deposit.jsp
 *        attributes: accounts (ACTIVE accounts only), formToken
 * POST : fields: accountId, amount, formToken, csrfToken
 *        success -> redirect to /deposit with a message (the redirect stops a page refresh
 *                   from depositing again)
 *        error   -> deposit.jsp again with ${errorMessage}
 */
@WebServlet("/deposit")
public class DepositServlet extends BaseServlet {

    private final TransactionService transactionService = new TransactionService();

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
            Transaction txn = transactionService.deposit(user.getUserId(),
                    getIntParam(request, "accountId"), request.getParameter("amount"));

            setSuccess(request, "Deposit successful. Reference: " + txn.getReferenceNumber()
                    + ". New balance: Rs. " + txn.getBalanceAfter());
            redirect(request, response, "/deposit");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showForm(request, response, user);
        }
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        loadActiveAccounts(request, user.getUserId());
        createFormToken(request);
        forward(request, response, "customer/deposit.jsp");
    }
}
