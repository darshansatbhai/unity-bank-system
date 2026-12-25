package com.bank.util;

/**
 * BankException.java
 * Our own exception for BUSINESS errors, for example
 * "Insufficient balance" or "Wrong transaction PIN".
 * The message inside it is safe to show to the user.
 * (Technical SQL errors are NOT shown to the user.)
 */
public class BankException extends Exception {

    public BankException(String message) {
        super(message);
    }
}
