package com.bank.util;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;

/**
 * ValidationUtil.java
 * Server-side validation of all user input (JavaScript checks can be
 * bypassed, so the server must check again).
 * Every method returns true/false, except parseAmount and parseDate
 * which return null when the input is wrong.
 */
public class ValidationUtil {

    // Removes spaces from both ends. Returns "" when the text is null.
    public static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }

    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }

    // Letters, spaces and . ' - only. Length 2 to 100
    public static boolean isValidName(String name) {
        if (name == null) {
            return false;
        }
        return name.matches("^[A-Za-z][A-Za-z .'-]{1,99}$");
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.length() > 100) {
            return false;
        }
        return email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    // Indian mobile: 10 digits, starts with 6, 7, 8 or 9
    public static boolean isValidMobile(String mobile) {
        if (mobile == null) {
            return false;
        }
        return mobile.matches("^[6-9][0-9]{9}$");
    }

    public static boolean isValidAddress(String address) {
        if (address == null) {
            return false;
        }
        return address.length() >= 5 && address.length() <= 255;
    }

    // Password: 8-50 characters with uppercase, lowercase, digit and special character
    public static boolean isValidPassword(String password) {
        if (password == null) {
            return false;
        }
        if (password.length() < Constants.PASSWORD_MIN_LENGTH
                || password.length() > Constants.PASSWORD_MAX_LENGTH) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;

        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) {
                hasUpper = true;
            } else if (Character.isLowerCase(ch)) {
                hasLower = true;
            } else if (Character.isDigit(ch)) {
                hasDigit = true;
            } else {
                hasSpecial = true;
            }
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    // Transaction PIN: exactly 4 digits
    public static boolean isValidPin(String pin) {
        if (pin == null) {
            return false;
        }
        return pin.matches("^[0-9]{" + Constants.PIN_LENGTH + "}$");
    }

    // Account number: 12 numeric digits OR Unity Bank demo format (UBDEMO100001)
    public static boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null) {
            return false;
        }
        String trimmed = accountNumber.trim().toUpperCase();
        return trimmed.matches("^[0-9]{12}$") || trimmed.matches("^UBDEMO[0-9]{6,12}$");
    }

    // Converts text like "2500.50" to BigDecimal with 2 decimals.
    // Returns null if: not a number, more than 2 decimals, negative,
    // below MIN_AMOUNT or above MAX_AMOUNT.
    public static BigDecimal parseAmount(String text) {
        if (text == null) {
            return null;
        }
        String amountText = text.trim();
        if (!amountText.matches("^[0-9]+(\\.[0-9]{1,2})?$")) {
            return null;
        }
        BigDecimal amount = new BigDecimal(amountText).setScale(2);
        if (amount.compareTo(Constants.MIN_AMOUNT) < 0) {
            return null;
        }
        if (amount.compareTo(Constants.MAX_AMOUNT) > 0) {
            return null;
        }
        return amount;
    }

    // Converts "2001-05-14" (format of HTML date input) to java.sql.Date. Null if wrong.
    public static Date parseDate(String text) {
        if (text == null) {
            return null;
        }
        try {
            return Date.valueOf(text.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    // Customer must be at least 18 years old
    public static boolean isAdult(Date dateOfBirth) {
        if (dateOfBirth == null) {
            return false;
        }
        LocalDate birthDate = dateOfBirth.toLocalDate();
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        return age >= Constants.MIN_AGE && age <= 120;
    }
}
