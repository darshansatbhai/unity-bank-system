package com.bank.servlet;

import com.bank.dao.UnityDAO;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/deposits")
public class CustomerDepositsServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        loadActiveAccounts(request, user.getUserId());
        try {
            request.setAttribute("deposits", unityDAO.getDepositsByUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Could not load deposits.");
        }
        forward(request, response, "customer/deposits.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        int accountId = getIntParam(request, "accountId");
        String depositType = getText(request, "depositType").toUpperCase();
        BigDecimal amount = ValidationUtil.parseAmount(request.getParameter("amount"));
        int tenure = getIntParam(request, "tenure");

        try {
            if (!"FD".equals(depositType) && !"RD".equals(depositType)) {
                throw new BankException("Select FD or RD.");
            }
            if (amount == null || amount.compareTo(new BigDecimal("1000.00")) < 0) {
                throw new BankException("Minimum demo deposit amount is Rs. 1,000.00.");
            }
            if (tenure < 6 || tenure > 120) {
                throw new BankException("Tenure must be between 6 and 120 months.");
            }
            String depNum = unityDAO.openDepositAtomic(user.getUserId(), accountId, depositType, amount, tenure);
            setSuccess(request, "DEMO " + depositType + " created (" + depNum + "). Certificate added to Documents.");
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Could not create deposit right now.");
        }
        redirect(request, response, "/deposits");
    }
}
