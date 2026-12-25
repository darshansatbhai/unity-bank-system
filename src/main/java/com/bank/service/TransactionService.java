package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import com.bank.util.NumberGenerator;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

/**
 * TransactionService.java
 * Package: com.bank.service
 * Uses DAOs: AccountDAO, TransactionDAO, UserDAO   (and LimitService)
 *
 * MOST IMPORTANT CLASS OF THE PROJECT: deposit, withdraw and transfer.
 *
 * How a JDBC transaction works here (same pattern in all three methods):
 *   1. con.setAutoCommit(false)      -> start: nothing is saved yet
 *   2. lock the account row(s)       -> SELECT ... FOR UPDATE
 *   3. check all rules               -> status, balance, limits
 *   4. update balance + insert record
 *   5. con.commit()                  -> everything is saved together
 *   If ANY problem happens, the finally block calls rollback() and nothing is saved.
 *
 * Money is always BigDecimal. Amount must be positive (ValidationUtil.parseAmount).
 */
public class TransactionService {

    private static final int MINI_STATEMENT_SIZE = 5;
    private static final int MAX_REMARK_LENGTH = 100;

    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private UserDAO userDAO = new UserDAO();
    private LimitService limitService = new LimitService();

    // ================= SMALL PRIVATE HELPERS =================

    // Text -> BigDecimal. Rejects zero, negative, more than 2 decimals, too big.
    private BigDecimal readAmount(String amountText) throws BankException {
        BigDecimal amount = ValidationUtil.parseAmount(amountText);
        if (amount == null) {
            throw new BankException("Enter a valid amount (minimum 1, maximum 1,00,00,000, "
                    + "up to 2 decimal places).");
        }
        return amount;
    }

    // Checks the 4-digit PIN of the logged-in customer
    private void checkTransactionPin(int userId, String pin) throws BankException {
        if (!ValidationUtil.isValidPin(pin)) {
            throw new BankException("Enter your 4-digit transaction PIN.");
        }
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            if (Constants.USER_BLOCKED.equals(user.getStatus())) {
                throw new BankException("Your profile is blocked. Please contact the bank.");
            }
            if (!PasswordUtil.checkPin(pin, user.getTransactionPinHash())) {
                throw new BankException("Incorrect transaction PIN.");
            }
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Makes a reference number that is not used yet (the UNIQUE key in MySQL is the final guard)
    private String generateUniqueReference() throws SQLException, BankException {
        for (int attempt = 0; attempt < 10; attempt++) {
            String reference = NumberGenerator.generateTransactionReference();
            if (!transactionDAO.referenceExists(reference)) {
                return reference;
            }
        }
        throw new BankException(ServiceHelper.GENERIC_ERROR);
    }

    // Builds a Transaction object (not saved yet)
    private Transaction buildTransaction(String reference, Account account, Integer relatedAccountId,
                                         String type, BigDecimal amount, BigDecimal balanceAfter,
                                         String description) {
        Transaction txn = new Transaction();
        txn.setReferenceNumber(reference);
        txn.setAccountId(account.getAccountId());
        txn.setAccountNumber(account.getAccountNumber());
        txn.setRelatedAccountId(relatedAccountId);
        txn.setTransactionType(type);
        txn.setAmount(amount);
        txn.setBalanceAfter(balanceAfter);
        txn.setDescription(description);
        return txn;
    }

    // ================= DEPOSIT =================

    // Adds money to the customer's own account. Returns the saved transaction.
    public Transaction deposit(int userId, int accountId, String amountText) throws BankException {
        BigDecimal amount = readAmount(amountText);

        Connection con = null;
        boolean committed = false;
        try {
            String reference = generateUniqueReference();

            con = DBConnection.getConnection();
            con.setAutoCommit(false);                                     // START

            // lock the account so nobody else changes the balance meanwhile
            Account account = accountDAO.getAccountByIdForUpdate(con, accountId);
            if (account == null || account.getUserId() != userId) {
                throw new BankException("Account not found.");            // ownership check
            }
            ServiceHelper.checkAccountIsActive(account);

            if (!accountDAO.addBalance(con, accountId, amount)) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            BigDecimal newBalance = accountDAO.getBalance(con, accountId);

            Transaction txn = buildTransaction(reference, account, null,
                    Constants.TXN_DEPOSIT, amount, newBalance, "Cash deposit");
            transactionDAO.insertTransaction(con, txn);

            con.commit();                                                 // SAVE ALL
            committed = true;
            return txn;

        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        } finally {
            if (!committed) {
                DBConnection.rollbackQuietly(con);                        // UNDO ALL
            }
            DBConnection.closeQuietly(con);
        }
    }

    // ================= WITHDRAW =================

    // Needs the transaction PIN. Balance can never become negative.
    public Transaction withdraw(int userId, int accountId, String amountText, String pin)
            throws BankException {
        BigDecimal amount = readAmount(amountText);
        checkTransactionPin(userId, pin);

        Connection con = null;
        boolean committed = false;
        try {
            String reference = generateUniqueReference();

            con = DBConnection.getConnection();
            con.setAutoCommit(false);                                     // START

            Account account = accountDAO.getAccountByIdForUpdate(con, accountId);
            if (account == null || account.getUserId() != userId) {
                throw new BankException("Account not found.");
            }
            ServiceHelper.checkAccountIsActive(account);
            limitService.checkWithdrawLimit(con, account, amount);

            if (account.getBalance().compareTo(amount) < 0) {
                throw new BankException("Insufficient balance.");
            }
            // the DAO update has its own safety condition: balance >= amount
            if (!accountDAO.deductBalance(con, accountId, amount)) {
                throw new BankException("Insufficient balance.");
            }
            BigDecimal newBalance = accountDAO.getBalance(con, accountId);

            Transaction txn = buildTransaction(reference, account, null,
                    Constants.TXN_WITHDRAWAL, amount, newBalance, "Cash withdrawal");
            transactionDAO.insertTransaction(con, txn);

            con.commit();                                                 // SAVE ALL
            committed = true;
            return txn;

        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        } finally {
            if (!committed) {
                DBConnection.rollbackQuietly(con);                        // UNDO ALL
            }
            DBConnection.closeQuietly(con);
        }
    }

    // ================= TRANSFER =================

    // Moves money from the customer's account to another account (by account number).
    // Returns the DEBIT transaction (money going out of the sender's account).
    public Transaction transfer(int userId, int fromAccountId, String toAccountNumber,
                                String amountText, String pin, String remark) throws BankException {
        BigDecimal amount = readAmount(amountText);
        toAccountNumber = ValidationUtil.clean(toAccountNumber).toUpperCase();
        remark = ValidationUtil.clean(remark);

        if (!ValidationUtil.isValidAccountNumber(toAccountNumber)) {
            throw new BankException("Enter a valid 12-digit or UBDEMO account number.");
        }
        if (remark.length() > MAX_REMARK_LENGTH) {
            throw new BankException("Remark can be at most " + MAX_REMARK_LENGTH + " characters.");
        }
        checkTransactionPin(userId, pin);

        Connection con = null;
        boolean committed = false;
        try {
            // ---- Step 1: find both accounts (no lock yet) just to know their ids ----
            Account senderCheck = accountDAO.getAccountByIdAndUser(fromAccountId, userId);
            if (senderCheck == null) {
                throw new BankException("Sender account not found.");
            }
            Account receiverCheck = accountDAO.getAccountByNumber(toAccountNumber);
            if (receiverCheck == null) {
                throw new BankException("Receiver account number does not exist.");
            }
            int senderId = senderCheck.getAccountId();
            int receiverId = receiverCheck.getAccountId();
            if (senderId == receiverId) {
                throw new BankException("You cannot transfer money to the same account.");
            }
            String reference = generateUniqueReference();

            // ---- Step 2: start the JDBC transaction and lock BOTH accounts ----
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Always lock the smaller account_id first. Then two transfers in opposite
            // directions (A to B and B to A) can never block each other (no deadlock).
            int firstId = Math.min(senderId, receiverId);
            int secondId = Math.max(senderId, receiverId);
            Account first = accountDAO.getAccountByIdForUpdate(con, firstId);
            Account second = accountDAO.getAccountByIdForUpdate(con, secondId);
            if (first == null || second == null) {
                throw new BankException("Account not found.");
            }
            Account sender;
            Account receiver;
            if (first.getAccountId() == senderId) {
                sender = first;
                receiver = second;
            } else {
                sender = second;
                receiver = first;
            }

            // ---- Step 3: check all rules using the fresh, locked data ----
            if (sender.getUserId() != userId) {
                throw new BankException("Sender account not found.");
            }
            ServiceHelper.checkAccountIsActive(sender);
            if (!Constants.ACCOUNT_ACTIVE.equals(receiver.getStatus())) {
                throw new BankException("Receiver account is not active.");
            }
            limitService.checkTransferLimit(con, sender, amount);
            if (sender.getBalance().compareTo(amount) < 0) {
                throw new BankException("Insufficient balance.");
            }

            // ---- Step 4: move the money ----
            if (!accountDAO.deductBalance(con, senderId, amount)) {
                throw new BankException("Insufficient balance.");
            }
            if (!accountDAO.addBalance(con, receiverId, amount)) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            BigDecimal senderBalanceAfter = accountDAO.getBalance(con, senderId);
            BigDecimal receiverBalanceAfter = accountDAO.getBalance(con, receiverId);

            // ---- Step 5: save two records with the SAME reference number ----
            String debitText = remark;
            String creditText = remark;
            if (remark.isEmpty()) {
                debitText = "Transfer to A/C " + receiver.getAccountNumber();
                creditText = "Transfer from A/C " + sender.getAccountNumber();
            }
            Transaction debit = buildTransaction(reference, sender, receiverId,
                    Constants.TXN_TRANSFER_DEBIT, amount, senderBalanceAfter, debitText);
            debit.setRelatedAccountNumber(receiver.getAccountNumber());
            Transaction credit = buildTransaction(reference, receiver, senderId,
                    Constants.TXN_TRANSFER_CREDIT, amount, receiverBalanceAfter, creditText);

            transactionDAO.insertTransaction(con, debit);
            transactionDAO.insertTransaction(con, credit);

            // ---- Step 6: save everything together ----
            con.commit();
            committed = true;
            return debit;

        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        } finally {
            if (!committed) {
                DBConnection.rollbackQuietly(con);       // any problem = nothing is saved
            }
            DBConnection.closeQuietly(con);
        }
    }

    // ================= HISTORY, STATEMENTS, SEARCH, RECEIPT =================

    // Checks that the account belongs to the customer
    private Account getOwnedAccount(int userId, int accountId) throws SQLException, BankException {
        Account account = accountDAO.getAccountByIdAndUser(accountId, userId);
        if (account == null) {
            throw new BankException("Account not found.");
        }
        return account;
    }

    // Full history of one account
    public List<Transaction> getTransactionHistory(int userId, int accountId) throws BankException {
        try {
            getOwnedAccount(userId, accountId);
            return transactionDAO.getTransactionsByAccount(accountId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Last 5 transactions of one account
    public List<Transaction> getMiniStatement(int userId, int accountId) throws BankException {
        try {
            getOwnedAccount(userId, accountId);
            return transactionDAO.getLastTransactions(accountId, MINI_STATEMENT_SIZE);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Date-wise statement. Dates come from the HTML date input as yyyy-MM-dd.
    public List<Transaction> getStatement(int userId, int accountId, String fromText, String toText)
            throws BankException {
        Date fromDate = ValidationUtil.parseDate(fromText);
        Date toDate = ValidationUtil.parseDate(toText);
        if (fromDate == null || toDate == null) {
            throw new BankException("Select a valid From date and To date.");
        }
        if (fromDate.after(toDate)) {
            throw new BankException("From date cannot be after To date.");
        }
        try {
            getOwnedAccount(userId, accountId);
            return transactionDAO.getTransactionsByAccountAndDate(accountId, fromDate, toDate);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Recent transactions of all accounts of the customer (dashboard)
    public List<Transaction> getRecentTransactions(int userId, int limit) throws BankException {
        try {
            return transactionDAO.getRecentTransactionsByUser(userId, limit);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Search in the customer's own transactions
    public List<Transaction> searchMyTransactions(int userId, String keyword) throws BankException {
        keyword = ValidationUtil.clean(keyword);
        if (keyword.isEmpty()) {
            throw new BankException("Enter something to search.");
        }
        if (keyword.length() > 50) {
            throw new BankException("Search text is too long.");
        }
        try {
            return transactionDAO.searchTransactionsByUser(userId, keyword);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // For the PDF receipt: only the owner of the transaction can get it
    public Transaction getReceipt(int userId, String referenceNumber) throws BankException {
        referenceNumber = ValidationUtil.clean(referenceNumber);
        if (referenceNumber.isEmpty()) {
            throw new BankException("Transaction reference is missing.");
        }
        try {
            Transaction txn = transactionDAO.getTransactionForReceipt(referenceNumber, userId);
            if (txn == null) {
                throw new BankException("Transaction not found.");
            }
            return txn;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
