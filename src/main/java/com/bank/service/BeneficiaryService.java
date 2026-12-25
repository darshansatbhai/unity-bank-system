package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.BeneficiaryDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.Beneficiary;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.ValidationUtil;
import java.sql.SQLException;
import java.util.List;

/**
 * BeneficiaryService.java
 * Package: com.bank.service
 * Uses DAOs: BeneficiaryDAO, AccountDAO, UserDAO
 *
 * Saved payees. The account number must exist in our bank, and the
 * beneficiary name is taken from the account owner (so it is always correct).
 */
public class BeneficiaryService {

    private BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private UserDAO userDAO = new UserDAO();

    // Returns the saved beneficiary
    public Beneficiary addBeneficiary(int userId, String accountNumber, String nickname)
            throws BankException {
        accountNumber = ValidationUtil.clean(accountNumber);
        nickname = ValidationUtil.clean(nickname);

        if (!ValidationUtil.isValidAccountNumber(accountNumber)) {
            throw new BankException("Enter a valid 12-digit account number.");
        }
        if (nickname.length() > 50) {
            throw new BankException("Nickname can be at most 50 characters.");
        }
        try {
            Account account = accountDAO.getAccountByNumber(accountNumber);
            if (account == null) {
                throw new BankException("This account number does not exist in our bank.");
            }
            if (account.getUserId() == userId) {
                throw new BankException("You cannot add your own account as a beneficiary.");
            }
            if (!Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                throw new BankException("This account is not active.");
            }
            if (beneficiaryDAO.beneficiaryExists(userId, accountNumber)) {
                throw new BankException("This beneficiary is already added.");
            }

            // name of the account owner
            User owner = userDAO.getUserById(account.getUserId());
            if (owner == null) {
                throw new BankException("This account number does not exist in our bank.");
            }

            Beneficiary beneficiary = new Beneficiary();
            beneficiary.setUserId(userId);
            beneficiary.setBeneficiaryName(owner.getFullName());
            beneficiary.setBeneficiaryAccountNumber(accountNumber);
            if (nickname.isEmpty()) {
                beneficiary.setNickname(null);
            } else {
                beneficiary.setNickname(nickname);
            }

            int newId = beneficiaryDAO.insertBeneficiary(beneficiary);
            if (newId == 0) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            beneficiary.setBeneficiaryId(newId);
            return beneficiary;

        } catch (SQLException e) {
            if (ServiceHelper.isDuplicateError(e)) {
                throw new BankException("This beneficiary is already added.");
            }
            throw ServiceHelper.dbError(e);
        }
    }

    public List<Beneficiary> getMyBeneficiaries(int userId) throws BankException {
        try {
            return beneficiaryDAO.getBeneficiariesByUser(userId);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // The DAO deletes only if the beneficiary belongs to this customer
    public void deleteBeneficiary(int userId, int beneficiaryId) throws BankException {
        try {
            boolean deleted = beneficiaryDAO.deleteBeneficiary(beneficiaryId, userId);
            if (!deleted) {
                throw new BankException("Beneficiary not found.");
            }
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
