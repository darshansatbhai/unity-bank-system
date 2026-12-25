package com.bank.util;

import java.math.BigDecimal;

/**
 * Constants.java
 * All fixed values of the project are kept here, so we never mistype
 * a word like "ACTIVE" in different files.
 * The values match the ENUM values in database.sql exactly.
 */
public class Constants {

    // ---------- accounts.account_type ----------
    public static final String ACCOUNT_SAVINGS        = "SAVINGS";
    public static final String ACCOUNT_CURRENT        = "CURRENT";
    public static final String ACCOUNT_SALARY         = "SALARY";
    public static final String ACCOUNT_SENIOR_SAVINGS = "SENIOR_SAVINGS";

    // ---------- admin.role ----------
    public static final String ROLE_ADMIN   = "ADMIN";
    public static final String ROLE_MANAGER = "MANAGER";

    // ---------- accounts.status ----------
    public static final String ACCOUNT_PENDING = "PENDING";
    public static final String ACCOUNT_ACTIVE  = "ACTIVE";
    public static final String ACCOUNT_FROZEN  = "FROZEN";
    public static final String ACCOUNT_BLOCKED = "BLOCKED";
    public static final String ACCOUNT_CLOSED  = "CLOSED";

    // ---------- users.status ----------
    public static final String USER_ACTIVE  = "ACTIVE";
    public static final String USER_BLOCKED = "BLOCKED";

    // ---------- transactions.transaction_type ----------
    public static final String TXN_DEPOSIT         = "DEPOSIT";
    public static final String TXN_WITHDRAWAL      = "WITHDRAWAL";
    public static final String TXN_TRANSFER_DEBIT  = "TRANSFER_DEBIT";
    public static final String TXN_TRANSFER_CREDIT = "TRANSFER_CREDIT";

    // ---------- account_requests.request_type ----------
    public static final String REQUEST_OPEN     = "OPEN";
    public static final String REQUEST_FREEZE   = "FREEZE";
    public static final String REQUEST_UNFREEZE = "UNFREEZE";

    // ---------- status of requests, closure requests and loans ----------
    public static final String STATUS_PENDING  = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    // ---------- loan_applications.loan_type ----------
    public static final String LOAN_PERSONAL  = "PERSONAL";
    public static final String LOAN_HOME      = "HOME";
    public static final String LOAN_EDUCATION = "EDUCATION";
    public static final String LOAN_VEHICLE   = "VEHICLE";

    // ---------- loan interest rates (% per year) ----------
    public static final BigDecimal LOAN_RATE_PERSONAL  = new BigDecimal("10.50");
    public static final BigDecimal LOAN_RATE_HOME      = new BigDecimal("8.50");
    public static final BigDecimal LOAN_RATE_EDUCATION = new BigDecimal("9.00");
    public static final BigDecimal LOAN_RATE_VEHICLE   = new BigDecimal("9.50");

    // ---------- savings & deposit interest (% per year) ----------
    public static final BigDecimal SAVINGS_INTEREST_RATE        = new BigDecimal("4.00");
    public static final BigDecimal SALARY_INTEREST_RATE         = new BigDecimal("3.50");
    public static final BigDecimal SENIOR_SAVINGS_INTEREST_RATE = new BigDecimal("5.50");
    public static final BigDecimal FD_INTEREST_RATE             = new BigDecimal("7.25");
    public static final BigDecimal RD_INTEREST_RATE             = new BigDecimal("6.80");

    // ---------- session attribute names ----------
    public static final String SESSION_USER  = "loggedInUser";
    public static final String SESSION_ADMIN = "loggedInAdmin";

    // ---------- validation rules ----------
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 50;
    public static final int PIN_LENGTH = 4;
    public static final int MIN_AGE = 18;
    public static final int RESET_TOKEN_VALID_MINUTES = 15;

    // ---------- amount rules ----------
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("1.00");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("10000000.00"); // 1 crore
}
