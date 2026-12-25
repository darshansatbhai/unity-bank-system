package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.RequestDAO;
import com.bank.dao.UpiDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.AccountRequest;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.NumberGenerator;
import com.bank.util.ValidationUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

/**
 * AccountService.java
 * Package: com.bank.service
 * Uses DAOs: AccountDAO, RequestDAO, UserDAO
 *
 * Customer side of accounts: open a new account, list accounts, view one
 * account (with ownership check) and calculate savings interest.
 * A new account is created with status PENDING and a request of type OPEN is
 * created for the admin. The admin approves it in AdminService.
 */
public class AccountService {

    // A customer can have at most 5 accounts that are not closed
    private static final int MAX_ACCOUNTS_PER_USER = 5;

    private AccountDAO accountDAO = new AccountDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private UserDAO userDAO = new UserDAO();

    // ================= OPEN ACCOUNT =================

    // accountType = "SAVINGS" or "CURRENT". Returns the new (PENDING) account.
    public Account openAccount(int userId, String accountType) throws BankException {
        accountType = ValidationUtil.clean(accountType).toUpperCase();
        if (!Constants.ACCOUNT_SAVINGS.equals(accountType)
                && !Constants.ACCOUNT_CURRENT.equals(accountType)
                && !Constants.ACCOUNT_SALARY.equals(accountType)
                && !Constants.ACCOUNT_SENIOR_SAVINGS.equals(accountType)) {
            throw new BankException("Select a valid account type (Savings, Current, Salary, or Senior Citizen Savings).");
        }

        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            if (Constants.USER_BLOCKED.equals(user.getStatus())) {
                throw new BankException("Your profile is blocked. Please contact the bank.");
            }

            // count the accounts that are not closed
            List<Account> myAccounts = accountDAO.getAccountsByUserId(userId);
            int openCount = 0;
            for (int i = 0; i < myAccounts.size(); i++) {
                if (!Constants.ACCOUNT_CLOSED.equals(myAccounts.get(i).getStatus())) {
                    openCount++;
                }
            }
            if (openCount >= MAX_ACCOUNTS_PER_USER) {
                throw new BankException("You can have a maximum of " + MAX_ACCOUNTS_PER_USER
                        + " accounts.");
            }

            // First-ever account for a customer activates immediately (with UPI handle) so demo banking works right away.
            // Additional accounts (2..5) still go through Admin review as PENDING.
            boolean firstAccount = myAccounts.isEmpty();

            // prepare the account object
            Account account = new Account();
            account.setUserId(userId);
            account.setAccountType(accountType);
            account.setStatus(firstAccount ? Constants.ACCOUNT_ACTIVE : Constants.ACCOUNT_PENDING);
            if (Constants.ACCOUNT_SAVINGS.equals(accountType)) {
                account.setInterestRate(Constants.SAVINGS_INTEREST_RATE);
            } else if (Constants.ACCOUNT_SALARY.equals(accountType)) {
                account.setInterestRate(Constants.SALARY_INTEREST_RATE);
            } else if (Constants.ACCOUNT_SENIOR_SAVINGS.equals(accountType)) {
                account.setInterestRate(Constants.SENIOR_SAVINGS_INTEREST_RATE);
            } else {
                account.setInterestRate(new BigDecimal("0.00"));
            }

            // try up to 10 times to get a unique account number
            int accountId = 0;
            for (int attempt = 0; attempt < 10 && accountId == 0; attempt++) {
                String number = NumberGenerator.generateAccountNumber();
                if (accountDAO.accountNumberExists(number)) {
                    continue;
                }
                account.setAccountNumber(number);
                try {
                    accountId = accountDAO.insertAccount(account);
                } catch (SQLException e) {
                    if (!ServiceHelper.isDuplicateError(e)) {
                        throw e;   // a real error
                    }
                    // duplicate number: loop again with a new number
                }
            }
            if (accountId == 0) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            account.setAccountId(accountId);

            if (firstAccount) {
                try {
                    new UpiDAO().ensureHandleForUser(userId, accountId, user.getFullName());
                } catch (SQLException upiErr) {
                    System.out.println("UPI auto-provision skipped for user " + userId + ": " + upiErr.getMessage());
                }
                return account;
            }

            // create the OPEN request that the admin will see
            AccountRequest request = new AccountRequest();
            request.setUserId(userId);
            request.setAccountId(accountId);
            request.setRequestType(Constants.REQUEST_OPEN);
            request.setReason("New " + accountType.toLowerCase() + " account");

            int requestId = 0;
            try {
                requestId = requestDAO.insertAccountRequest(request);
            } catch (SQLException e) {
                cancelAccountQuietly(accountId);
                throw e;
            }
            if (requestId == 0) {
                cancelAccountQuietly(accountId);
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            return account;

        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // If the request could not be saved, the account would be useless, so close it
    private void cancelAccountQuietly(int accountId) {
        try {
            accountDAO.updateAccountStatus(accountId, Constants.ACCOUNT_CLOSED);
        } catch (SQLException e) {
            System.out.println("Could not cancel account " + accountId + ": " + e.getMessage());
        }
    }

    // ================= VIEW ACCOUNTS =================

    public List<Account> getMyAccounts(int userId) throws BankException {
        try {
            return accountDAO.getAccountsByUserId(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Ownership check: only the owner can see the account
    public Account getMyAccount(int accountId, int userId) throws BankException {
        try {
            Account account = accountDAO.getAccountByIdAndUser(accountId, userId);
            if (account == null) {
                throw new BankException("Account not found.");
            }
            return account;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= SAVINGS INTEREST =================

    // Interest on the CURRENT balance of a savings account for the given months.
    // Simple interest formula:  balance x rate x months / (12 x 100)
    public BigDecimal calculateSavingsInterest(int userId, int accountId, int months)
            throws BankException {
        Account account = getMyAccount(accountId, userId);
        if (!Constants.ACCOUNT_SAVINGS.equals(account.getAccountType())) {
            throw new BankException("Interest is paid only on savings accounts.");
        }
        return calculateInterest(account.getBalance(), account.getInterestRate(), months);
    }

    // Calculator for any amount (uses the standard savings rate)
    public BigDecimal calculateInterest(BigDecimal principal, int months) throws BankException {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) < 0) {
            throw new BankException("Enter a valid amount.");
        }
        return calculateInterest(principal, Constants.SAVINGS_INTEREST_RATE, months);
    }

    private BigDecimal calculateInterest(BigDecimal principal, BigDecimal ratePercent, int months)
            throws BankException {
        if (months < 1 || months > 120) {
            throw new BankException("Months must be between 1 and 120.");
        }
        BigDecimal top = principal.multiply(ratePercent).multiply(new BigDecimal(months));
        return top.divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP);
    }
}
