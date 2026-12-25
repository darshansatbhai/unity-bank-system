package com.bank.dao;

import com.bank.model.TransactionLimit;
import com.bank.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * LimitDAO.java
 * Package: com.bank.dao
 * Works with table: transaction_limits
 *
 * The table has exactly one row per account type (SAVINGS and CURRENT).
 * TransactionService reads the limit of the account's type before every
 * withdrawal and transfer.
 */
public class LimitDAO {

    private static final String LIMIT_COLUMNS =
            "limit_id, account_type, per_transaction_limit, daily_withdraw_limit, daily_transfer_limit";

    // Copies ONE row of the ResultSet into a TransactionLimit object
    private TransactionLimit extractLimit(ResultSet rs) throws SQLException {
        TransactionLimit limit = new TransactionLimit();
        limit.setLimitId(rs.getInt("limit_id"));
        limit.setAccountType(rs.getString("account_type"));
        limit.setPerTransactionLimit(rs.getBigDecimal("per_transaction_limit"));
        limit.setDailyWithdrawLimit(rs.getBigDecimal("daily_withdraw_limit"));
        limit.setDailyTransferLimit(rs.getBigDecimal("daily_transfer_limit"));
        return limit;
    }

    // Limit of one account type ("SAVINGS" or "CURRENT"). Returns null if not found.
    public TransactionLimit getLimitByAccountType(String accountType) throws SQLException {
        String sql = "SELECT " + LIMIT_COLUMNS + " FROM transaction_limits WHERE account_type = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractLimit(rs);
                }
            }
        }
        return null;
    }

    // Both rows (for showing the limits on a page)
    public List<TransactionLimit> getAllLimits() throws SQLException {
        List<TransactionLimit> list = new ArrayList<TransactionLimit>();
        String sql = "SELECT " + LIMIT_COLUMNS + " FROM transaction_limits ORDER BY limit_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractLimit(rs));
            }
        }
        return list;
    }

    // Updates the three limits for an account type (SAVINGS or CURRENT)
    public boolean updateLimit(String accountType, BigDecimal perTransactionLimit,
                               BigDecimal dailyWithdrawLimit, BigDecimal dailyTransferLimit)
            throws SQLException {
        String sql = "UPDATE transaction_limits SET per_transaction_limit = ?, "
                   + "daily_withdraw_limit = ?, daily_transfer_limit = ? "
                   + "WHERE account_type = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, perTransactionLimit);
            ps.setBigDecimal(2, dailyWithdrawLimit);
            ps.setBigDecimal(3, dailyTransferLimit);
            ps.setString(4, accountType);
            return ps.executeUpdate() > 0;
        }
    }
}
