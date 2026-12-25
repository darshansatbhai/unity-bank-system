package com.bank.util;

import java.security.SecureRandom;
import org.mindrot.jbcrypt.BCrypt;

/**
 * PasswordUtil.java
 * Hashing of passwords and transaction PINs with BCrypt.
 * BCrypt adds a random "salt" and is slow on purpose, so hashes are
 * hard to crack. A hash can NOT be converted back to the password.
 */
public class PasswordUtil {

    // Converts a plain password into a 60-character BCrypt hash
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));
    }

    // Checks a plain password against the saved hash
    public static boolean checkPassword(String plainPassword, String savedHash) {
        if (plainPassword == null || savedHash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, savedHash);
        } catch (IllegalArgumentException e) {
            return false; // saved hash was not a valid BCrypt hash
        }
    }

    // Transaction PIN uses the same BCrypt method
    public static String hashPin(String plainPin) {
        return BCrypt.hashpw(plainPin, BCrypt.gensalt(10));
    }

    public static boolean checkPin(String plainPin, String savedPinHash) {
        return checkPassword(plainPin, savedPinHash);
    }

    // Random 64-character token for "Forgot Password" (column token VARCHAR(64))
    public static String generateResetToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        StringBuilder token = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            // each byte becomes 2 hexadecimal characters
            token.append(String.format("%02x", bytes[i]));
        }
        return token.toString();
    }
}
