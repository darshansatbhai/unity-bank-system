package com.bank.model;

import java.math.BigDecimal;

/**
 * TransactionLimit.java
 * Money limits of an account type (one row for SAVINGS, one for CURRENT).
 * Works with table: transaction_limits
 * Plain Java class: private fields + getters and setters only (no logic).
 */
public class TransactionLimit {

    // ----- columns of table transaction_limits -----
    private int limitId;
    private String accountType;
    private BigDecimal perTransactionLimit;
    private BigDecimal dailyWithdrawLimit;
    private BigDecimal dailyTransferLimit;

    public int getLimitId() {
        return limitId;
    }

    public void setLimitId(int limitId) {
        this.limitId = limitId;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public BigDecimal getPerTransactionLimit() {
        return perTransactionLimit;
    }

    public void setPerTransactionLimit(BigDecimal perTransactionLimit) {
        this.perTransactionLimit = perTransactionLimit;
    }

    public BigDecimal getDailyWithdrawLimit() {
        return dailyWithdrawLimit;
    }

    public void setDailyWithdrawLimit(BigDecimal dailyWithdrawLimit) {
        this.dailyWithdrawLimit = dailyWithdrawLimit;
    }

    public BigDecimal getDailyTransferLimit() {
        return dailyTransferLimit;
    }

    public void setDailyTransferLimit(BigDecimal dailyTransferLimit) {
        this.dailyTransferLimit = dailyTransferLimit;
    }
}
