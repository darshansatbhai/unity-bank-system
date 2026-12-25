package com.bank.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * NumberGenerator.java
 * Creates account numbers and transaction reference numbers.
 * Uniqueness is guaranteed by the UNIQUE constraints in MySQL; if a
 * generated number already exists, the service simply generates another.
 */
public class NumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    // 12-digit account number, always starts with 1. Example: 482910375526
    public static String generateAccountNumber() {
        StringBuilder number = new StringBuilder("1");
        for (int i = 0; i < 11; i++) {
            number.append(random.nextInt(10));
        }
        return number.toString();
    }

    // Reference like TXN202612061530451234 (TXN + date and time + 4 random digits)
    public static String generateTransactionReference() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timePart = LocalDateTime.now().format(format);
        String randomPart = String.format("%04d", random.nextInt(10000));
        return "TXN" + timePart + randomPart;
    }
}
