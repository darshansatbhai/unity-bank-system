package com.bank.servlet;

import com.bank.model.Loan;
import com.bank.model.User;
import com.bank.service.LoanService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * LoanServlet.java        URL: /loans
 * Package: com.bank.servlet
 * Service used: LoanService (applyForLoan, getMyLoans, getInterestRate, calculateEmi)
 *
 * GET  : loan page         -> views/customer/loans.jsp
 *        attributes: accounts (ACTIVE), loans, emiMap (loanId -> monthly EMI),
 *                    loanRates (loan type -> yearly interest rate)
 * POST action=apply : fields accountId, loanType, amount, tenure (months), purpose
 *        success -> redirect to /loans with a message
 *        error   -> loans.jsp again with ${errorMessage}
 * POST action=emi   : fields loanType, amount, tenure. Shows loans.jsp again with
 *        attributes emiPreview (monthly EMI) and emiRate. Nothing is saved.
 */
@WebServlet("/loans")
public class LoanServlet extends BaseServlet {

    private final LoanService loanService = new LoanService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        showPage(request, response, user);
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
            if ("apply".equals(action)) {
                Loan loan = loanService.applyForLoan(user.getUserId(),
                        getIntParam(request, "accountId"),
                        request.getParameter("loanType"),
                        request.getParameter("amount"),
                        request.getParameter("tenure"),
                        request.getParameter("purpose"));
                setSuccess(request, "Loan application submitted. Application number: "
                        + loan.getLoanId() + ". Monthly EMI will be about Rs. "
                        + loanService.calculateEmi(loan));
                redirect(request, response, "/loans");
                return;
            }

            if ("emi".equals(action)) {
                BigDecimal principal = ValidationUtil.parseAmount(request.getParameter("amount"));
                int months = getIntParam(request, "tenure");
                if (principal == null || months < 1) {
                    throw new BankException("Enter a valid loan amount and tenure to calculate EMI.");
                }
                BigDecimal rate = loanService.getInterestRate(getText(request, "loanType"));
                request.setAttribute("emiPreview", loanService.calculateEmi(principal, rate, months));
                request.setAttribute("emiRate", rate);
                showPage(request, response, user);
                return;
            }

            throw new BankException("Invalid action.");

        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
            showPage(request, response, user);
        }
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        loadActiveAccounts(request, user.getUserId());
        try {
            List<Loan> loans = loanService.getMyLoans(user.getUserId());
            Map<Integer, BigDecimal> emiMap = new HashMap<Integer, BigDecimal>();
            for (int i = 0; i < loans.size(); i++) {
                emiMap.put(loans.get(i).getLoanId(), loanService.calculateEmi(loans.get(i)));
            }
            request.setAttribute("loans", loans);
            request.setAttribute("emiMap", emiMap);

            Map<String, BigDecimal> rates = new LinkedHashMap<String, BigDecimal>();
            rates.put(Constants.LOAN_PERSONAL, loanService.getInterestRate(Constants.LOAN_PERSONAL));
            rates.put(Constants.LOAN_HOME, loanService.getInterestRate(Constants.LOAN_HOME));
            rates.put(Constants.LOAN_EDUCATION, loanService.getInterestRate(Constants.LOAN_EDUCATION));
            rates.put(Constants.LOAN_VEHICLE, loanService.getInterestRate(Constants.LOAN_VEHICLE));
            request.setAttribute("loanRates", rates);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/loans.jsp");
    }
}
