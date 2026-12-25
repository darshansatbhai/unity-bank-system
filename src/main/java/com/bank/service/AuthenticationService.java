package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.AdminDAO;
import com.bank.dao.AdminLogDAO;
import com.bank.dao.UpiDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.Admin;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.NumberGenerator;
import com.bank.util.PasswordUtil;
import com.bank.util.ValidationUtil;
import java.sql.Date;
import java.sql.SQLException;

/**
 * AuthenticationService.java
 * Package: com.bank.service
 * Uses DAOs: UserDAO, AdminDAO, AdminLogDAO
 *
 * Handles: customer registration, customer login, admin login,
 * forgot password, reset password and change password.
 * Every method throws BankException with a message that is safe to show to the user.
 */
public class AuthenticationService {

    private UserDAO userDAO = new UserDAO();
    private AdminDAO adminDAO = new AdminDAO();
    private AdminLogDAO adminLogDAO = new AdminLogDAO();

    // ================= REGISTRATION =================

    // Validates everything, hashes password and PIN, saves the customer.
    // Returns the saved user (without hashes).
    public User registerCustomer(String fullName, String email, String mobile, String password,
                                 String confirmPassword, String pin, String address,
                                 String dobText) throws BankException {

        fullName = ValidationUtil.clean(fullName);
        email = ValidationUtil.clean(email).toLowerCase();
        mobile = ValidationUtil.clean(mobile);
        address = ValidationUtil.clean(address);

        // ---- server-side validation ----
        if (!ValidationUtil.isValidName(fullName)) {
            throw new BankException("Enter a valid full name (letters and spaces only).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new BankException("Enter a valid email address.");
        }
        if (!ValidationUtil.isValidMobile(mobile)) {
            throw new BankException("Enter a valid 10-digit mobile number.");
        }
        if (!ValidationUtil.isValidAddress(address)) {
            throw new BankException("Address must be between 5 and 255 characters.");
        }
        Date dateOfBirth = ValidationUtil.parseDate(dobText);
        if (dateOfBirth == null) {
            throw new BankException("Select a valid date of birth.");
        }
        if (!ValidationUtil.isAdult(dateOfBirth)) {
            throw new BankException("You must be at least 18 years old to register.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new BankException("Password must be 8 to 50 characters with an uppercase letter, "
                    + "a lowercase letter, a digit and a special character.");
        }
        if (!password.equals(confirmPassword)) {
            throw new BankException("Password and confirm password do not match.");
        }
        if (!ValidationUtil.isValidPin(pin)) {
            throw new BankException("Transaction PIN must be exactly 4 digits.");
        }

        try {
            // ---- duplicate checks ----
            if (userDAO.emailExists(email)) {
                throw new BankException("This email is already registered.");
            }
            if (userDAO.mobileExists(mobile)) {
                throw new BankException("This mobile number is already registered.");
            }

            // ---- build the object (password and PIN are stored as BCrypt hashes) ----
            User user = new User();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setMobile(mobile);
            user.setAddress(address);
            user.setDateOfBirth(dateOfBirth);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setTransactionPinHash(PasswordUtil.hashPin(pin));

            int newUserId = userDAO.insertUser(user);
            if (newUserId == 0) {
                throw new BankException(ServiceHelper.GENERIC_ERROR);
            }
            user.setUserId(newUserId);
            user.setStatus(Constants.USER_ACTIVE);

            // Auto-provision starter ACTIVE Demo Savings account & primary @unity UPI handle
            // so newly registered users can immediately deposit, withdraw, transfer & use Unity Pay.
            try {
                AccountDAO accountDAO = new AccountDAO();
                Account starter = new Account();
                starter.setUserId(newUserId);
                starter.setAccountType(Constants.ACCOUNT_SAVINGS);
                starter.setInterestRate(Constants.SAVINGS_INTEREST_RATE);
                starter.setStatus(Constants.ACCOUNT_ACTIVE);
                int acctId = 0;
                for (int attempt = 0; attempt < 10 && acctId == 0; attempt++) {
                    String num = NumberGenerator.generateAccountNumber();
                    if (accountDAO.accountNumberExists(num)) {
                        continue;
                    }
                    starter.setAccountNumber(num);
                    try {
                        acctId = accountDAO.insertAccount(starter);
                    } catch (SQLException dup) {
                        if (!ServiceHelper.isDuplicateError(dup)) {
                            throw dup;
                        }
                    }
                }
                if (acctId > 0) {
                    new UpiDAO().ensureHandleForUser(newUserId, acctId, fullName);
                }
            } catch (SQLException provErr) {
                System.out.println("Starter account/UPI provisioning skipped for user "
                        + newUserId + ": " + provErr.getMessage());
            }

            ServiceHelper.removeSecrets(user);
            return user;

        } catch (SQLException e) {
            if (ServiceHelper.isDuplicateError(e)) {
                // two people registered the same email/mobile at the same moment
                throw new BankException("Email or mobile number is already registered.");
            }
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= CUSTOMER LOGIN =================

    // Returns the logged-in user (without hashes). The Servlet puts it in the session.
    public User loginCustomer(String email, String password) throws BankException {
        email = ValidationUtil.clean(email).toLowerCase();
        if (email.isEmpty() || password == null || password.isEmpty()) {
            throw new BankException("Enter your email and password.");
        }
        try {
            User user = userDAO.getUserByEmail(email);

            // same message for "no such user" and "wrong password" (do not help hackers)
            if (user == null || !PasswordUtil.checkPassword(password, user.getPasswordHash())) {
                throw new BankException("Invalid email or password.");
            }
            if (Constants.USER_BLOCKED.equals(user.getStatus())) {
                throw new BankException("Your profile is blocked. Please contact the bank.");
            }
            ServiceHelper.removeSecrets(user);
            return user;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= ADMIN LOGIN =================

    // Returns the logged-in admin (without hash). Also saves last login time and an activity log.
    public Admin loginAdmin(String username, String password, String ipAddress) throws BankException {
        username = ValidationUtil.clean(username);
        if (username.isEmpty() || password == null || password.isEmpty()) {
            throw new BankException("Enter admin username and password.");
        }
        try {
            Admin admin = adminDAO.getAdminByUsername(username);
            if (admin == null || !PasswordUtil.checkPassword(password, admin.getPasswordHash())) {
                throw new BankException("Invalid admin username or password.");
            }
            adminDAO.updateLastLogin(admin.getAdminId());
            admin.setPasswordHash(null);

            // A failed log must not stop the login, so it has its own try-catch
            try {
                adminLogDAO.insertLog(admin.getAdminId(), "ADMIN_LOGIN", "Admin logged in", ipAddress);
            } catch (SQLException logError) {
                System.out.println("Could not write admin log: " + logError.getMessage());
            }
            return admin;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= FORGOT PASSWORD =================

    // Creates a reset token (valid for a few minutes) for this email.
    // Returns the token, or null if no customer has this email.
    // The Servlet shows the SAME message in both cases, so nobody can find out
    // which emails are registered. (There is no email server in this project,
    // so in demo mode the Servlet shows the reset link on the page.)
    public String createPasswordResetToken(String email) throws BankException {
        email = ValidationUtil.clean(email).toLowerCase();
        if (!ValidationUtil.isValidEmail(email)) {
            throw new BankException("Enter a valid email address.");
        }
        try {
            User user = userDAO.getUserByEmail(email);
            if (user == null) {
                return null;
            }
            userDAO.invalidateOldTokens(user.getUserId());
            String token = PasswordUtil.generateResetToken();
            userDAO.saveResetToken(user.getUserId(), token, Constants.RESET_TOKEN_VALID_MINUTES);
            return token;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // Used by the reset page to check the link before showing the form
    public boolean isResetTokenValid(String token) throws BankException {
        token = ValidationUtil.clean(token);
        if (token.isEmpty()) {
            return false;
        }
        try {
            return userDAO.getUserIdByValidToken(token) > 0;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= RESET PASSWORD =================

    public void resetPassword(String token, String newPassword, String confirmPassword)
            throws BankException {
        token = ValidationUtil.clean(token);
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new BankException("Password must be 8 to 50 characters with an uppercase letter, "
                    + "a lowercase letter, a digit and a special character.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BankException("Password and confirm password do not match.");
        }
        try {
            int userId = userDAO.getUserIdByValidToken(token);
            if (userId == 0) {
                throw new BankException("This reset link is invalid or has expired.");
            }
            // Mark the token used FIRST, so the same link can never be used twice
            if (!userDAO.markTokenUsed(token)) {
                throw new BankException("This reset link is invalid or has expired.");
            }
            userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPassword));
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // ================= CHANGE PASSWORD (logged-in customer) =================

    public void changePassword(int userId, String currentPassword, String newPassword,
                               String confirmPassword) throws BankException {
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new BankException("Enter your current password.");
        }
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new BankException("New password must be 8 to 50 characters with an uppercase letter, "
                    + "a lowercase letter, a digit and a special character.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new BankException("New password and confirm password do not match.");
        }
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            if (!PasswordUtil.checkPassword(currentPassword, user.getPasswordHash())) {
                throw new BankException("Current password is incorrect.");
            }
            if (PasswordUtil.checkPassword(newPassword, user.getPasswordHash())) {
                throw new BankException("New password must be different from the current password.");
            }
            userDAO.updatePassword(userId, PasswordUtil.hashPassword(newPassword));
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
