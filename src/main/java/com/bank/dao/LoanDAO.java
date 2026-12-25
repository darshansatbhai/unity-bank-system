package com.bank.dao;

import com.bank.model.Loan;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * LoanDAO.java
 * Package: com.bank.dao
 * Works with tables: loan_applications (and users, accounts to read the
 * customer name and account number)
 *
 * Loan status flow: PENDING -> APPROVED or REJECTED (decided by admin).
 */
public class LoanDAO {

    // Common SELECT: l = loan, u = customer, a = account of the loan
    private static final String SELECT_LOAN =
            "SELECT l.loan_id, l.user_id, l.account_id, l.loan_type, l.loan_amount, "
          + "l.tenure_months, l.interest_rate, l.purpose, l.status, l.admin_remarks, "
          + "l.processed_by, l.applied_at, l.processed_at, u.full_name, a.account_number "
          + "FROM loan_applications l "
          + "JOIN users u ON l.user_id = u.user_id "
          + "JOIN accounts a ON l.account_id = a.account_id ";

    // Copies ONE row of the ResultSet into a Loan object
    private Loan extractLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setLoanId(rs.getInt("loan_id"));
        loan.setUserId(rs.getInt("user_id"));
        loan.setAccountId(rs.getInt("account_id"));
        loan.setLoanType(rs.getString("loan_type"));
        loan.setLoanAmount(rs.getBigDecimal("loan_amount"));
        loan.setTenureMonths(rs.getInt("tenure_months"));
        loan.setInterestRate(rs.getBigDecimal("interest_rate"));
        loan.setPurpose(rs.getString("purpose"));
        loan.setStatus(rs.getString("status"));
        loan.setAdminRemarks(rs.getString("admin_remarks"));

        // processed_by is NULL until an admin decides
        int adminId = rs.getInt("processed_by");
        if (rs.wasNull()) {
            loan.setProcessedBy(null);
        } else {
            loan.setProcessedBy(adminId);
        }

        loan.setAppliedAt(rs.getTimestamp("applied_at"));
        loan.setProcessedAt(rs.getTimestamp("processed_at"));
        loan.setCustomerName(rs.getString("full_name"));
        loan.setAccountNumber(rs.getString("account_number"));
        return loan;
    }

    // Reads every row of the ResultSet into a list
    private List<Loan> readAll(PreparedStatement ps) throws SQLException {
        List<Loan> list = new ArrayList<Loan>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractLoan(rs));
            }
        }
        return list;
    }

    // ================= CUSTOMER SIDE =================

    // Saves a new loan application (status becomes PENDING by default).
    // Returns the new loan_id (0 if failed).
    public int insertLoan(Loan loan) throws SQLException {
        String sql = "INSERT INTO loan_applications (user_id, account_id, loan_type, loan_amount, "
                   + "tenure_months, interest_rate, purpose) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getUserId());
            ps.setInt(2, loan.getAccountId());
            ps.setString(3, loan.getLoanType());
            ps.setBigDecimal(4, loan.getLoanAmount());
            ps.setInt(5, loan.getTenureMonths());
            ps.setBigDecimal(6, loan.getInterestRate());
            ps.setString(7, loan.getPurpose());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    // All loans of one customer (newest first)
    public List<Loan> getLoansByUser(int userId) throws SQLException {
        String sql = SELECT_LOAN + "WHERE l.user_id = ? ORDER BY l.loan_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAll(ps);
        }
    }

    // One loan, only if it belongs to this customer. Otherwise null.
    public Loan getLoanByIdAndUser(int loanId, int userId) throws SQLException {
        String sql = SELECT_LOAN + "WHERE l.loan_id = ? AND l.user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractLoan(rs);
                }
            }
        }
        return null;
    }

    // ================= ADMIN SIDE =================

    // Returns null if not found
    public Loan getLoanById(int loanId) throws SQLException {
        String sql = SELECT_LOAN + "WHERE l.loan_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, loanId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractLoan(rs);
                }
            }
        }
        return null;
    }

    // All loans. ORDER BY l.status shows PENDING first (MySQL sorts an ENUM by
    // the order in which its values were written in database.sql).
    public List<Loan> getAllLoans() throws SQLException {
        String sql = SELECT_LOAN + "ORDER BY l.status, l.loan_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readAll(ps);
        }
    }

    // Approve or reject a loan. "AND status = PENDING" makes sure a loan that
    // is already decided cannot be changed again.
    // Returns false if the loan was not pending.
    public boolean updateLoanStatus(int loanId, String newStatus, String adminRemarks, int adminId)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return updateLoanStatus(con, loanId, newStatus, adminRemarks, adminId);
        }
    }

    // Same update using a caller-supplied JDBC Connection (for atomic approval + disbursement)
    public boolean updateLoanStatus(Connection con, int loanId, String newStatus, String adminRemarks,
                                    int adminId) throws SQLException {
        String sql = "UPDATE loan_applications SET status = ?, admin_remarks = ?, "
                   + "processed_by = ?, processed_at = NOW() "
                   + "WHERE loan_id = ? AND status = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, adminRemarks);
            ps.setInt(3, adminId);
            ps.setInt(4, loanId);
            ps.setString(5, Constants.STATUS_PENDING);
            return ps.executeUpdate() > 0;
        }
    }
}
