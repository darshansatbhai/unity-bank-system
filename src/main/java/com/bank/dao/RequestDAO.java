package com.bank.dao;

import com.bank.model.AccountRequest;
import com.bank.model.ClosureRequest;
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
 * RequestDAO.java
 * Package: com.bank.dao
 * Works with tables: account_requests, account_closure_requests
 * (and users, accounts to read the customer name and account details)
 *
 * PART A - account requests: OPEN, FREEZE or UNFREEZE an account.
 * PART B - account closure requests.
 *
 * IMPORTANT: this DAO only changes the REQUEST row. Changing the account
 * itself (ACTIVE / FROZEN / CLOSED) is done by AccountDAO.updateAccountStatus().
 * The Service calls the account update FIRST and the request update SECOND.
 * If something fails in between, the request stays PENDING and the admin can
 * simply approve it again (the same account update is harmless to repeat).
 */
public class RequestDAO {

    // r = account request, u = customer, a = account
    private static final String SELECT_ACCOUNT_REQUEST =
            "SELECT r.request_id, r.user_id, r.account_id, r.request_type, r.reason, r.status, "
          + "r.admin_remarks, r.processed_by, r.requested_at, r.processed_at, "
          + "u.full_name, a.account_number, a.account_type "
          + "FROM account_requests r "
          + "JOIN users u ON r.user_id = u.user_id "
          + "JOIN accounts a ON r.account_id = a.account_id ";

    // c = closure request, u = customer, a = account
    private static final String SELECT_CLOSURE_REQUEST =
            "SELECT c.closure_id, c.user_id, c.account_id, c.reason, c.status, "
          + "c.admin_remarks, c.processed_by, c.requested_at, c.processed_at, "
          + "u.full_name, a.account_number "
          + "FROM account_closure_requests c "
          + "JOIN users u ON c.user_id = u.user_id "
          + "JOIN accounts a ON c.account_id = a.account_id ";

    // ---------- row mapping ----------

    private AccountRequest extractAccountRequest(ResultSet rs) throws SQLException {
        AccountRequest request = new AccountRequest();
        request.setRequestId(rs.getInt("request_id"));
        request.setUserId(rs.getInt("user_id"));
        request.setAccountId(rs.getInt("account_id"));
        request.setRequestType(rs.getString("request_type"));
        request.setReason(rs.getString("reason"));
        request.setStatus(rs.getString("status"));
        request.setAdminRemarks(rs.getString("admin_remarks"));

        int adminId = rs.getInt("processed_by");
        if (rs.wasNull()) {
            request.setProcessedBy(null);
        } else {
            request.setProcessedBy(adminId);
        }

        request.setRequestedAt(rs.getTimestamp("requested_at"));
        request.setProcessedAt(rs.getTimestamp("processed_at"));
        request.setCustomerName(rs.getString("full_name"));
        request.setAccountNumber(rs.getString("account_number"));
        request.setAccountType(rs.getString("account_type"));
        return request;
    }

    private ClosureRequest extractClosureRequest(ResultSet rs) throws SQLException {
        ClosureRequest request = new ClosureRequest();
        request.setClosureId(rs.getInt("closure_id"));
        request.setUserId(rs.getInt("user_id"));
        request.setAccountId(rs.getInt("account_id"));
        request.setReason(rs.getString("reason"));
        request.setStatus(rs.getString("status"));
        request.setAdminRemarks(rs.getString("admin_remarks"));

        int adminId = rs.getInt("processed_by");
        if (rs.wasNull()) {
            request.setProcessedBy(null);
        } else {
            request.setProcessedBy(adminId);
        }

        request.setRequestedAt(rs.getTimestamp("requested_at"));
        request.setProcessedAt(rs.getTimestamp("processed_at"));
        request.setCustomerName(rs.getString("full_name"));
        request.setAccountNumber(rs.getString("account_number"));
        return request;
    }

    private List<AccountRequest> readAllAccountRequests(PreparedStatement ps) throws SQLException {
        List<AccountRequest> list = new ArrayList<AccountRequest>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractAccountRequest(rs));
            }
        }
        return list;
    }

    private List<ClosureRequest> readAllClosureRequests(PreparedStatement ps) throws SQLException {
        List<ClosureRequest> list = new ArrayList<ClosureRequest>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractClosureRequest(rs));
            }
        }
        return list;
    }

    // =====================================================================
    // PART A: ACCOUNT REQUESTS (OPEN / FREEZE / UNFREEZE)
    // =====================================================================

    // Saves a new request with status PENDING. Returns the new request_id (0 if failed).
    public int insertAccountRequest(AccountRequest request) throws SQLException {
        String sql = "INSERT INTO account_requests (user_id, account_id, request_type, reason) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, request.getUserId());
            ps.setInt(2, request.getAccountId());
            ps.setString(3, request.getRequestType());
            ps.setString(4, request.getReason());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    // true if a PENDING request of this type already exists for the account
    // (stops the customer from sending the same request again and again)
    public boolean hasPendingAccountRequest(int accountId, String requestType) throws SQLException {
        String sql = "SELECT COUNT(*) FROM account_requests "
                   + "WHERE account_id = ? AND request_type = ? AND status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, requestType);
            ps.setString(3, Constants.STATUS_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Returns null if not found
    public AccountRequest getAccountRequestById(int requestId) throws SQLException {
        String sql = SELECT_ACCOUNT_REQUEST + "WHERE r.request_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAccountRequest(rs);
                }
            }
        }
        return null;
    }

    // Requests of one customer (newest first)
    public List<AccountRequest> getAccountRequestsByUser(int userId) throws SQLException {
        String sql = SELECT_ACCOUNT_REQUEST + "WHERE r.user_id = ? ORDER BY r.request_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAllAccountRequests(ps);
        }
    }

    // Admin: all requests, PENDING first (ENUM order), then newest first
    public List<AccountRequest> getAllAccountRequests() throws SQLException {
        String sql = SELECT_ACCOUNT_REQUEST + "ORDER BY r.status, r.request_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readAllAccountRequests(ps);
        }
    }

    // Admin: approve or reject. Works only while the request is PENDING.
    // Returns false if it was already processed.
    public boolean processAccountRequest(int requestId, String newStatus, String adminRemarks, int adminId)
            throws SQLException {
        String sql = "UPDATE account_requests SET status = ?, admin_remarks = ?, "
                   + "processed_by = ?, processed_at = NOW() "
                   + "WHERE request_id = ? AND status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, adminRemarks);
            ps.setInt(3, adminId);
            ps.setInt(4, requestId);
            ps.setString(5, Constants.STATUS_PENDING);
            return ps.executeUpdate() > 0;
        }
    }

    // =====================================================================
    // PART B: ACCOUNT CLOSURE REQUESTS
    // =====================================================================

    // Saves a new closure request with status PENDING. Returns the new closure_id (0 if failed).
    public int insertClosureRequest(ClosureRequest request) throws SQLException {
        String sql = "INSERT INTO account_closure_requests (user_id, account_id, reason) "
                   + "VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, request.getUserId());
            ps.setInt(2, request.getAccountId());
            ps.setString(3, request.getReason());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    // true if a PENDING closure request already exists for the account
    public boolean hasPendingClosureRequest(int accountId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM account_closure_requests "
                   + "WHERE account_id = ? AND status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, Constants.STATUS_PENDING);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // Returns null if not found
    public ClosureRequest getClosureRequestById(int closureId) throws SQLException {
        String sql = SELECT_CLOSURE_REQUEST + "WHERE c.closure_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, closureId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractClosureRequest(rs);
                }
            }
        }
        return null;
    }

    // Closure requests of one customer (newest first)
    public List<ClosureRequest> getClosureRequestsByUser(int userId) throws SQLException {
        String sql = SELECT_CLOSURE_REQUEST + "WHERE c.user_id = ? ORDER BY c.closure_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return readAllClosureRequests(ps);
        }
    }

    // Admin: all closure requests, PENDING first
    public List<ClosureRequest> getAllClosureRequests() throws SQLException {
        String sql = SELECT_CLOSURE_REQUEST + "ORDER BY c.status, c.closure_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            return readAllClosureRequests(ps);
        }
    }

    // Admin: approve or reject. Works only while the request is PENDING.
    public boolean processClosureRequest(int closureId, String newStatus, String adminRemarks, int adminId)
            throws SQLException {
        String sql = "UPDATE account_closure_requests SET status = ?, admin_remarks = ?, "
                   + "processed_by = ?, processed_at = NOW() "
                   + "WHERE closure_id = ? AND status = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setString(2, adminRemarks);
            ps.setInt(3, adminId);
            ps.setInt(4, closureId);
            ps.setString(5, Constants.STATUS_PENDING);
            return ps.executeUpdate() > 0;
        }
    }
}
