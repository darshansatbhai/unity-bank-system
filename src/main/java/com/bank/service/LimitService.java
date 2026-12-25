package com.bank.service;

import com.bank.dao.LimitDAO;
import com.bank.dao.TransactionDAO;
import com.bank.model.Account;
import com.bank.model.TransactionLimit;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * LimitService.java
 * Package: com.bank.service
 * Uses DAOs: LimitDAO, TransactionDAO
 *
 * Transaction limits (one row per account type in table transaction_limits):
 *  - per transaction limit : maximum for ONE withdrawal / transfer
 *  - daily withdraw limit  : maximum total withdrawals in one day
 *  - daily transfer limit  : maximum total transfers in one day
 *
 * checkWithdrawLimit() and checkTransferLimit() are called by TransactionService
 * with the SAME Connection as the transaction, after the account row is locked.
 */
public class LimitService {

    private LimitDAO limitDAO = new LimitDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();

    // Limit of one account type (SAVINGS or CURRENT)
    public TransactionLimit getLimit(String accountType) throws BankException {
        try {
            TransactionLimit limit = limitDAO.getLimitByAccountType(accountType);
            if (limit == null) {
                throw new BankException("Transaction limits are not set for this account type.");
            }
            return limit;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Both limits, to show on a page
    public List<TransactionLimit> getAllLimits() throws BankException {
        try {
            return limitDAO.getAllLimits();
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Updates limits for SAVINGS or CURRENT (admin action)
    public void updateLimit(String accountType, BigDecimal perTransaction,
                            BigDecimal dailyWithdraw, BigDecimal dailyTransfer)
            throws BankException {
        if (!Constants.ACCOUNT_SAVINGS.equals(accountType)
                && !Constants.ACCOUNT_CURRENT.equals(accountType)
                && !Constants.ACCOUNT_SALARY.equals(accountType)
                && !Constants.ACCOUNT_SENIOR_SAVINGS.equals(accountType)) {
            throw new BankException("Invalid account type.");
        }
        if (perTransaction == null || dailyWithdraw == null || dailyTransfer == null) {
            throw new BankException("Enter valid positive amounts for all limit fields.");
        }
        if (perTransaction.compareTo(dailyWithdraw) > 0 && perTransaction.compareTo(dailyTransfer) > 0) {
            throw new BankException("Per-transaction limit cannot exceed both daily limits.");
        }
        try {
            boolean updated = limitDAO.updateLimit(accountType, perTransaction, dailyWithdraw, dailyTransfer);
            if (!updated) {
                throw new BankException("Limit configuration not found for " + accountType + ".");
            }
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= CHECKS USED INSIDE A TRANSACTION =================

    // Throws BankException if this withdrawal crosses a limit
    public void checkWithdrawLimit(Connection con, Account account, BigDecimal amount)
            throws BankException, SQLException {
        TransactionLimit limit = limitDAO.getLimitByAccountType(account.getAccountType());
        if (limit == null) {
            throw new BankException("Transaction limits are not set for this account type.");
        }
        if (amount.compareTo(limit.getPerTransactionLimit()) > 0) {
            throw new BankException("Amount is above the per-transaction limit of "
                    + limit.getPerTransactionLimit() + ".");
        }
        BigDecimal doneToday = transactionDAO.getTodayTotal(con, account.getAccountId(),
                Constants.TXN_WITHDRAWAL);
        BigDecimal remaining = limit.getDailyWithdrawLimit().subtract(doneToday);
        if (amount.compareTo(remaining) > 0) {
            throw new BankException("Daily withdrawal limit exceeded. You can still withdraw "
                    + positive(remaining) + " today.");
        }
    }

    // Throws BankException if this transfer crosses a limit
    public void checkTransferLimit(Connection con, Account account, BigDecimal amount)
            throws BankException, SQLException {
        TransactionLimit limit = limitDAO.getLimitByAccountType(account.getAccountType());
        if (limit == null) {
            throw new BankException("Transaction limits are not set for this account type.");
        }
        if (amount.compareTo(limit.getPerTransactionLimit()) > 0) {
            throw new BankException("Amount is above the per-transaction limit of "
                    + limit.getPerTransactionLimit() + ".");
        }
        BigDecimal doneToday = transactionDAO.getTodayTotal(con, account.getAccountId(),
                Constants.TXN_TRANSFER_DEBIT);
        BigDecimal remaining = limit.getDailyTransferLimit().subtract(doneToday);
        if (amount.compareTo(remaining) > 0) {
            throw new BankException("Daily transfer limit exceeded. You can still transfer "
                    + positive(remaining) + " today.");
        }
    }

    // ================= REMAINING LIMIT (to show on the Withdraw / Transfer page) =================

    public BigDecimal getRemainingWithdrawLimit(Account account) throws BankException {
        TransactionLimit limit = getLimit(account.getAccountType());
        try (Connection con = DBConnection.getConnection()) {
            BigDecimal doneToday = transactionDAO.getTodayTotal(con, account.getAccountId(),
                    Constants.TXN_WITHDRAWAL);
            return positive(limit.getDailyWithdrawLimit().subtract(doneToday));
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public BigDecimal getRemainingTransferLimit(Account account) throws BankException {
        TransactionLimit limit = getLimit(account.getAccountType());
        try (Connection con = DBConnection.getConnection()) {
            BigDecimal doneToday = transactionDAO.getTodayTotal(con, account.getAccountId(),
                    Constants.TXN_TRANSFER_DEBIT);
            return positive(limit.getDailyTransferLimit().subtract(doneToday));
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // A negative remaining limit is shown as 0
    private BigDecimal positive(BigDecimal value) {
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return value;
    }
}
