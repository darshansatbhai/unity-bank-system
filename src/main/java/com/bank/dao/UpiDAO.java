package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.DBConnection;
import com.bank.util.NumberGenerator;
import com.bank.util.PasswordUtil;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * UpiDAO.java
 * Full simulated UPI & Bill Pay data access layer with:
 * - @unity VPA handle management & live lookup (customer + merchant/biller)
 * - Atomic P2P / Merchant / Bill payments protected by DB-backed Idempotency Keys
 * - UPI Collect (Request Money) creation, approval (atomic debit+credit), and decline
 */
public class UpiDAO {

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

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }

    public Map<String, Object> getPrimaryHandleByUser(int userId) throws SQLException {
        return queryOne(
                "SELECT h.*, a.account_number, a.account_type, a.balance FROM upi_handles h "
              + "JOIN accounts a ON h.account_id = a.account_id "
              + "WHERE h.user_id = ? AND h.status = 'ACTIVE' "
              + "ORDER BY (a.status = 'ACTIVE') DESC, h.is_primary DESC, h.upi_handle_id ASC LIMIT 1", userId);
    }

    /**
     * Ensures a customer with an ACTIVE account always has an ACTIVE primary @unity UPI handle.
     * Re-points an inactive-account primary handle if needed, or creates a new unique handle.
     */
    public Map<String, Object> ensureHandleForUser(int userId, int activeAccountId, String fullName)
            throws SQLException {
        Map<String, Object> existing = queryOne(
                "SELECT h.upi_handle_id, h.account_id, a.status AS acct_status "
              + "FROM upi_handles h JOIN accounts a ON h.account_id = a.account_id "
              + "WHERE h.user_id = ? AND h.is_primary = TRUE LIMIT 1", userId);
        if (existing != null) {
            if (!"ACTIVE".equals(existing.get("acctStatus")) && activeAccountId > 0) {
                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(
                             "UPDATE upi_handles SET account_id = ?, status = 'ACTIVE' WHERE upi_handle_id = ?")) {
                    ps.setInt(1, activeAccountId);
                    ps.setInt(2, ((Number) existing.get("upiHandleId")).intValue());
                    ps.executeUpdate();
                }
            }
            return getPrimaryHandleByUser(userId);
        }

        if (activeAccountId <= 0) {
            return null;
        }
        String raw = (fullName == null ? "user" : fullName).trim().toLowerCase();
        String first = raw.split("\\s+")[0].replaceAll("[^a-z0-9]", "");
        if (first.length() < 2) {
            first = "user";
        } else if (first.length() > 16) {
            first = first.substring(0, 16);
        }
        String displayName = (fullName == null || fullName.trim().isEmpty()) ? "Unity Customer" : fullName.trim();
        String[] candidates = new String[] {
            first + "@unity",
            first + userId + "@unity",
            "u" + userId + "@unity"
        };
        try (Connection con = DBConnection.getConnection()) {
            for (String candidate : candidates) {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO upi_handles (upi_id, user_id, account_id, display_name, is_primary, status) "
                      + "VALUES (?, ?, ?, ?, TRUE, 'ACTIVE')")) {
                    ps.setString(1, candidate);
                    ps.setInt(2, userId);
                    ps.setInt(3, activeAccountId);
                    ps.setString(4, displayName);
                    ps.executeUpdate();
                    break;
                } catch (SQLException dup) {
                    if (dup.getErrorCode() != 1062 && !"23000".equals(dup.getSQLState())) {
                        throw dup;
                    }
                }
            }
        }
        return getPrimaryHandleByUser(userId);
    }

    public Map<String, Object> lookupVpa(String upiId) throws SQLException {
        if (upiId == null) {
            return null;
        }
        String norm = upiId.trim().toLowerCase();
        Map<String, Object> cust = queryOne(
                "SELECT h.upi_id, h.display_name, h.user_id, h.account_id, a.account_number, 'CUSTOMER' AS kind "
              + "FROM upi_handles h JOIN accounts a ON h.account_id = a.account_id "
              + "WHERE h.upi_id = ? AND h.status = 'ACTIVE' AND a.status = 'ACTIVE'", norm);
        if (cust != null) {
            return cust;
        }
        return queryOne(
                "SELECT upi_id, biller_name AS display_name, category AS kind, biller_code, default_amt "
              + "FROM billers WHERE upi_id = ?", norm);
    }

    public List<Map<String, Object>> getAllBillers() throws SQLException {
        return queryList("SELECT * FROM billers ORDER BY FIELD(category,'MERCHANT','ELECTRICITY','MOBILE','BROADBAND','WATER','DTH'), biller_name");
    }

    public List<Map<String, Object>> getIncomingRequests(int userId) throws SQLException {
        return queryList(
                "SELECT r.*, u.full_name AS requester_name FROM upi_requests r "
              + "JOIN users u ON r.requester_user_id = u.user_id "
              + "WHERE r.payer_user_id = ? ORDER BY FIELD(r.status,'PENDING','PAID','DECLINED','EXPIRED'), r.request_id DESC LIMIT 30",
                userId);
    }

    public List<Map<String, Object>> getOutgoingRequests(int userId) throws SQLException {
        return queryList(
                "SELECT r.*, u.full_name AS payer_name FROM upi_requests r "
              + "JOIN users u ON r.payer_user_id = u.user_id "
              + "WHERE r.requester_user_id = ? ORDER BY r.request_id DESC LIMIT 30",
                userId);
    }

    public List<Map<String, Object>> getQuickContacts(int userId) throws SQLException {
        return queryList(
                "SELECT h.upi_id, h.display_name FROM upi_handles h "
              + "JOIN accounts a ON h.account_id = a.account_id "
              + "WHERE h.user_id <> ? AND h.is_primary = TRUE AND a.status = 'ACTIVE' "
              + "ORDER BY h.user_id ASC LIMIT 12", userId);
    }

    public List<Map<String, Object>> getRecentUpiTxns(int userId) throws SQLException {
        return queryList(
                "SELECT t.reference_number, t.transaction_type, t.amount, t.balance_after, t.description, "
              + "t.transaction_date, a.account_number FROM transactions t "
              + "JOIN accounts a ON t.account_id = a.account_id "
              + "WHERE a.user_id = ? AND (t.reference_number LIKE 'UPI%' OR t.description LIKE 'UPI%' OR t.description LIKE 'QR%' OR t.description LIKE 'Collect%') "
              + "ORDER BY t.transaction_date DESC, t.transaction_id DESC LIMIT 30", userId);
    }

    public Map<String, Object> getTxnReceiptInfo(int userId, String ref) throws SQLException {
        return queryOne(
                "SELECT t.reference_number, t.transaction_type, t.amount, t.balance_after, t.description, "
              + "t.transaction_date, a.account_number FROM transactions t "
              + "JOIN accounts a ON t.account_id = a.account_id "
              + "WHERE a.user_id = ? AND t.reference_number = ? ORDER BY t.transaction_id ASC LIMIT 1",
                userId, ref);
    }

    // Atomic Split Bill: creates individual collect requests for multiple friends under one SPL-... tag
    public int createSplitBillRequests(int requesterUserId, String title,
                                       List<String> payerUpis, List<BigDecimal> shares)
            throws BankException, SQLException {
        Map<String, Object> myHandle = getPrimaryHandleByUser(requesterUserId);
        if (myHandle == null) {
            throw new BankException("You need an active UPI handle to split a bill.");
        }
        if (payerUpis == null || payerUpis.isEmpty() || payerUpis.size() != shares.size()) {
            throw new BankException("Select at least one friend to split the bill with.");
        }
        String reqUpi = String.valueOf(myHandle.get("upiId"));
        String cleanTitle = (title == null || title.trim().isEmpty()) ? "Split bill" : title.trim();
        if (cleanTitle.length() > 70) {
            cleanTitle = cleanTitle.substring(0, 70);
        }
        String splitTag = "SPL" + (System.currentTimeMillis() % 10000000L);
        int created = 0;

        Connection con = null;
        boolean ok = false;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            for (int i = 0; i < payerUpis.size(); i++) {
                String pUpi = payerUpis.get(i).trim().toLowerCase();
                BigDecimal share = shares.get(i);
                if (share == null || share.compareTo(BigDecimal.ONE) < 0) {
                    throw new BankException("Each split share must be at least Rs. 1.00.");
                }
                Map<String, Object> payer = lookupVpa(pUpi);
                if (payer == null || !"CUSTOMER".equals(payer.get("kind"))) {
                    throw new BankException("Friend UPI ID '" + pUpi + "' not found.");
                }
                int payerUserId = ((Number) payer.get("userId")).intValue();
                if (payerUserId == requesterUserId) {
                    continue;
                }
                String reqRef = splitTag + "-" + (i + 1);
                String note = "Split [" + splitTag + "]: " + cleanTitle;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO upi_requests (request_ref, requester_user_id, requester_upi, payer_user_id, payer_upi, amount, note, status) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')")) {
                    ps.setString(1, reqRef);
                    ps.setInt(2, requesterUserId);
                    ps.setString(3, reqUpi);
                    ps.setInt(4, payerUserId);
                    ps.setString(5, pUpi);
                    ps.setBigDecimal(6, share);
                    ps.setString(7, note);
                    ps.executeUpdate();
                }
                created++;
            }
            if (created == 0) {
                throw new BankException("Select at least one other Unity Bank user to split with.");
            }
            con.commit();
            ok = true;
            return created;
        } finally {
            if (!ok) {
                DBConnection.rollbackQuietly(con);
            }
            DBConnection.closeQuietly(con);
        }
    }

    // Atomic UPI / QR / Bill Pay with DB-backed Idempotency Key (Practice #27)
    public String payByUpiAtomic(int userId, int fromAccountId, String toUpiId,
                                 BigDecimal amount, String pin, String note,
                                 String idempotencyKey) throws BankException, SQLException {
        if (toUpiId == null || !toUpiId.trim().toLowerCase().matches("^[a-z0-9._-]{2,40}@[a-z]{2,20}$")) {
            throw new BankException("Enter a valid UPI ID (e.g. priya@unity or roastcafe@unity).");
        }
        String normVpa = toUpiId.trim().toLowerCase();
        String cleanNote = (note == null ? "" : note.trim());
        if (cleanNote.length() > 100) {
            cleanNote = cleanNote.substring(0, 100);
        }

        // Verify PIN first (non-mutating)
        UserDAO userDAO = new UserDAO();
        User user = userDAO.getUserById(userId);
        if (user == null || Constants.USER_BLOCKED.equals(user.getStatus())) {
            throw new BankException("Customer profile is unavailable or blocked.");
        }
        if (pin == null || !PasswordUtil.checkPin(pin, user.getTransactionPinHash())) {
            throw new BankException("Incorrect 4-digit UPI / transaction PIN.");
        }

        String payloadHash = sha256(userId + "|" + fromAccountId + "|" + normVpa + "|" + amount.toPlainString() + "|" + cleanNote);
        String idemKey = (idempotencyKey == null || idempotencyKey.trim().isEmpty())
                ? NumberGenerator.generateTransactionReference()
                : idempotencyKey.trim();

        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO txnDAO = new TransactionDAO();
        Connection con = null;
        boolean committed = false;

        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Idempotency check (Practice #27)
            try (PreparedStatement ip = con.prepareStatement(
                    "SELECT payload_hash, status, result_ref FROM idempotency_keys WHERE idempotency_key = ? FOR UPDATE")) {
                ip.setString(1, idemKey);
                try (ResultSet rs = ip.executeQuery()) {
                    if (rs.next()) {
                        String existingHash = rs.getString("payload_hash");
                        if (!existingHash.equals(payloadHash)) {
                            throw new BankException("Idempotency key reused with a different payment payload.");
                        }
                        if ("COMPLETED".equals(rs.getString("status"))) {
                            throw new BankException("Duplicate payment prevented — already completed (Ref: "
                                    + rs.getString("result_ref") + ").");
                        }
                    }
                }
            }

            Map<String, Object> target = lookupVpa(normVpa);
            if (target == null) {
                throw new BankException("UPI ID '" + normVpa + "' not found or inactive.");
            }
            boolean isCustomer = "CUSTOMER".equals(target.get("kind"));

            Account sender;
            Account receiver = null;
            if (isCustomer) {
                int receiverAcctId = ((Number) target.get("accountId")).intValue();
                if (receiverAcctId == fromAccountId) {
                    throw new BankException("You cannot pay the same account.");
                }
                int first = Math.min(fromAccountId, receiverAcctId);
                int second = Math.max(fromAccountId, receiverAcctId);
                Account a1 = accountDAO.getAccountByIdForUpdate(con, first);
                Account a2 = accountDAO.getAccountByIdForUpdate(con, second);
                sender = (first == fromAccountId) ? a1 : a2;
                receiver = (first == fromAccountId) ? a2 : a1;
                if (receiver == null || !Constants.ACCOUNT_ACTIVE.equals(receiver.getStatus())) {
                    throw new BankException("Recipient account is not active.");
                }
            } else {
                sender = accountDAO.getAccountByIdForUpdate(con, fromAccountId);
            }

            if (sender == null || sender.getUserId() != userId) {
                throw new BankException("Selected funding account not found.");
            }
            if (!Constants.ACCOUNT_ACTIVE.equals(sender.getStatus())) {
                throw new BankException("Your selected account is not active.");
            }
            if (sender.getBalance().compareTo(amount) < 0) {
                throw new BankException("Insufficient account balance for this UPI payment.");
            }

            if (!accountDAO.deductBalance(con, fromAccountId, amount)) {
                throw new BankException("Insufficient balance.");
            }
            BigDecimal senderAfter = accountDAO.getBalance(con, fromAccountId);
            String ref = "UPI" + NumberGenerator.generateTransactionReference().substring(3);
            String displayName = String.valueOf(target.get("displayName"));

            if (isCustomer) {
                accountDAO.addBalance(con, receiver.getAccountId(), amount);
                BigDecimal receiverAfter = accountDAO.getBalance(con, receiver.getAccountId());

                Transaction debit = new Transaction();
                debit.setReferenceNumber(ref);
                debit.setAccountId(sender.getAccountId());
                debit.setRelatedAccountId(receiver.getAccountId());
                debit.setTransactionType(Constants.TXN_TRANSFER_DEBIT);
                debit.setAmount(amount);
                debit.setBalanceAfter(senderAfter);
                debit.setDescription("UPI to " + normVpa + (cleanNote.isEmpty() ? "" : " — " + cleanNote));
                txnDAO.insertTransaction(con, debit);

                Transaction credit = new Transaction();
                credit.setReferenceNumber(ref);
                credit.setAccountId(receiver.getAccountId());
                credit.setRelatedAccountId(sender.getAccountId());
                credit.setTransactionType(Constants.TXN_TRANSFER_CREDIT);
                credit.setAmount(amount);
                credit.setBalanceAfter(receiverAfter);
                credit.setDescription("UPI from " + user.getFullName() + (cleanNote.isEmpty() ? "" : " — " + cleanNote));
                txnDAO.insertTransaction(con, credit);
            } else {
                Transaction debit = new Transaction();
                debit.setReferenceNumber(ref);
                debit.setAccountId(sender.getAccountId());
                debit.setTransactionType(Constants.TXN_WITHDRAWAL);
                debit.setAmount(amount);
                debit.setBalanceAfter(senderAfter);
                debit.setDescription("UPI Bill/QR: " + displayName + " (" + normVpa + ")"
                        + (cleanNote.isEmpty() ? "" : " — " + cleanNote));
                txnDAO.insertTransaction(con, debit);
            }

            try (PreparedStatement saveIdem = con.prepareStatement(
                    "INSERT INTO idempotency_keys (idempotency_key, user_id, operation, payload_hash, status, result_ref, result_message) "
                  + "VALUES (?, ?, 'UPI_PAY', ?, 'COMPLETED', ?, ?)")) {
                saveIdem.setString(1, idemKey);
                saveIdem.setInt(2, userId);
                saveIdem.setString(3, payloadHash);
                saveIdem.setString(4, ref);
                saveIdem.setString(5, "Paid Rs. " + amount + " to " + displayName);
                saveIdem.executeUpdate();
            }

            con.commit();
            committed = true;
            return ref;
        } finally {
            if (!committed) {
                DBConnection.rollbackQuietly(con);
            }
            DBConnection.closeQuietly(con);
        }
    }

    public String createCollectRequest(int requesterUserId, String payerUpi,
                                       BigDecimal amount, String note) throws BankException, SQLException {
        Map<String, Object> myHandle = getPrimaryHandleByUser(requesterUserId);
        if (myHandle == null) {
            throw new BankException("You need an active UPI handle to request money.");
        }
        String normPayer = payerUpi == null ? "" : payerUpi.trim().toLowerCase();
        Map<String, Object> payer = lookupVpa(normPayer);
        if (payer == null || !"CUSTOMER".equals(payer.get("kind"))) {
            throw new BankException("Collect requests can only be sent to valid Unity Bank customer UPI IDs.");
        }
        int payerUserId = ((Number) payer.get("userId")).intValue();
        if (payerUserId == requesterUserId) {
            throw new BankException("You cannot send a collect request to yourself.");
        }
        String ref = "UPR" + (System.currentTimeMillis() % 10000000000L);
        String reqUpi = String.valueOf(myHandle.get("upiId"));
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO upi_requests (request_ref, requester_user_id, requester_upi, payer_user_id, payer_upi, amount, note, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')")) {
            ps.setString(1, ref);
            ps.setInt(2, requesterUserId);
            ps.setString(3, reqUpi);
            ps.setInt(4, payerUserId);
            ps.setString(5, normPayer);
            ps.setBigDecimal(6, amount);
            ps.setString(7, note == null ? "" : note.trim());
            ps.executeUpdate();
        }
        return ref;
    }

    public String approveCollectRequest(int payerUserId, int requestId, int fromAccountId,
                                        String pin, String idemKey) throws BankException, SQLException {
        Map<String, Object> req = queryOne(
                "SELECT * FROM upi_requests WHERE request_id = ? AND payer_user_id = ? AND status = 'PENDING'",
                requestId, payerUserId);
        if (req == null) {
            throw new BankException("Collect request not found or already resolved.");
        }
        BigDecimal amount = (BigDecimal) req.get("amount");
        String toUpi = String.valueOf(req.get("requesterUpi"));
        String note = "Collect #" + req.get("requestRef") + " " + (req.get("note") == null ? "" : req.get("note"));

        String txnRef = payByUpiAtomic(payerUserId, fromAccountId, toUpi, amount, pin, note, idemKey);
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE upi_requests SET status='PAID', txn_reference=?, resolved_at=NOW() WHERE request_id=?")) {
            ps.setString(1, txnRef);
            ps.setInt(2, requestId);
            ps.executeUpdate();
        }
        return txnRef;
    }

    public void declineCollectRequest(int payerUserId, int requestId) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE upi_requests SET status='DECLINED', resolved_at=NOW() WHERE request_id=? AND payer_user_id=? AND status='PENDING'")) {
            ps.setInt(1, requestId);
            ps.setInt(2, payerUserId);
            ps.executeUpdate();
        }
    }
}
