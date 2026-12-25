package com.bank.service;

import com.bank.model.Account;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import java.sql.SQLException;
import java.util.List;

/**
 * ServiceHelper.java
 * Package: com.bank.service
 *
 * Small shared helper used by all service classes, so the same code is not
 * repeated again and again:
 *  - dbError()            : turns a technical SQLException into a SAFE message
 *  - isDuplicateError()   : detects "duplicate value" error of MySQL (UNIQUE key)
 *  - removeSecrets()      : clears password / PIN hash before an object goes to a JSP
 *  - checkAccountIsActive : common "can this account be used?" rule
 */
public class ServiceHelper {

    public static final String GENERIC_ERROR = "Something went wrong. Please try again later.";

    // MySQL error number for "Duplicate entry" (UNIQUE constraint violated)
    private static final int MYSQL_DUPLICATE_ERROR = 1062;

    // The real SQL error is printed in the Tomcat console (for you, the developer).
    // The user only sees the generic message, so no database details are exposed.
    public static BankException dbError(SQLException e) {
        System.out.println("DATABASE ERROR: " + e.getMessage());
        e.printStackTrace();
        return new BankException(GENERIC_ERROR);
    }

    public static boolean isDuplicateError(SQLException e) {
        return e.getErrorCode() == MYSQL_DUPLICATE_ERROR;
    }

    // Never keep hashes inside objects that are stored in the session or sent to a JSP
    public static void removeSecrets(User user) {
        if (user != null) {
            user.setPasswordHash(null);
            user.setTransactionPinHash(null);
        }
    }

    public static void removeSecrets(List<User> users) {
        for (int i = 0; i < users.size(); i++) {
            removeSecrets(users.get(i));
        }
    }

    // Only an ACTIVE account can be used for banking work
    public static void checkAccountIsActive(Account account) throws BankException {
        String status = account.getStatus();
        if (Constants.ACCOUNT_ACTIVE.equals(status)) {
            return;
        }
        if (Constants.ACCOUNT_PENDING.equals(status)) {
            throw new BankException("This account is waiting for admin approval.");
        }
        if (Constants.ACCOUNT_FROZEN.equals(status)) {
            throw new BankException("This account is frozen. Please request unfreeze.");
        }
        if (Constants.ACCOUNT_BLOCKED.equals(status)) {
            throw new BankException("This account is blocked. Please contact the bank.");
        }
        throw new BankException("This account is closed.");
    }
}
