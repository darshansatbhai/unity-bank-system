package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.AdminLogDAO;
import com.bank.dao.LoanDAO;
import com.bank.dao.RequestDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UpiDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.AccountRequest;
import com.bank.model.AdminLog;
import com.bank.model.ClosureRequest;
import com.bank.model.Loan;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import com.bank.util.NumberGenerator;
import com.bank.util.ValidationUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * AdminService.java
 * Package: com.bank.service
 * Uses DAOs: UserDAO, AccountDAO, TransactionDAO, LoanDAO, RequestDAO, AdminLogDAO
 *
 * Everything the admin can do. Every action that CHANGES data writes a line
 * in admin_activity_logs (who did what, from which IP address).
 * The Servlet must pass the adminId from the session and request.getRemoteAddr().
 */
public class AdminService {

    private UserDAO userDAO = new UserDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private LoanDAO loanDAO = new LoanDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private AdminLogDAO adminLogDAO = new AdminLogDAO();
    private LimitService limitService = new LimitService();

    // ================= SMALL PRIVATE HELPERS =================

    // Writes an activity log. If writing the log fails, the main work is NOT cancelled.
    private void writeLog(int adminId, String action, String details, String ipAddress) {
        try {
            adminLogDAO.insertLog(adminId, action, details, ipAddress);
        } catch (SQLException e) {
            System.out.println("Could not write admin log: " + e.getMessage());
        }
    }

    // Admin remarks: optional, maximum 255 characters
    private String checkRemarks(String remarks, String defaultText) throws BankException {
        remarks = ValidationUtil.clean(remarks);
        if (remarks.length() > 255) {
            throw new BankException("Remarks can be at most 255 characters.");
        }
        if (remarks.isEmpty()) {
            return defaultText;
        }
        return remarks;
    }

    // ================= CUSTOMERS =================

    public List<User> getAllCustomers() throws BankException {
        try {
            List<User> users = userDAO.getAllUsers();
            ServiceHelper.removeSecrets(users);
            return users;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<User> searchCustomers(String keyword) throws BankException {
        keyword = ValidationUtil.clean(keyword);
        if (keyword.isEmpty()) {
            return getAllCustomers();
        }
        try {
            List<User> users = userDAO.searchUsers(keyword);
            ServiceHelper.removeSecrets(users);
            return users;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public User getCustomerDetails(int userId) throws BankException {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("Customer not found.");
            }
            ServiceHelper.removeSecrets(user);
            return user;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Account> getCustomerAccounts(int userId) throws BankException {
        try {
            return accountDAO.getAccountsByUserId(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Loan> getCustomerLoans(int userId) throws BankException {
        try {
            return loanDAO.getLoansByUser(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Transaction> getCustomerRecentTransactions(int userId) throws BankException {
        try {
            return transactionDAO.getRecentTransactionsByUser(userId, 15);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void blockCustomer(int adminId, int userId, String ipAddress) throws BankException {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("Customer not found.");
            }
            if (Constants.USER_BLOCKED.equals(user.getStatus())) {
                throw new BankException("Customer is already blocked.");
            }
            userDAO.updateUserStatus(userId, Constants.USER_BLOCKED);
            writeLog(adminId, "BLOCK_CUSTOMER", "Blocked customer " + user.getFullName()
                    + " (" + user.getEmail() + ")", ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void activateCustomer(int adminId, int userId, String ipAddress) throws BankException {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("Customer not found.");
            }
            if (Constants.USER_ACTIVE.equals(user.getStatus())) {
                throw new BankException("Customer is already active.");
            }
            userDAO.updateUserStatus(userId, Constants.USER_ACTIVE);
            writeLog(adminId, "ACTIVATE_CUSTOMER", "Activated customer " + user.getFullName()
                    + " (" + user.getEmail() + ")", ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= ACCOUNTS =================

    public List<Account> getAllAccounts() throws BankException {
        try {
            return accountDAO.getAllAccounts();
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Account> searchAccounts(String keyword) throws BankException {
        keyword = ValidationUtil.clean(keyword);
        if (keyword.isEmpty()) {
            return getAllAccounts();
        }
        try {
            return accountDAO.searchAccounts(keyword);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Block an ACTIVE or FROZEN account
    public void blockAccount(int adminId, int accountId, String ipAddress) throws BankException {
        try {
            Account account = accountDAO.getAccountById(accountId);
            if (account == null) {
                throw new BankException("Account not found.");
            }
            String status = account.getStatus();
            if (!Constants.ACCOUNT_ACTIVE.equals(status) && !Constants.ACCOUNT_FROZEN.equals(status)) {
                throw new BankException("Only an active or frozen account can be blocked.");
            }
            accountDAO.updateAccountStatus(accountId, Constants.ACCOUNT_BLOCKED);
            writeLog(adminId, "BLOCK_ACCOUNT", "Blocked account " + account.getAccountNumber(), ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Activate a BLOCKED or FROZEN account.
    // (A PENDING account is activated by approving its OPEN request.)
    public void activateAccount(int adminId, int accountId, String ipAddress) throws BankException {
        try {
            Account account = accountDAO.getAccountById(accountId);
            if (account == null) {
                throw new BankException("Account not found.");
            }
            String status = account.getStatus();
            if (!Constants.ACCOUNT_BLOCKED.equals(status) && !Constants.ACCOUNT_FROZEN.equals(status)) {
                throw new BankException("Only a blocked or frozen account can be activated.");
            }
            accountDAO.updateAccountStatus(accountId, Constants.ACCOUNT_ACTIVE);
            writeLog(adminId, "ACTIVATE_ACCOUNT", "Activated account " + account.getAccountNumber(),
                    ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= ACCOUNT REQUESTS (OPEN / FREEZE / UNFREEZE) =================

    public List<AccountRequest> getAllAccountRequests() throws BankException {
        try {
            return requestDAO.getAllAccountRequests();
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // The account is changed FIRST and the request is marked SECOND. If something fails
    // in between, the request is still PENDING and the admin can simply approve it again.
    public void approveAccountRequest(int adminId, int requestId, String remarks, String ipAddress)
            throws BankException {
        remarks = checkRemarks(remarks, "Approved");
        try {
            AccountRequest request = requestDAO.getAccountRequestById(requestId);
            if (request == null) {
                throw new BankException("Request not found.");
            }
            if (!Constants.STATUS_PENDING.equals(request.getStatus())) {
                throw new BankException("This request is already processed.");
            }
            Account account = accountDAO.getAccountById(request.getAccountId());
            if (account == null) {
                throw new BankException("Account not found.");
            }

            // decide the new account status, according to the type of request
            String type = request.getRequestType();
            String newStatus;
            if (Constants.REQUEST_OPEN.equals(type)) {
                if (!Constants.ACCOUNT_PENDING.equals(account.getStatus())) {
                    throw new BankException("This account is not waiting for approval.");
                }
                newStatus = Constants.ACCOUNT_ACTIVE;
            } else if (Constants.REQUEST_FREEZE.equals(type)) {
                if (!Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                    throw new BankException("Only an active account can be frozen.");
                }
                newStatus = Constants.ACCOUNT_FROZEN;
            } else {
                if (!Constants.ACCOUNT_FROZEN.equals(account.getStatus())) {
                    throw new BankException("Only a frozen account can be unfrozen.");
                }
                newStatus = Constants.ACCOUNT_ACTIVE;
            }

            accountDAO.updateAccountStatus(account.getAccountId(), newStatus);
            if (Constants.ACCOUNT_ACTIVE.equals(newStatus)) {
                try {
                    User owner = userDAO.getUserById(account.getUserId());
                    new UpiDAO().ensureHandleForUser(account.getUserId(), account.getAccountId(),
                            owner != null ? owner.getFullName() : null);
                } catch (SQLException upiErr) {
                    System.out.println("UPI handle sync skipped for account " + account.getAccountId());
                }
            }
            boolean done = requestDAO.processAccountRequest(requestId, Constants.STATUS_APPROVED,
                    remarks, adminId);
            if (!done) {
                throw new BankException("This request is already processed.");
            }
            writeLog(adminId, "APPROVE_ACCOUNT_REQUEST", type + " request " + requestId
                    + " approved for account " + account.getAccountNumber(), ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void rejectAccountRequest(int adminId, int requestId, String remarks, String ipAddress)
            throws BankException {
        remarks = checkRemarks(remarks, "Rejected");
        try {
            AccountRequest request = requestDAO.getAccountRequestById(requestId);
            if (request == null) {
                throw new BankException("Request not found.");
            }
            if (!Constants.STATUS_PENDING.equals(request.getStatus())) {
                throw new BankException("This request is already processed.");
            }
            Account account = accountDAO.getAccountById(request.getAccountId());

            // A rejected OPEN request: the waiting account is not needed any more
            if (Constants.REQUEST_OPEN.equals(request.getRequestType()) && account != null
                    && Constants.ACCOUNT_PENDING.equals(account.getStatus())) {
                accountDAO.updateAccountStatus(account.getAccountId(), Constants.ACCOUNT_CLOSED);
            }

            boolean done = requestDAO.processAccountRequest(requestId, Constants.STATUS_REJECTED,
                    remarks, adminId);
            if (!done) {
                throw new BankException("This request is already processed.");
            }
            writeLog(adminId, "REJECT_ACCOUNT_REQUEST", request.getRequestType() + " request "
                    + requestId + " rejected", ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= ACCOUNT CLOSURE REQUESTS =================

    public List<ClosureRequest> getAllClosureRequests() throws BankException {
        try {
            return requestDAO.getAllClosureRequests();
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // The account is closed ONLY if its balance is zero
    public void approveClosureRequest(int adminId, int closureId, String remarks, String ipAddress)
            throws BankException {
        remarks = checkRemarks(remarks, "Approved");
        try {
            ClosureRequest request = requestDAO.getClosureRequestById(closureId);
            if (request == null) {
                throw new BankException("Request not found.");
            }
            if (!Constants.STATUS_PENDING.equals(request.getStatus())) {
                throw new BankException("This request is already processed.");
            }
            Account account = accountDAO.getAccountById(request.getAccountId());
            if (account == null) {
                throw new BankException("Account not found.");
            }
            String oldStatus = account.getStatus();

            // Close first. After this, no deposit/withdrawal can start on this account.
            accountDAO.updateAccountStatus(account.getAccountId(), Constants.ACCOUNT_CLOSED);

            // Check the balance again AFTER closing (it may have changed a moment ago)
            Account closed = accountDAO.getAccountById(account.getAccountId());
            if (closed.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                accountDAO.updateAccountStatus(account.getAccountId(), oldStatus);  // undo
                throw new BankException("Account balance is not zero. It cannot be closed.");
            }

            boolean done = requestDAO.processClosureRequest(closureId, Constants.STATUS_APPROVED,
                    remarks, adminId);
            if (!done) {
                throw new BankException("This request is already processed.");
            }
            writeLog(adminId, "APPROVE_CLOSURE", "Closed account " + account.getAccountNumber(),
                    ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void rejectClosureRequest(int adminId, int closureId, String remarks, String ipAddress)
            throws BankException {
        remarks = checkRemarks(remarks, "Rejected");
        try {
            ClosureRequest request = requestDAO.getClosureRequestById(closureId);
            if (request == null) {
                throw new BankException("Request not found.");
            }
            boolean done = requestDAO.processClosureRequest(closureId, Constants.STATUS_REJECTED,
                    remarks, adminId);
            if (!done) {
                throw new BankException("This request is already processed.");
            }
            writeLog(adminId, "REJECT_CLOSURE", "Rejected closure of account "
                    + request.getAccountNumber(), ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= LOANS =================

    public List<Loan> getAllLoans() throws BankException {
        try {
            return loanDAO.getAllLoans();
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void approveLoan(int adminId, int loanId, String remarks, String ipAddress)
            throws BankException {
        approveLoan(adminId, loanId, remarks, false, ipAddress);
    }

    public void approveLoan(int adminId, int loanId, String remarks, boolean disburse, String ipAddress)
            throws BankException {
        if (!disburse) {
            processLoan(adminId, loanId, Constants.STATUS_APPROVED, remarks, "Approved",
                    "APPROVE_LOAN", ipAddress);
            return;
        }
        remarks = checkRemarks(remarks, "Approved and disbursed");
        Connection con = null;
        boolean committed = false;
        try {
            Loan loanCheck = loanDAO.getLoanById(loanId);
            if (loanCheck == null) {
                throw new BankException("Loan application not found.");
            }
            if (!Constants.STATUS_PENDING.equals(loanCheck.getStatus())) {
                throw new BankException("This loan application is already processed.");
            }

            String reference = null;
            for (int attempt = 0; attempt < 10; attempt++) {
                String candidate = NumberGenerator.generateTransactionReference();
                if (!transactionDAO.referenceExists(candidate)) {
                    reference = candidate;
                    break;
                }
            }
            if (reference == null) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            Account account = accountDAO.getAccountByIdForUpdate(con, loanCheck.getAccountId());
            if (account == null) {
                throw new BankException("Linked account not found.");
            }
            if (!Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                throw new BankException("Linked account is not active and cannot receive loan disbursement.");
            }

            boolean done = loanDAO.updateLoanStatus(con, loanId, Constants.STATUS_APPROVED, remarks, adminId);
            if (!done) {
                throw new BankException("This loan application is already processed.");
            }
            if (!accountDAO.addBalance(con, account.getAccountId(), loanCheck.getLoanAmount())) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            BigDecimal newBalance = accountDAO.getBalance(con, account.getAccountId());

            Transaction txn = new Transaction();
            txn.setReferenceNumber(reference);
            txn.setAccountId(account.getAccountId());
            txn.setRelatedAccountId(null);
            txn.setTransactionType(Constants.TXN_DEPOSIT);
            txn.setAmount(loanCheck.getLoanAmount());
            txn.setBalanceAfter(newBalance);
            txn.setDescription("Loan disbursement #" + loanId + " (" + loanCheck.getLoanType() + ")");
            transactionDAO.insertTransaction(con, txn);

            con.commit();
            committed = true;

            writeLog(adminId, "APPROVE_LOAN", "Approved & disbursed loan " + loanId + " of "
                    + loanCheck.getCustomerName() + " (" + loanCheck.getLoanAmount() + ") to "
                    + account.getAccountNumber(), ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        } finally {
            if (!committed) {
                DBConnection.rollbackQuietly(con);
            }
            DBConnection.closeQuietly(con);
        }
    }

    public void updateTransactionLimit(int adminId, String accountType, String perTxnText,
                                       String dailyWithdrawText, String dailyTransferText,
                                       String ipAddress) throws BankException {
        accountType = ValidationUtil.clean(accountType).toUpperCase();
        BigDecimal perTxn = ValidationUtil.parseAmount(perTxnText);
        BigDecimal dailyWithdraw = ValidationUtil.parseAmount(dailyWithdrawText);
        BigDecimal dailyTransfer = ValidationUtil.parseAmount(dailyTransferText);
        limitService.updateLimit(accountType, perTxn, dailyWithdraw, dailyTransfer);
        writeLog(adminId, "UPDATE_LIMITS", "Updated " + accountType + " limits (per-txn="
                + perTxn + ", withdraw=" + dailyWithdraw + ", transfer=" + dailyTransfer + ")",
                ipAddress);
    }

    public void rejectLoan(int adminId, int loanId, String remarks, String ipAddress)
            throws BankException {
        processLoan(adminId, loanId, Constants.STATUS_REJECTED, remarks, "Rejected",
                "REJECT_LOAN", ipAddress);
    }

    // Common code of approve and reject
    private void processLoan(int adminId, int loanId, String newStatus, String remarks,
                             String defaultRemarks, String logAction, String ipAddress)
            throws BankException {
        remarks = checkRemarks(remarks, defaultRemarks);
        try {
            Loan loan = loanDAO.getLoanById(loanId);
            if (loan == null) {
                throw new BankException("Loan application not found.");
            }
            // the DAO changes the loan only while it is PENDING
            boolean done = loanDAO.updateLoanStatus(loanId, newStatus, remarks, adminId);
            if (!done) {
                throw new BankException("This loan application is already processed.");
            }
            writeLog(adminId, logAction, "Loan " + loanId + " of " + loan.getCustomerName()
                    + " (" + loan.getLoanAmount() + ") " + newStatus.toLowerCase(), ipAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= TRANSACTIONS AND LOGS =================

    public List<Transaction> getAllTransactions(int limit) throws BankException {
        try {
            return transactionDAO.getAllTransactions(limit);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Transaction> searchTransactions(String keyword, int limit) throws BankException {
        keyword = ValidationUtil.clean(keyword);
        if (keyword.isEmpty()) {
            return getAllTransactions(limit);
        }
        try {
            return transactionDAO.searchAllTransactions(keyword, limit);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<AdminLog> getActivityLogs(int limit) throws BankException {
        try {
            return adminLogDAO.getAllLogs(limit);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
