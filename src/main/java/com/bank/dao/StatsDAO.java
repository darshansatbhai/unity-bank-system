package com.bank.dao;

import com.bank.util.Constants;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * StatsDAO.java
 * Package: com.bank.dao
 * Works with tables: users, accounts, transactions, loan_applications,
 * account_requests, account_closure_requests
 *
 * All numbers of the Admin Dashboard come from here (real COUNT / SUM
 * queries, nothing is typed by hand). Methods that return a Map are meant for
 * the Chart.js charts: key = label, value = number.
 */
public class StatsDAO {

    // ---------- two small helper methods, reused by all count/sum methods ----------

    // Runs "SELECT COUNT(*) ..." and returns the number. If param is not null,
    // it is put in the first ? of the query.
    private int getCount(String sql, String param) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Runs "SELECT COALESCE(SUM(amount), 0) ..." and returns the total.
    // COALESCE gives 0 when there are no rows (SUM would give NULL).
    private BigDecimal getTotal(String sql, String param) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Runs a "SELECT label, COUNT(*) ... GROUP BY label" query and returns it as a Map.
    // LinkedHashMap keeps the rows in the same order as the query.
    private Map<String, Integer> getCountMap(String sql) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<String, Integer>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }

    // ================= DASHBOARD CARDS =================

    public int getTotalCustomers() throws SQLException {
        return getCount("SELECT COUNT(*) FROM users", null);
    }

    public int getTotalAccounts() throws SQLException {
        return getCount("SELECT COUNT(*) FROM accounts", null);
    }

    public int getActiveAccounts() throws SQLException {
        return getCount("SELECT COUNT(*) FROM accounts WHERE status = ?", Constants.ACCOUNT_ACTIVE);
    }

    public int getBlockedAccounts() throws SQLException {
        return getCount("SELECT COUNT(*) FROM accounts WHERE status = ?", Constants.ACCOUNT_BLOCKED);
    }

    // A transfer is counted once (only its debit row), not twice
    public int getTotalTransactions() throws SQLException {
        return getCount("SELECT COUNT(*) FROM transactions WHERE transaction_type <> ?",
                Constants.TXN_TRANSFER_CREDIT);
    }

    public BigDecimal getTotalDeposits() throws SQLException {
        return getTotal("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE transaction_type = ?",
                Constants.TXN_DEPOSIT);
    }

    public BigDecimal getTotalWithdrawals() throws SQLException {
        return getTotal("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE transaction_type = ?",
                Constants.TXN_WITHDRAWAL);
    }

    // Total money moved by transfers (debit rows only, so nothing is counted twice)
    public BigDecimal getTotalTransfers() throws SQLException {
        return getTotal("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE transaction_type = ?",
                Constants.TXN_TRANSFER_DEBIT);
    }

    public int getTotalLoanApplications() throws SQLException {
        return getCount("SELECT COUNT(*) FROM loan_applications", null);
    }

    public int getPendingLoans() throws SQLException {
        return getCount("SELECT COUNT(*) FROM loan_applications WHERE status = ?",
                Constants.STATUS_PENDING);
    }

    // "Pending Account Requests" card: OPEN, FREEZE and UNFREEZE requests waiting for admin
    public int getPendingAccountRequests() throws SQLException {
        return getCount("SELECT COUNT(*) FROM account_requests WHERE status = ?",
                Constants.STATUS_PENDING);
    }

    public int getPendingClosureRequests() throws SQLException {
        return getCount("SELECT COUNT(*) FROM account_closure_requests WHERE status = ?",
                Constants.STATUS_PENDING);
    }

    // ================= CHART DATA =================

    // Doughnut chart: how many accounts in each status (ACTIVE, PENDING, ...)
    public Map<String, Integer> getAccountCountByStatus() throws SQLException {
        return getCountMap("SELECT status, COUNT(*) FROM accounts GROUP BY status ORDER BY status");
    }

    // Pie chart: SAVINGS and CURRENT accounts
    public Map<String, Integer> getAccountCountByType() throws SQLException {
        return getCountMap("SELECT account_type, COUNT(*) FROM accounts "
                         + "GROUP BY account_type ORDER BY account_type");
    }

    // Chart: loans in each status (PENDING, APPROVED, REJECTED)
    public Map<String, Integer> getLoanCountByStatus() throws SQLException {
        return getCountMap("SELECT status, COUNT(*) FROM loan_applications "
                         + "GROUP BY status ORDER BY status");
    }

    // Line chart: number of transactions on each of the last 7 days.
    // Key = date like 2026-12-06. A day with no transactions is not in the Map
    // (the JSP/Service can show 0 for it).
    public Map<String, Integer> getTransactionCountLast7Days() throws SQLException {
        return getCountMap("SELECT DATE(transaction_date) AS txn_day, COUNT(*) FROM transactions "
                         + "WHERE transaction_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) "
                         + "GROUP BY DATE(transaction_date) ORDER BY txn_day");
    }

    // ================= CUSTOMER ANALYTICS =================

    // Total amount for one customer across specific transaction types (30 days if recentOnly = true)
    public BigDecimal getUserFlowSum(int userId, String type1, String type2, boolean last30Days)
            throws SQLException {
        String sql = "SELECT COALESCE(SUM(t.amount), 0) FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "WHERE a.user_id = ? AND t.transaction_type IN (?, ?)";
        if (last30Days) {
            sql += " AND t.transaction_date >= DATE_SUB(CURDATE(), INTERVAL 29 DAY)";
        }
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, type1);
            ps.setString(3, type2);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        }
    }

    // Sum of amounts grouped by transaction_type for a customer
    public Map<String, BigDecimal> getUserAmountByType(int userId) throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<String, BigDecimal>();
        String sql = "SELECT t.transaction_type, COALESCE(SUM(t.amount), 0) FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "WHERE a.user_id = ? GROUP BY t.transaction_type ORDER BY t.transaction_type";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getBigDecimal(2));
                }
            }
        }
        return map;
    }

    // Number of transactions per day in the last 7 days for a specific customer
    public Map<String, Integer> getUserTransactionCountLast7Days(int userId) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<String, Integer>();
        String sql = "SELECT DATE(t.transaction_date) AS txn_day, COUNT(*) FROM transactions t "
                   + "JOIN accounts a ON t.account_id = a.account_id "
                   + "WHERE a.user_id = ? AND t.transaction_date >= DATE_SUB(CURDATE(), INTERVAL 6 DAY) "
                   + "GROUP BY DATE(t.transaction_date) ORDER BY txn_day";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        return map;
    }

    // ================= UNITY BANK EXTENDED ANALYTICS =================

    public int getPendingKycCount() throws SQLException {
        return getCount("SELECT COUNT(*) FROM kyc_records WHERE status IN ('PENDING','UNDER_REVIEW')", null);
    }

    public int getActiveDepositsCount() throws SQLException {
        return getCount("SELECT COUNT(*) FROM fixed_deposits WHERE status = 'ACTIVE'", null);
    }

    public BigDecimal getTotalDepositVolume() throws SQLException {
        return getTotal("SELECT COALESCE(SUM(principal), 0) FROM fixed_deposits WHERE status = 'ACTIVE'", null);
    }

    public int getActiveLoansCount() throws SQLException {
        return getCount("SELECT COUNT(*) FROM loan_applications WHERE status = 'APPROVED'", null);
    }

    public int getOpenComplaintsCount() throws SQLException {
        return getCount("SELECT COUNT(*) FROM complaints WHERE status IN ('OPEN','IN_PROGRESS')", null);
    }

    public Map<String, Integer> getKycCountByStatus() throws SQLException {
        return getCountMap("SELECT status, COUNT(*) FROM kyc_records GROUP BY status ORDER BY status");
    }

    public Map<String, Integer> getMonthlyRegistrations() throws SQLException {
        return getCountMap("SELECT DATE_FORMAT(created_at, '%Y-%m') AS ym, COUNT(*) FROM users "
                         + "GROUP BY ym ORDER BY ym DESC LIMIT 6");
    }

    public int getUnreadNotificationsCount(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE (user_id = ? OR user_id IS NULL) AND is_read = FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
