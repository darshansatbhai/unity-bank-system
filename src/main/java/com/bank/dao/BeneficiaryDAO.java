package com.bank.dao;

import com.bank.model.Beneficiary;
import com.bank.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * BeneficiaryDAO.java
 * Package: com.bank.dao
 * Works with table: beneficiaries
 *
 * A beneficiary is a saved payee (name + account number) of a customer.
 * Every method that changes or reads ONE beneficiary also checks user_id,
 * so a customer can never touch another customer's beneficiary.
 */
public class BeneficiaryDAO {

    private static final String BENEFICIARY_COLUMNS =
            "beneficiary_id, user_id, beneficiary_name, beneficiary_account_number, nickname, added_at";

    // Copies ONE row of the ResultSet into a Beneficiary object
    private Beneficiary extractBeneficiary(ResultSet rs) throws SQLException {
        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setBeneficiaryId(rs.getInt("beneficiary_id"));
        beneficiary.setUserId(rs.getInt("user_id"));
        beneficiary.setBeneficiaryName(rs.getString("beneficiary_name"));
        beneficiary.setBeneficiaryAccountNumber(rs.getString("beneficiary_account_number"));
        beneficiary.setNickname(rs.getString("nickname"));
        beneficiary.setAddedAt(rs.getTimestamp("added_at"));
        return beneficiary;
    }

    // Saves a new beneficiary. Returns the new beneficiary_id (0 if failed).
    public int insertBeneficiary(Beneficiary beneficiary) throws SQLException {
        String sql = "INSERT INTO beneficiaries (user_id, beneficiary_name, "
                   + "beneficiary_account_number, nickname) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, beneficiary.getUserId());
            ps.setString(2, beneficiary.getBeneficiaryName());
            ps.setString(3, beneficiary.getBeneficiaryAccountNumber());
            ps.setString(4, beneficiary.getNickname());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    // true if this customer has already saved this account number
    public boolean beneficiaryExists(int userId, String accountNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM beneficiaries "
                   + "WHERE user_id = ? AND beneficiary_account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // All beneficiaries of one customer (newest first)
    public List<Beneficiary> getBeneficiariesByUser(int userId) throws SQLException {
        List<Beneficiary> list = new ArrayList<Beneficiary>();
        String sql = "SELECT " + BENEFICIARY_COLUMNS + " FROM beneficiaries "
                   + "WHERE user_id = ? ORDER BY beneficiary_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractBeneficiary(rs));
                }
            }
        }
        return list;
    }

    // One beneficiary, only if it belongs to this customer. Otherwise null.
    public Beneficiary getBeneficiaryByIdAndUser(int beneficiaryId, int userId) throws SQLException {
        String sql = "SELECT " + BENEFICIARY_COLUMNS + " FROM beneficiaries "
                   + "WHERE beneficiary_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, beneficiaryId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractBeneficiary(rs);
                }
            }
        }
        return null;
    }

    // Deletes a beneficiary. user_id in WHERE = ownership check.
    // Returns false if nothing was deleted (wrong id or not the owner).
    public boolean deleteBeneficiary(int beneficiaryId, int userId) throws SQLException {
        String sql = "DELETE FROM beneficiaries WHERE beneficiary_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, beneficiaryId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
