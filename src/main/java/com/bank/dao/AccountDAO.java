package com.bank.dao;

import com.bank.model.Account;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * AccountDAO.java
 * Package: com.bank.dao
 * Works with tables: accounts (and users, only to read the owner name)
 *
 * TWO kinds of methods:
 *  1. Normal methods (no Connection parameter): they open and close their
 *     own connection. Used for reading data and simple updates.
 *  2. "Transaction" methods (Connection parameter): they use a connection
 *     given by the Service. The Service starts the JDBC transaction
 *     (setAutoCommit(false)) and calls commit() or rollback().
 *     These are used for deposit, withdraw and transfer, so that the
 *     balance update and the transaction record succeed or fail TOGETHER.
 */
public class AccountDAO {

    // Columns of accounts table (used in queries without a JOIN)
    private static final String ACCOUNT_COLUMNS =
            "account_id, account_number, user_id, account_type, balance, interest_rate, "
          + "branch_code, is_demo, status, opened_date, created_at, updated_at";

    // Same columns with prefix "a." (used in queries with a JOIN, alias a = accounts)
    private static final String ACCOUNT_COLUMNS_A =
            "a.account_id, a.account_number, a.user_id, a.account_type, a.balance, "
          + "a.interest_rate, a.branch_code, a.is_demo, a.status, a.opened_date, a.created_at, a.updated_at";

    // Copies ONE row of the ResultSet into an Account object
    private Account extractAccount(ResultSet rs) throws SQLException {
        Account account = new Account();
        account.setAccountId(rs.getInt("account_id"));
        account.setAccountNumber(rs.getString("account_number"));
        account.setUserId(rs.getInt("user_id"));
        account.setAccountType(rs.getString("account_type"));
        account.setBalance(rs.getBigDecimal("balance"));
        account.setInterestRate(rs.getBigDecimal("interest_rate"));
        account.setBranchCode(rs.getString("branch_code"));
        account.setDemo(rs.getBoolean("is_demo"));
        account.setStatus(rs.getString("status"));
        account.setOpenedDate(rs.getDate("opened_date"));
        account.setCreatedAt(rs.getTimestamp("created_at"));
        account.setUpdatedAt(rs.getTimestamp("updated_at"));
        return account;
    }

    // ================= CREATE ACCOUNT =================

    // Saves a new account with status PENDING and balance 0.
    // Returns the new account_id. If the account number already exists,
    // MySQL throws an error (UNIQUE) and the Service generates another number.
    public int insertAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, user_id, account_type, balance, "
                   + "interest_rate, status, opened_date) VALUES (?, ?, ?, 0.00, ?, ?, CURDATE())";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, account.getAccountNumber());
            ps.setInt(2, account.getUserId());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getInterestRate());
            ps.setString(5, account.getStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean accountNumberExists(String accountNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ================= READ ACCOUNTS =================

    // Returns null if not found
    public Account getAccountById(int accountId) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccount(rs);
                }
            }
        }
        return null;
    }

    // Returns null if not found
    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccount(rs);
                }
            }
        }
        return null;
    }

    // OWNERSHIP CHECK: returns the account only if it belongs to this customer.
    // Returns null otherwise. Use this whenever a customer sends an account id.
    public Account getAccountByIdAndUser(int accountId, int userId) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                   + "WHERE account_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccount(rs);
                }
            }
        }
        return null;
    }

    // All accounts of one customer (oldest first)
    public List<Account> getAccountsByUserId(int userId) throws SQLException {
        List<Account> list = new ArrayList<Account>();
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                   + "WHERE user_id = ? ORDER BY account_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractAccount(rs));
                }
            }
        }
        return list;
    }

    // ================= ADMIN SIDE =================

    // All accounts with the owner name (newest first)
    public List<Account> getAllAccounts() throws SQLException {
        List<Account> list = new ArrayList<Account>();
        String sql = "SELECT " + ACCOUNT_COLUMNS_A + ", u.full_name "
                   + "FROM accounts a JOIN users u ON a.user_id = u.user_id "
                   + "ORDER BY a.account_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Account account = extractAccount(rs);
                account.setOwnerName(rs.getString("full_name"));
                list.add(account);
            }
        }
        return list;
    }

    // Search by account number or customer name
    public List<Account> searchAccounts(String keyword) throws SQLException {
        List<Account> list = new ArrayList<Account>();
        String sql = "SELECT " + ACCOUNT_COLUMNS_A + ", u.full_name "
                   + "FROM accounts a JOIN users u ON a.user_id = u.user_id "
                   + "WHERE a.account_number LIKE ? OR u.full_name LIKE ? "
                   + "ORDER BY a.account_id DESC";
        String pattern = "%" + keyword + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Account account = extractAccount(rs);
                    account.setOwnerName(rs.getString("full_name"));
                    list.add(account);
                }
            }
        }
        return list;
    }

    // Set status: PENDING, ACTIVE, FROZEN, BLOCKED or CLOSED (see Constants)
    public boolean updateAccountStatus(int accountId, String status) throws SQLException {
        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================= TRANSACTION METHODS (use the Connection given by Service) =================

    // Reads the account AND LOCKS its row (FOR UPDATE) until commit/rollback.
    // So two customers cannot change the same balance at the same moment.
    // Returns null if not found.
    public Account getAccountByIdForUpdate(Connection con, int accountId) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                   + "WHERE account_id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccount(rs);
                }
            }
        }
        return null;
    }

    // Same as above, but searches by account number (used for the receiver of a transfer)
    public Account getAccountByNumberForUpdate(Connection con, String accountNumber) throws SQLException {
        String sql = "SELECT " + ACCOUNT_COLUMNS + " FROM accounts "
                   + "WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccount(rs);
                }
            }
        }
        return null;
    }

    // Reduces the balance. The condition "balance >= ?" means the balance can
    // NEVER become negative. Returns false (nothing changed) if balance is too low.
    public boolean deductBalance(Connection con, int accountId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance - ? "
                   + "WHERE account_id = ? AND balance >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            ps.setBigDecimal(3, amount);
            return ps.executeUpdate() > 0;
        }
    }

    // Increases the balance (deposit, or receiver of a transfer)
    public boolean addBalance(Connection con, int accountId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setInt(2, accountId);
            return ps.executeUpdate() > 0;
        }
    }

    // Reads the latest balance (used to fill balance_after in the transaction record)
    public BigDecimal getBalance(Connection con, int accountId) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("balance");
                }
            }
        }
        return null;
    }
}
