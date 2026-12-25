package com.bank.dao;

import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import com.bank.util.NumberGenerator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * UnityDAO.java
 * Clean parameterized JDBC data access for all Unity Bank extended modules:
 * branches, cards, card_transactions, kyc_records, fixed_deposits, documents,
 * notifications, complaints, legal_documents, and policies.
 * Returns camelCase Map rows for direct use in JSTL EL views.
 */
public class UnityDAO {

    private String toCamel(String col) {
        StringBuilder sb = new StringBuilder();
        boolean upper = false;
        for (int i = 0; i < col.length(); i++) {
            char c = col.charAt(i);
            if (c == '_') {
                upper = true;
            } else {
                sb.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return sb.toString();
    }

    private List<Map<String, Object>> queryList(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<String, Object>();
                    for (int c = 1; c <= cols; c++) {
                        row.put(toCamel(meta.getColumnLabel(c)), rs.getObject(c));
                    }
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private Map<String, Object> queryOne(String sql, Object... params) throws SQLException {
        List<Map<String, Object>> list = queryList(sql, params);
        return list.isEmpty() ? null : list.get(0);
    }

    private int executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate();
        }
    }

    // ================= BRANCHES =================
    public List<Map<String, Object>> getAllBranches() throws SQLException {
        return queryList("SELECT * FROM branches ORDER BY branch_code");
    }

    // ================= LEGAL & POLICIES =================
    public List<Map<String, Object>> getAllLegal() throws SQLException {
        return queryList("SELECT * FROM legal_documents ORDER BY ref_no");
    }

    public Map<String, Object> getLegalBySlug(String slug) throws SQLException {
        return queryOne("SELECT * FROM legal_documents WHERE slug = ?", slug);
    }

    public int updateLegal(int id, String title, String version, String content) throws SQLException {
        return executeUpdate(
                "UPDATE legal_documents SET title=?, version=?, updated_date=CURDATE(), content=? WHERE id=?",
                title, version, content, id);
    }

    public List<Map<String, Object>> getAllPolicies() throws SQLException {
        return queryList("SELECT * FROM policies ORDER BY ref_no");
    }

    public Map<String, Object> getPolicyBySlug(String slug) throws SQLException {
        return queryOne("SELECT * FROM policies WHERE slug = ?", slug);
    }

    public int updatePolicy(int id, String title, String version, String content) throws SQLException {
        return executeUpdate(
                "UPDATE policies SET title=?, version=?, updated_date=CURDATE(), content=? WHERE id=?",
                title, version, content, id);
    }

    // ================= CARDS =================
    public List<Map<String, Object>> getCardsByUser(int userId) throws SQLException {
        return queryList(
                "SELECT c.*, a.account_number FROM cards c JOIN accounts a ON c.account_id = a.account_id "
              + "WHERE c.user_id = ? ORDER BY c.card_id DESC", userId);
    }

    public List<Map<String, Object>> getCardTransactionsByUser(int userId) throws SQLException {
        return queryList(
                "SELECT ct.*, c.card_number_masked, c.card_type FROM card_transactions ct "
              + "JOIN cards c ON ct.card_id = c.card_id WHERE c.user_id = ? "
              + "ORDER BY ct.txn_date DESC, ct.card_txn_id DESC LIMIT 50", userId);
    }

    public List<Map<String, Object>> getAllCards(String status, int limit) throws SQLException {
        if (status != null && !status.isEmpty()) {
            return queryList(
                    "SELECT c.*, u.full_name AS customer_name, a.account_number FROM cards c "
                  + "JOIN users u ON c.user_id = u.user_id JOIN accounts a ON c.account_id = a.account_id "
                  + "WHERE c.status = ? ORDER BY c.card_id DESC LIMIT ?", status, limit);
        }
        return queryList(
                "SELECT c.*, u.full_name AS customer_name, a.account_number FROM cards c "
              + "JOIN users u ON c.user_id = u.user_id JOIN accounts a ON c.account_id = a.account_id "
              + "ORDER BY c.status, c.card_id DESC LIMIT ?", limit);
    }

    public int applyForCard(int userId, int accountId, String cardType, String network, String holderName)
            throws SQLException {
        String prefix = "VISA_DEMO".equals(network) ? "4532" : ("RUPAY_DEMO".equals(network) ? "6521" : "5201");
        String last4 = String.format("%04d", (int) (Math.random() * 9000) + 1000);
        String masked = prefix + "-XXXX-XXXX-" + last4;
        String ref = "UBC-" + (System.currentTimeMillis() % 100000000L);
        BigDecimal creditLimit = "CREDIT".equals(cardType) ? new BigDecimal("100000.00") : BigDecimal.ZERO;
        BigDecimal dailyLimit = "CREDIT".equals(cardType) ? new BigDecimal("50000.00") : new BigDecimal("25000.00");
        return executeUpdate(
                "INSERT INTO cards (card_ref, user_id, account_id, card_type, network, card_number_masked, "
              + "holder_name, expiry_mm_yy, credit_limit, daily_limit, status) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?, '12/30', ?, ?, 'PENDING')",
                ref, userId, accountId, cardType, network, masked, holderName, creditLimit, dailyLimit);
    }

    public int updateCardStatusForUser(int cardId, int userId, String status) throws SQLException {
        return executeUpdate("UPDATE cards SET status=? WHERE card_id=? AND user_id=? AND status IN ('ACTIVE','BLOCKED')",
                status, cardId, userId);
    }

    public int updateCardStatusAdmin(int cardId, String status) throws SQLException {
        return executeUpdate("UPDATE cards SET status=? WHERE card_id=?", status, cardId);
    }

    // ================= KYC =================
    public Map<String, Object> getKycByUser(int userId) throws SQLException {
        return queryOne("SELECT * FROM kyc_records WHERE user_id = ?", userId);
    }

    public int submitKyc(int userId, String docType, String docRefDemo) throws SQLException {
        return executeUpdate(
                "INSERT INTO kyc_records (user_id, doc_type, doc_ref_demo, status, remarks, submitted_at) "
              + "VALUES (?, ?, ?, 'PENDING', 'Submitted by customer for demo review', NOW()) "
              + "ON DUPLICATE KEY UPDATE doc_type=VALUES(doc_type), doc_ref_demo=VALUES(doc_ref_demo), "
              + "status='PENDING', remarks='Resubmitted for demo review', submitted_at=NOW(), reviewed_at=NULL",
                userId, docType, docRefDemo);
    }

    public List<Map<String, Object>> getAllKyc(String status, String keyword, int limit) throws SQLException {
        String base = "SELECT k.*, u.full_name, u.email, u.customer_code FROM kyc_records k "
                    + "JOIN users u ON k.user_id = u.user_id WHERE 1=1 ";
        List<Object> params = new ArrayList<Object>();
        if (status != null && !status.isEmpty()) {
            base += "AND k.status = ? ";
            params.add(status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            base += "AND (u.full_name LIKE ? OR u.email LIKE ? OR k.doc_ref_demo LIKE ?) ";
            String p = "%" + keyword + "%";
            params.add(p);
            params.add(p);
            params.add(p);
        }
        base += "ORDER BY FIELD(k.status,'PENDING','UNDER_REVIEW','REJECTED','VERIFIED'), k.kyc_id DESC LIMIT ?";
        params.add(limit);
        return queryList(base, params.toArray());
    }

    public int updateKycStatus(int kycId, String status, String remarks, int adminId) throws SQLException {
        return executeUpdate(
                "UPDATE kyc_records SET status=?, remarks=?, reviewed_by=?, reviewed_at=NOW() WHERE kyc_id=?",
                status, remarks, adminId, kycId);
    }

    // ================= FIXED & RECURRING DEPOSITS =================
    public List<Map<String, Object>> getDepositsByUser(int userId) throws SQLException {
        return queryList(
                "SELECT d.*, a.account_number FROM fixed_deposits d JOIN accounts a ON d.account_id = a.account_id "
              + "WHERE d.user_id = ? ORDER BY d.deposit_id DESC", userId);
    }

    public List<Map<String, Object>> getAllDeposits(int limit) throws SQLException {
        return queryList(
                "SELECT d.*, u.full_name AS customer_name, a.account_number FROM fixed_deposits d "
              + "JOIN users u ON d.user_id = u.user_id JOIN accounts a ON d.account_id = a.account_id "
              + "ORDER BY d.deposit_id DESC LIMIT ?", limit);
    }

    public String openDepositAtomic(int userId, int accountId, String depositType,
                                    BigDecimal amount, int tenureMonths) throws BankException, SQLException {
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO txnDAO = new TransactionDAO();
        BigDecimal rate = "FD".equals(depositType) ? Constants.FD_INTEREST_RATE : Constants.RD_INTEREST_RATE;
        BigDecimal debitNow = amount;
        BigDecimal principal;
        BigDecimal monthlyAmt;
        BigDecimal maturity;

        if ("FD".equals(depositType)) {
            principal = amount;
            monthlyAmt = BigDecimal.ZERO.setScale(2);
            BigDecimal interest = principal.multiply(rate)
                    .multiply(BigDecimal.valueOf(tenureMonths))
                    .divide(new BigDecimal("1200"), 2, RoundingMode.HALF_UP);
            maturity = principal.add(interest);
        } else {
            monthlyAmt = amount;
            principal = amount.multiply(BigDecimal.valueOf(tenureMonths));
            BigDecimal interest = principal.multiply(rate)
                    .multiply(BigDecimal.valueOf(tenureMonths + 1))
                    .divide(new BigDecimal("2400"), 2, RoundingMode.HALF_UP);
            maturity = principal.add(interest);
        }

        String depNum = "UBFD-" + (System.currentTimeMillis() % 100000000L);
        String ref = NumberGenerator.generateTransactionReference();
        Connection con = null;
        boolean ok = false;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            com.bank.model.Account acc = accountDAO.getAccountByIdForUpdate(con, accountId);
            if (acc == null || acc.getUserId() != userId) {
                throw new BankException("Selected account not found.");
            }
            if (!Constants.ACCOUNT_ACTIVE.equals(acc.getStatus())) {
                throw new BankException("Account must be active to open a deposit.");
            }
            if (acc.getBalance().compareTo(debitNow) < 0) {
                throw new BankException("Insufficient account balance.");
            }
            if (!accountDAO.deductBalance(con, accountId, debitNow)) {
                throw new BankException("Insufficient account balance.");
            }
            BigDecimal balAfter = accountDAO.getBalance(con, accountId);

            com.bank.model.Transaction txn = new com.bank.model.Transaction();
            txn.setReferenceNumber(ref);
            txn.setAccountId(accountId);
            txn.setTransactionType(Constants.TXN_WITHDRAWAL);
            txn.setAmount(debitNow);
            txn.setBalanceAfter(balAfter);
            txn.setDescription("DEMO " + depositType + " opening (" + depNum + ")");
            txnDAO.insertTransaction(con, txn);

            LocalDate today = LocalDate.now();
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO fixed_deposits (deposit_number, user_id, account_id, deposit_type, "
                  + "principal, monthly_amount, interest_rate, tenure_months, maturity_amount, status, opened_at, maturity_date) "
                  + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE', ?, ?)")) {
                ps.setString(1, depNum);
                ps.setInt(2, userId);
                ps.setInt(3, accountId);
                ps.setString(4, depositType);
                ps.setBigDecimal(5, principal);
                ps.setBigDecimal(6, monthlyAmt);
                ps.setBigDecimal(7, rate);
                ps.setInt(8, tenureMonths);
                ps.setBigDecimal(9, maturity);
                ps.setDate(10, Date.valueOf(today));
                ps.setDate(11, Date.valueOf(today.plusMonths(tenureMonths)));
                ps.executeUpdate();
            }

            // Record FD certificate in documents table
            try (PreparedStatement dp = con.prepareStatement(
                    "INSERT INTO documents (doc_code, user_id, account_id, doc_type, title, status, remarks) "
                  + "VALUES (?, ?, ?, 'FD_CERTIFICATE', ?, 'ISSUED', 'Auto-issued DEMO deposit certificate')")) {
                dp.setString(1, "UBDOC-FD-" + (System.currentTimeMillis() % 1000000L));
                dp.setInt(2, userId);
                dp.setInt(3, accountId);
                dp.setString(4, depositType + " Certificate " + depNum + " (DEMO)");
                dp.executeUpdate();
            }

            con.commit();
            ok = true;
            return depNum;
        } finally {
            if (!ok) {
                DBConnection.rollbackQuietly(con);
            }
            DBConnection.closeQuietly(con);
        }
    }

    public int markDepositStatus(int depositId, String status) throws SQLException {
        return executeUpdate("UPDATE fixed_deposits SET status=? WHERE deposit_id=?", status, depositId);
    }

    // ================= DOCUMENTS =================
    public List<Map<String, Object>> getDocumentsByUser(int userId) throws SQLException {
        return queryList("SELECT * FROM documents WHERE user_id = ? ORDER BY document_id DESC", userId);
    }

    public Map<String, Object> getDocumentByIdAndUser(int docId, int userId) throws SQLException {
        return queryOne("SELECT * FROM documents WHERE document_id = ? AND user_id = ?", docId, userId);
    }

    public List<Map<String, Object>> getAllDocuments(int limit) throws SQLException {
        return queryList(
                "SELECT d.*, u.full_name AS customer_name, u.customer_code FROM documents d "
              + "JOIN users u ON d.user_id = u.user_id ORDER BY d.document_id DESC LIMIT ?", limit);
    }

    public int createDocument(int userId, Integer accountId, String docType, String title) throws SQLException {
        String code = "UBDOC-" + (System.currentTimeMillis() % 100000000L);
        return executeUpdate(
                "INSERT INTO documents (doc_code, user_id, account_id, doc_type, title, status, remarks) "
              + "VALUES (?, ?, ?, ?, ?, 'ISSUED', 'Customer generated DEMO document')",
                code, userId, accountId, docType, title);
    }

    public int updateDocumentStatus(int docId, String status, String remarks) throws SQLException {
        return executeUpdate("UPDATE documents SET status=?, remarks=? WHERE document_id=?",
                status, remarks, docId);
    }

    // ================= NOTIFICATIONS =================
    public List<Map<String, Object>> getNotificationsForUser(int userId) throws SQLException {
        return queryList(
                "SELECT * FROM notifications WHERE user_id = ? OR user_id IS NULL "
              + "ORDER BY created_at DESC, notification_id DESC LIMIT 50", userId);
    }

    public List<Map<String, Object>> getAllNotifications() throws SQLException {
        return queryList(
                "SELECT n.*, u.full_name AS recipient_name FROM notifications n "
              + "LEFT JOIN users u ON n.user_id = u.user_id ORDER BY n.notification_id DESC LIMIT 50");
    }

    public int markNotificationRead(int notificationId, int userId) throws SQLException {
        return executeUpdate(
                "UPDATE notifications SET is_read=TRUE WHERE notification_id=? AND user_id=?",
                notificationId, userId);
    }

    public int markAllRead(int userId) throws SQLException {
        return executeUpdate("UPDATE notifications SET is_read=TRUE WHERE user_id=?", userId);
    }

    public int createNotification(Integer userId, String title, String message, String category)
            throws SQLException {
        return executeUpdate(
                "INSERT INTO notifications (user_id, title, message, category, is_read) VALUES (?, ?, ?, ?, FALSE)",
                userId, title, message, category);
    }

    // ================= COMPLAINTS =================
    public List<Map<String, Object>> getComplaintsByUser(int userId) throws SQLException {
        return queryList("SELECT * FROM complaints WHERE user_id = ? ORDER BY complaint_id DESC", userId);
    }

    public List<Map<String, Object>> getAllComplaints(String status, int limit) throws SQLException {
        if (status != null && !status.isEmpty()) {
            return queryList(
                    "SELECT c.*, u.full_name AS customer_name, u.customer_code FROM complaints c "
                  + "JOIN users u ON c.user_id = u.user_id WHERE c.status = ? "
                  + "ORDER BY c.complaint_id DESC LIMIT ?", status, limit);
        }
        return queryList(
                "SELECT c.*, u.full_name AS customer_name, u.customer_code FROM complaints c "
              + "JOIN users u ON c.user_id = u.user_id "
              + "ORDER BY FIELD(c.status,'OPEN','IN_PROGRESS','RESOLVED','CLOSED'), c.complaint_id DESC LIMIT ?",
                limit);
    }

    public String createComplaint(int userId, String category, String subject, String description)
            throws SQLException {
        String ticket = "UBT-" + (System.currentTimeMillis() % 10000000L);
        executeUpdate(
                "INSERT INTO complaints (ticket_no, user_id, category, subject, description, status) "
              + "VALUES (?, ?, ?, ?, ?, 'OPEN')",
                ticket, userId, category, subject, description);
        return ticket;
    }

    public int updateComplaint(int complaintId, String status, String response) throws SQLException {
        return executeUpdate(
                "UPDATE complaints SET status=?, admin_response=? WHERE complaint_id=?",
                status, response, complaintId);
    }
}
