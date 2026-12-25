package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.RequestDAO;
import com.bank.model.Account;
import com.bank.model.AccountRequest;
import com.bank.model.ClosureRequest;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.ValidationUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * RequestService.java
 * Package: com.bank.service
 * Uses DAOs: RequestDAO, AccountDAO
 *
 * Customer side of requests: freeze, unfreeze and close an account.
 * (The OPEN request is created by AccountService.openAccount().)
 * The admin approves or rejects them in AdminService.
 */
public class RequestService {

    private RequestDAO requestDAO = new RequestDAO();
    private AccountDAO accountDAO = new AccountDAO();

    // Reason is compulsory, 3 to 255 characters
    private String checkReason(String reason) throws BankException {
        reason = ValidationUtil.clean(reason);
        if (reason.length() < 3 || reason.length() > 255) {
            throw new BankException("Reason must be between 3 and 255 characters.");
        }
        return reason;
    }

    private Account getOwnedAccount(int userId, int accountId) throws SQLException, BankException {
        Account account = accountDAO.getAccountByIdAndUser(accountId, userId);
        if (account == null) {
            throw new BankException("Account not found.");
        }
        return account;
    }

    // ================= FREEZE =================

    public void requestFreeze(int userId, int accountId, String reason) throws BankException {
        reason = checkReason(reason);
        try {
            Account account = getOwnedAccount(userId, accountId);
            if (!Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                throw new BankException("Only an active account can be frozen.");
            }
            saveAccountRequest(userId, accountId, Constants.REQUEST_FREEZE, reason);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= UNFREEZE =================

    public void requestUnfreeze(int userId, int accountId, String reason) throws BankException {
        reason = checkReason(reason);
        try {
            Account account = getOwnedAccount(userId, accountId);
            if (!Constants.ACCOUNT_FROZEN.equals(account.getStatus())) {
                throw new BankException("Only a frozen account can be unfrozen.");
            }
            saveAccountRequest(userId, accountId, Constants.REQUEST_UNFREEZE, reason);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Common code of freeze and unfreeze: no duplicate pending request, then save
    private void saveAccountRequest(int userId, int accountId, String requestType, String reason)
            throws SQLException, BankException {
        if (requestDAO.hasPendingAccountRequest(accountId, requestType)) {
            throw new BankException("A request for this account is already pending.");
        }
        AccountRequest request = new AccountRequest();
        request.setUserId(userId);
        request.setAccountId(accountId);
        request.setRequestType(requestType);
        request.setReason(reason);
        if (requestDAO.insertAccountRequest(request) == 0) {
            throw new BankException(ServiceHelper.GENERIC_ERROR);
        }
    }

    // ================= CLOSURE =================

    // The balance must be zero before an account can be closed
    public void requestClosure(int userId, int accountId, String reason) throws BankException {
        reason = checkReason(reason);
        try {
            Account account = getOwnedAccount(userId, accountId);
            String status = account.getStatus();
            if (!Constants.ACCOUNT_ACTIVE.equals(status) && !Constants.ACCOUNT_FROZEN.equals(status)) {
                throw new BankException("Only an active or frozen account can be closed.");
            }
            if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
                throw new BankException("Withdraw or transfer the remaining balance before closing "
                        + "the account.");
            }
            if (requestDAO.hasPendingClosureRequest(accountId)) {
                throw new BankException("A closure request for this account is already pending.");
            }
            ClosureRequest request = new ClosureRequest();
            request.setUserId(userId);
            request.setAccountId(accountId);
            request.setReason(reason);
            if (requestDAO.insertClosureRequest(request) == 0) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= VIEW MY REQUESTS =================

    public List<AccountRequest> getMyAccountRequests(int userId) throws BankException {
        try {
            return requestDAO.getAccountRequestsByUser(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public List<ClosureRequest> getMyClosureRequests(int userId) throws BankException {
        try {
            return requestDAO.getClosureRequestsByUser(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
