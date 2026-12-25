package com.bank.model;

import java.sql.Timestamp;

/**
 * Beneficiary.java
 * A saved payee of a customer, used for quick transfers.
 * Works with table: beneficiaries
 * Plain Java class: private fields + getters and setters only (no logic).
 */
public class Beneficiary {

    // ----- columns of table beneficiaries -----
    private int beneficiaryId;
    private int userId;
    private String beneficiaryName;
    private String beneficiaryAccountNumber;
    private String nickname;
    private Timestamp addedAt;

    public int getBeneficiaryId() {
        return beneficiaryId;
    }

    public void setBeneficiaryId(int beneficiaryId) {
        this.beneficiaryId = beneficiaryId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getBeneficiaryName() {
        return beneficiaryName;
    }

    public void setBeneficiaryName(String beneficiaryName) {
        this.beneficiaryName = beneficiaryName;
    }

    public String getBeneficiaryAccountNumber() {
        return beneficiaryAccountNumber;
    }

    public void setBeneficiaryAccountNumber(String beneficiaryAccountNumber) {
        this.beneficiaryAccountNumber = beneficiaryAccountNumber;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Timestamp getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Timestamp addedAt) {
        this.addedAt = addedAt;
    }
}
