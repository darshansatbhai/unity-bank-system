package com.bank.service;

import com.bank.dao.UserDAO;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;
import java.sql.SQLException;

/**
 * UserService.java
 * Package: com.bank.service
 * Uses DAO: UserDAO
 *
 * Customer profile work: view profile, update profile, change mobile,
 * change address and change transaction PIN.
 * (Login, registration and password are in AuthenticationService.)
 */
public class UserService {

    private UserDAO userDAO = new UserDAO();

    // Returns the customer's details (without password / PIN hashes)
    public User getUserById(int userId) throws BankException {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            ServiceHelper.removeSecrets(user);
            return user;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Update name and address together (profile page)
    public void updateProfile(int userId, String fullName, String address) throws BankException {
        fullName = ValidationUtil.clean(fullName);
        address = ValidationUtil.clean(address);

        if (!ValidationUtil.isValidName(fullName)) {
            throw new BankException("Enter a valid full name (letters and spaces only).");
        }
        if (!ValidationUtil.isValidAddress(address)) {
            throw new BankException("Address must be between 5 and 255 characters.");
        }
        try {
            userDAO.updateProfile(userId, fullName, address);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    public void changeMobile(int userId, String newMobile) throws BankException {
        newMobile = ValidationUtil.clean(newMobile);
        if (!ValidationUtil.isValidMobile(newMobile)) {
            throw new BankException("Enter a valid 10-digit mobile number.");
        }
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            if (newMobile.equals(user.getMobile())) {
                throw new BankException("This is already your mobile number.");
            }
            if (userDAO.mobileExistsForOtherUser(newMobile, userId)) {
                throw new BankException("This mobile number is used by another customer.");
            }
            userDAO.updateMobile(userId, newMobile);
        } catch (SQLException e) {
            if (ServiceHelper.isDuplicateError(e)) {
                throw new BankException("This mobile number is used by another customer.");
            }
            throw ServiceHelper.dbError(e);
        }
    }

    public void changeAddress(int userId, String newAddress) throws BankException {
        newAddress = ValidationUtil.clean(newAddress);
        if (!ValidationUtil.isValidAddress(newAddress)) {
            throw new BankException("Address must be between 5 and 255 characters.");
        }
        try {
            userDAO.updateAddress(userId, newAddress);
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Change the 4-digit transaction PIN. The old PIN must be correct.
    public void changeTransactionPin(int userId, String currentPin, String newPin, String confirmPin)
            throws BankException {
        if (!ValidationUtil.isValidPin(currentPin)) {
            throw new BankException("Enter your current 4-digit PIN.");
        }
        if (!ValidationUtil.isValidPin(newPin)) {
            throw new BankException("New PIN must be exactly " + Constants.PIN_LENGTH + " digits.");
        }
        if (!newPin.equals(confirmPin)) {
            throw new BankException("New PIN and confirm PIN do not match.");
        }
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            if (!PasswordUtil.checkPin(currentPin, user.getTransactionPinHash())) {
                throw new BankException("Current PIN is incorrect.");
            }
            if (currentPin.equals(newPin)) {
                throw new BankException("New PIN must be different from the current PIN.");
            }
            userDAO.updateTransactionPin(userId, PasswordUtil.hashPin(newPin));
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
