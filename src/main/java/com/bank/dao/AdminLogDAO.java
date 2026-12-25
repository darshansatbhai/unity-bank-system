package com.bank.dao;

import com.bank.model.AdminLog;
import com.bank.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * AdminLogDAO.java
 * Package: com.bank.dao
 * Works with tables: admin_activity_logs (and admin, to read the username)
 *
 * Audit trail: every important admin action (approve loan, block account ...)
 * is written here by the Admin Service, and shown on the "Admin Activity Logs" page.
 */
public class AdminLogDAO {

    // Writes one log entry. Example: insertLog(1, "APPROVE_LOAN", "Approved loan 5", "127.0.0.1")
    public boolean insertLog(int adminId, String action, String details, String ipAddress)
            throws SQLException {
        String sql = "INSERT INTO admin_activity_logs (admin_id, action, details, ip_address) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.setString(4, ipAddress);
            return ps.executeUpdate() > 0;
        }
    }

    // Latest log entries first. "limit" decides how many rows to show (for example 100).
    public List<AdminLog> getAllLogs(int limit) throws SQLException {
        List<AdminLog> list = new ArrayList<AdminLog>();
        String sql = "SELECT l.log_id, l.admin_id, l.action, l.details, l.ip_address, "
                   + "l.created_at, ad.username "
                   + "FROM admin_activity_logs l "
                   + "JOIN admin ad ON l.admin_id = ad.admin_id "
                   + "ORDER BY l.created_at DESC, l.log_id DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AdminLog log = new AdminLog();
                    log.setLogId(rs.getInt("log_id"));
                    log.setAdminId(rs.getInt("admin_id"));
                    log.setAction(rs.getString("action"));
                    log.setDetails(rs.getString("details"));
                    log.setIpAddress(rs.getString("ip_address"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    log.setAdminUsername(rs.getString("username"));
                    list.add(log);
                }
            }
        }
        return list;
    }
}
