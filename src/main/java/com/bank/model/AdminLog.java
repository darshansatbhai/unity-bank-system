package com.bank.model;

import java.sql.Timestamp;

/**
 * AdminLog.java
 * One entry of the admin audit trail (who did what).
 * Works with table: admin_activity_logs
 * Plain Java class: private fields + getters and setters only (no logic).
 */
public class AdminLog {

    // ----- columns of table admin_activity_logs -----
    private int logId;
    private int adminId;
    private String action;
    private String details;
    private String ipAddress;
    private Timestamp createdAt;

    // ----- extra fields filled by JOIN queries (not columns of this table) -----
    private String adminUsername;   // username of the admin (from admin table)

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }
}
