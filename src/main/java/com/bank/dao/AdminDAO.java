package com.bank.dao;

import com.bank.model.Admin;
import com.bank.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * AdminDAO.java
 * Package: com.bank.dao
 * Works with table: admin
 *
 * SQL code for the admin login. Admins are stored in their own table,
 * so a customer can never log in as admin.
 */
public class AdminDAO {

    // Copies ONE row of the ResultSet into an Admin object
    private Admin extractAdmin(ResultSet rs) throws SQLException {
        Admin admin = new Admin();
        admin.setAdminId(rs.getInt("admin_id"));
        admin.setUsername(rs.getString("username"));
        admin.setFullName(rs.getString("full_name"));
        admin.setEmail(rs.getString("email"));
        try {
            admin.setRole(rs.getString("role"));
        } catch (SQLException ignore) {
            admin.setRole("ADMIN");
        }
        admin.setPasswordHash(rs.getString("password_hash"));
        admin.setLastLogin(rs.getTimestamp("last_login"));
        admin.setCreatedAt(rs.getTimestamp("created_at"));
        return admin;
    }

    // Used for admin/manager login by username OR email. Returns null if not found.
    public Admin getAdminByUsername(String username) throws SQLException {
        String sql = "SELECT admin_id, username, full_name, email, role, password_hash, "
                   + "last_login, created_at FROM admin WHERE username = ? OR email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAdmin(rs);
                }
            }
        }
        return null;
    }

    // Returns null if not found
    public Admin getAdminById(int adminId) throws SQLException {
        String sql = "SELECT admin_id, username, full_name, email, role, password_hash, "
                   + "last_login, created_at FROM admin WHERE admin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractAdmin(rs);
                }
            }
        }
        return null;
    }

    // Saves the time of the latest successful login
    public boolean updateLastLogin(int adminId) throws SQLException {
        String sql = "UPDATE admin SET last_login = NOW() WHERE admin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            return ps.executeUpdate() > 0;
        }
    }
}
