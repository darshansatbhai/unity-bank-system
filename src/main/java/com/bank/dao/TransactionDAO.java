package com.bank.dao;

import com.bank.model.Transaction;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionDAO.java
 * Package: com.bank.dao
 * Works with tables: transactions (and accounts, to read account numbers)
 *
 * insertTransaction() and getTodayTotal() use the Connection given by the
 * Service (they are part of the JDBC transaction of deposit/withdraw/transfer).
 * All other methods only READ data and open their own connection.
 */
public class TransactionDAO {

    // Common SELECT used by all read methods.
    //  t = transactions, a = the account of this row,
    //  r = the other account of a transfer (LEFT JOIN because it can be NULL)
    private static final String SELECT_TXN =
            "SELECT t.transaction_id, t.reference_number, t.account_id, t.related_account_id, "
          + "t.transaction_type, t.amount, t.balance_after, t.description, t.transaction_date, "
          + "a.account_number, r.account_number AS related_account_number "
          + "FROM transactions t "
          + "JOIN accounts a ON t.account_id = a.account_id "
          + "LEFT JOIN accounts r ON t.related_account_id = r.account_id ";

    // Newest first
    private static final String ORDER_NEWEST = " ORDER BY t.transaction_date DESC, t.transaction_id DESC";

    // Copies ONE row of the ResultSet into a Transaction object
    private Transaction extractTransaction(ResultSet rs) throws SQLException {
        Transaction txn = new Transaction();
        txn.setTransactionId(rs.getInt("transaction_id"));
        txn.setReferenceNumber(rs.getString("reference_number"));
        txn.setAccountId(rs.getInt("account_id"));

        // related_account_id can be NULL (deposit and withdrawal have no other account)
        int relatedId = rs.getInt("related_account_id");
        if (rs.wasNull()) {
            txn.setRelatedAccountId(null);
        } else {
            txn.setRelatedAccountId(relatedId);
        }

        txn.setTransactionType(rs.getString("transaction_type"));
        txn.setAmount(rs.getBigDecimal("amount"));
        txn.setBalanceAfter(rs.getBigDecimal("balance_after"));
        txn.setDescription(rs.getString("description"));
        txn.setTransactionDate(rs.getTimestamp("transaction_date"));
        txn.setAccountNumber(rs.getString("account_number"));
        txn.setRelatedAccountNumber(rs.getString("related_account_number"));
        return txn;
    }

    // Reads every row of the ResultSet into a list
    private List<Transaction> readAll(PreparedStatement ps) throws SQLException {
        List<Transaction> list = new ArrayList<Transaction>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractTransaction(rs));
            }
        }
        return list;
    }

    // ================= SAVE (inside JDBC transaction) =================

    // Saves one transaction row. Uses the SAME connection as the balance update,
    // so both are committed (or rolled back) together.
    public boolean insertTransaction(Connection con, Transaction txn) throws SQLException {
        String sql = "INSERT INTO transactions (reference_number, account_id, related_account_id, "
                   + "transaction_type, amount, balance_after, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, txn.getReferenceNumber());
            ps.setInt(2, txn.getAccountId());
            if (txn.getRelatedAccountId() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, txn.getRelatedAccountId());
            }
            ps.setString(4, txn.getTransactionType());
            ps.setBigDecimal(5, txn.getAmount());
            ps.setBigDecimal(6, txn.getBalanceAfter());
            ps.setString(7, txn.getDescription());
            return ps.executeUpdate() > 0;
        }
    }

    // DAILY LIMIT: total amount of one type (WITHDRAWAL or TRANSFER_DEBIT)
    // done today from this account. Returns 0 if nothing was done today.
    public BigDecimal getTodayTotal(Connection con, int accountId, String transactionType) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                   + "WHERE account_id = ? AND transaction_type = ? "
                   + "AND transaction_date >= CURDATE()";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, transactionType);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    public boolean referenceExists(String referenceNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM transactions WHERE reference_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, referenceNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ================= CUSTOMER SIDE (read only) =================

    // Full history of ONE account (Service must first check the account belongs to the customer)
    public List<Transaction> getTransactionsByAccount(int accountId) throws SQLException {
        String sql = SELECT_TXN + "WHERE t.account_id = ?" + ORDER_NEWEST;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            return readAll(ps);
        }
    }

    // Mini statement: only the last few rows (for example limit = 5)
    public List<Transaction> getLastTransactions(int accountId, int limit) throws SQLException {
        String sql = SELECT_TXN + "WHERE t.account_id = ?" + ORDER_NEWEST + " LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, limit);
            return readAll(ps);
        }
    }

    // Date-wise statement: from fromDate to toDate (both days included)
    public List<Transaction> getTransactionsByAccountAndDate(int accountId, Date fromDate, Date toDate)
            throws SQLException {
        String sql = SELECT_TXN
                   + "WHERE t.account_id = ? AND t.transaction_date >= ? "
                   + "AND t.transaction_date < DATE_ADD(?, INTERVAL 1 DAY)" + ORDER_NEWEST;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setDate(2, fromDate);
            ps.setDate(3, toDate);
            return readAll(ps);
        }
    }

    // Recent transactions of ALL accounts of a customer (dashboard)
    public List<Transaction> getRecentTransactionsByUser(int userId, int limit) throws SQLException {
        String sql = SELECT_TXN + "WHERE a.user_id = ?" + ORDER_NEWEST + " LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            return readAll(ps);
        }
    }

    // Search in the customer's own transactions (reference, description, type, account number)
    public List<Transaction> searchTransactionsByUser(int userId, String keyword) throws SQLException {
        String sql = SELECT_TXN
                   + "WHERE a.user_id = ? AND (t.reference_number LIKE ? OR t.description LIKE ? "
                   + "OR t.transaction_type LIKE ? OR a.account_number LIKE ?)" + ORDER_NEWEST;
        String pattern = "%" + keyword + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            return readAll(ps);
        }
    }

    // For the PDF receipt. Finds a transaction by reference number, but ONLY if
    // it belongs to this customer. Returns null otherwise.
    public Transaction getTransactionForReceipt(String referenceNumber, int userId) throws SQLException {
        String sql = SELECT_TXN
                   + "WHERE t.reference_number = ? AND a.user_id = ? ORDER BY t.transaction_id LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, referenceNumber);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractTransaction(rs);
                }
            }
        }
        return null;
    }

    // ================= ADMIN SIDE (read only) =================

    // Latest transactions of the whole bank (limit protects the page from becoming too big)
    public List<Transaction> getAllTransactions(int limit) throws SQLException {
        String sql = SELECT_TXN + ORDER_NEWEST + " LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            return readAll(ps);
        }
    }

    // Admin search by reference, account number, type or description
    public List<Transaction> searchAllTransactions(String keyword, int limit) throws SQLException {
        String sql = SELECT_TXN
                   + "WHERE t.reference_number LIKE ? OR a.account_number LIKE ? "
                   + "OR t.transaction_type LIKE ? OR t.description LIKE ?"
                   + ORDER_NEWEST + " LIMIT ?";
        String pattern = "%" + keyword + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            ps.setInt(5, limit);
            return readAll(ps);
        }
    }
}
