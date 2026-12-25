package com.bank.dao;

import com.bank.model.User;
import com.bank.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * UserDAO.java
 * Package: com.bank.dao
 * Works with tables: users, password_reset_tokens
 *
 * DAO = Data Access Object. Only this class talks to the users table.
 * It contains ONLY SQL code. Business rules (validation, hashing, etc.)
 * are written in the Service classes.
 * Every method throws SQLException; the Service/Servlet handles it.
 */
public class UserDAO {

    // Columns of the users table (same order as database.sql)
    private static final String USER_COLUMNS =
            "user_id, customer_code, full_name, email, mobile, password_hash, transaction_pin_hash, "
          + "address, date_of_birth, status, created_at, updated_at";

    // Copies ONE row of the ResultSet into a User object
    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setCustomerCode(rs.getString("customer_code"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setMobile(rs.getString("mobile"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setTransactionPinHash(rs.getString("transaction_pin_hash"));
        user.setAddress(rs.getString("address"));
        user.setDateOfBirth(rs.getDate("date_of_birth"));
        user.setStatus(rs.getString("status"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }

    // ================= REGISTRATION =================

    // Saves a new customer. Password and PIN must already be hashed.
    // Returns the new user_id (0 if something went wrong).
    public int insertUser(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, mobile, password_hash, "
                   + "transaction_pin_hash, address, date_of_birth) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getMobile());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getTransactionPinHash());
            ps.setString(6, user.getAddress());
            ps.setDate(7, user.getDateOfBirth());
            ps.executeUpdate();

            // get the auto-generated user_id and backfill demo customer code
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    try (PreparedStatement up = con.prepareStatement(
                            "UPDATE users SET customer_code = CONCAT('CUS', 100000 + ?) WHERE user_id = ?")) {
                        up.setInt(1, newId);
                        up.setInt(2, newId);
                        up.executeUpdate();
                    }
                    return newId;
                }
            }
        }
        return 0;
    }

    // true if this email is already registered
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // true if this mobile is already registered
    public boolean mobileExists(String mobile) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE mobile = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mobile);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // true if ANOTHER customer already uses this mobile (used while changing mobile)
    public boolean mobileExistsForOtherUser(String mobile, int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE mobile = ? AND user_id <> ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mobile);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ================= FIND CUSTOMER =================

    // Used for login and forgot password. Returns null if not found.
    public User getUserByEmail(String email) throws SQLException {
        String sql = "SELECT " + USER_COLUMNS + " FROM users WHERE email = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractUser(rs);
                }
            }
        }
        return null;
    }

    // Returns null if not found
    public User getUserById(int userId) throws SQLException {
        String sql = "SELECT " + USER_COLUMNS + " FROM users WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractUser(rs);
                }
            }
        }
        return null;
    }

    // ================= PROFILE UPDATE =================

    // Update name and address
    public boolean updateProfile(int userId, String fullName, String address) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, address = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, address);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // Change only the mobile number
    public boolean updateMobile(int userId, String mobile) throws SQLException {
        String sql = "UPDATE users SET mobile = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, mobile);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // Change only the address
    public boolean updateAddress(int userId, String address) throws SQLException {
        String sql = "UPDATE users SET address = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, address);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================= PASSWORD AND PIN =================

    // Saves a NEW password hash (change password / reset password)
    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPasswordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // Saves a NEW transaction PIN hash
    public boolean updateTransactionPin(int userId, String newPinHash) throws SQLException {
        String sql = "UPDATE users SET transaction_pin_hash = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newPinHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================= ADMIN SIDE =================

    // All customers, newest first
    public List<User> getAllUsers() throws SQLException {
        List<User> list = new ArrayList<User>();
        String sql = "SELECT " + USER_COLUMNS + " FROM users ORDER BY user_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(extractUser(rs));
            }
        }
        return list;
    }

    // Search by name, email or mobile
    public List<User> searchUsers(String keyword) throws SQLException {
        List<User> list = new ArrayList<User>();
        String sql = "SELECT " + USER_COLUMNS + " FROM users "
                   + "WHERE full_name LIKE ? OR email LIKE ? OR mobile LIKE ? "
                   + "ORDER BY user_id DESC";
        String pattern = "%" + keyword + "%";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractUser(rs));
                }
            }
        }
        return list;
    }

    // Set status ACTIVE or BLOCKED (see Constants.USER_ACTIVE / USER_BLOCKED)
    public boolean updateUserStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    // ================= PASSWORD RESET TOKENS =================
    // Expiry time is calculated by MySQL itself (NOW() + minutes), so we never
    // face time-zone differences between Java and MySQL.

    // Cancels all old unused tokens of this customer
    public void invalidateOldTokens(int userId) throws SQLException {
        String sql = "UPDATE password_reset_tokens SET is_used = TRUE "
                   + "WHERE user_id = ? AND is_used = FALSE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }

    // Saves a new token that expires after validMinutes
    public boolean saveResetToken(int userId, String token, int validMinutes) throws SQLException {
        String sql = "INSERT INTO password_reset_tokens (user_id, token, expires_at) "
                   + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL ? MINUTE))";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, token);
            ps.setInt(3, validMinutes);
            return ps.executeUpdate() > 0;
        }
    }

    // Returns the user_id of a token that is NOT used and NOT expired.
    // Returns 0 if the token is wrong, used or expired.
    public int getUserIdByValidToken(String token) throws SQLException {
        String sql = "SELECT user_id FROM password_reset_tokens "
                   + "WHERE token = ? AND is_used = FALSE AND expires_at > NOW()";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }
        return 0;
    }

    // After the password is reset, the token can never be used again
    public boolean markTokenUsed(String token) throws SQLException {
        String sql = "UPDATE password_reset_tokens SET is_used = TRUE WHERE token = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, token);
            return ps.executeUpdate() > 0;
        }
    }
}
