package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.LoanDAO;
import com.bank.model.Account;
import com.bank.model.Loan;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.ValidationUtil;
import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/**
 * LoanService.java
 * Package: com.bank.service
 * Uses DAOs: LoanDAO, AccountDAO
 *
 * Customer side of loans: apply, view status, interest rate and EMI.
 * Admin approval / rejection is in AdminService.
 * NOTE: approving a loan only changes its status. The loan amount is NOT
 * credited to the account automatically (limitation of this project).
 */
public class LoanService {

    private static final BigDecimal MIN_LOAN_AMOUNT = new BigDecimal("10000.00");
    private static final BigDecimal MAX_LOAN_AMOUNT = new BigDecimal("5000000.00");
    private static final int MIN_TENURE_MONTHS = 6;
    private static final int MAX_TENURE_MONTHS = 240;
    private static final int MAX_PENDING_LOANS = 2;

    private LoanDAO loanDAO = new LoanDAO();
    private AccountDAO accountDAO = new AccountDAO();

    // Interest rate (% per year) decided by the loan type
    public BigDecimal getInterestRate(String loanType) throws BankException {
        if (Constants.LOAN_PERSONAL.equals(loanType)) {
            return Constants.LOAN_RATE_PERSONAL;
        }
        if (Constants.LOAN_HOME.equals(loanType)) {
            return Constants.LOAN_RATE_HOME;
        }
        if (Constants.LOAN_EDUCATION.equals(loanType)) {
            return Constants.LOAN_RATE_EDUCATION;
        }
        if (Constants.LOAN_VEHICLE.equals(loanType)) {
            return Constants.LOAN_RATE_VEHICLE;
        }
        throw new BankException("Select a valid loan type.");
    }

    // Returns the saved loan application (status PENDING)
    public Loan applyForLoan(int userId, int accountId, String loanType, String amountText,
                             String tenureText, String purpose) throws BankException {
        loanType = ValidationUtil.clean(loanType).toUpperCase();
        purpose = ValidationUtil.clean(purpose);

        BigDecimal interestRate = getInterestRate(loanType);   // also validates the type

        BigDecimal amount = ValidationUtil.parseAmount(amountText);
        if (amount == null) {
            throw new BankException("Enter a valid loan amount.");
        }
        if (amount.compareTo(MIN_LOAN_AMOUNT) < 0 || amount.compareTo(MAX_LOAN_AMOUNT) > 0) {
            throw new BankException("Loan amount must be between " + MIN_LOAN_AMOUNT
                    + " and " + MAX_LOAN_AMOUNT + ".");
        }

        int tenure;
        try {
            tenure = Integer.parseInt(ValidationUtil.clean(tenureText));
        } catch (NumberFormatException e) {
            throw new BankException("Enter the loan tenure in months.");
        }
        if (tenure < MIN_TENURE_MONTHS || tenure > MAX_TENURE_MONTHS) {
            throw new BankException("Tenure must be between " + MIN_TENURE_MONTHS + " and "
                    + MAX_TENURE_MONTHS + " months.");
        }
        if (purpose.length() < 5 || purpose.length() > 255) {
            throw new BankException("Purpose must be between 5 and 255 characters.");
        }

        try {
            Account account = accountDAO.getAccountByIdAndUser(accountId, userId);
            if (account == null) {
                throw new BankException("Account not found.");
            }
            ServiceHelper.checkAccountIsActive(account);

            // do not allow too many pending applications
            List<Loan> myLoans = loanDAO.getLoansByUser(userId);
            int pendingCount = 0;
            for (int i = 0; i < myLoans.size(); i++) {
                if (Constants.STATUS_PENDING.equals(myLoans.get(i).getStatus())) {
                    pendingCount++;
                }
            }
            if (pendingCount >= MAX_PENDING_LOANS) {
                throw new BankException("You already have " + MAX_PENDING_LOANS
                        + " pending loan applications.");
            }

            Loan loan = new Loan();
            loan.setUserId(userId);
            loan.setAccountId(accountId);
            loan.setLoanType(loanType);
            loan.setLoanAmount(amount);
            loan.setTenureMonths(tenure);
            loan.setInterestRate(interestRate);
            loan.setPurpose(purpose);

            int newId = loanDAO.insertLoan(loan);
            if (newId == 0) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            loan.setLoanId(newId);
            loan.setStatus(Constants.STATUS_PENDING);
            loan.setAccountNumber(account.getAccountNumber());
            return loan;

        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // All loans of the customer with their status
    public List<Loan> getMyLoans(int userId) throws BankException {
        try {
            return loanDAO.getLoansByUser(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // EMI = P x r x (1+r)^n / ((1+r)^n - 1)
    //   P = loan amount, r = monthly rate (yearly rate / 12 / 100), n = months
    public BigDecimal calculateEmi(BigDecimal principal, BigDecimal yearlyRate, int months) {
        if (months <= 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        BigDecimal monthlyRate = yearlyRate.divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
        }
        BigDecimal factor = BigDecimal.ONE.add(monthlyRate).pow(months, MathContext.DECIMAL64);
        BigDecimal top = principal.multiply(monthlyRate).multiply(factor);
        BigDecimal bottom = factor.subtract(BigDecimal.ONE);
        return top.divide(bottom, 2, RoundingMode.HALF_UP);
    }

    // EMI of a saved loan (for the "My Loans" table)
    public BigDecimal calculateEmi(Loan loan) {
        return calculateEmi(loan.getLoanAmount(), loan.getInterestRate(), loan.getTenureMonths());
    }
}
