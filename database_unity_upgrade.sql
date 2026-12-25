-- =====================================================================
-- FILE: database_unity_upgrade.sql
-- UNITY BANK — Additive Schema Upgrade (Safe & Repeatable)
-- Preserves all existing data in the 11 original tables.
-- =====================================================================

USE bank_management_system;

-- 1. Support ADMIN and MANAGER roles in admin table
ALTER TABLE admin
    ADD COLUMN IF NOT EXISTS role ENUM('ADMIN','MANAGER') NOT NULL DEFAULT 'ADMIN' AFTER email;

-- 2. Expand accounts for Salary & Senior Citizen Savings + UBDEMO account numbers + Branch code
ALTER TABLE accounts
    MODIFY COLUMN account_number VARCHAR(20) NOT NULL,
    MODIFY COLUMN account_type ENUM('SAVINGS','CURRENT','SALARY','SENIOR_SAVINGS') NOT NULL,
    ADD COLUMN IF NOT EXISTS branch_code VARCHAR(16) NOT NULL DEFAULT 'UB001' AFTER interest_rate,
    ADD COLUMN IF NOT EXISTS is_demo BOOLEAN NOT NULL DEFAULT TRUE AFTER opened_date;

-- 3. Allow UBDEMO account numbers in beneficiaries
ALTER TABLE beneficiaries
    MODIFY COLUMN beneficiary_account_number VARCHAR(20) NOT NULL;

-- 4. Expand transaction_limits for SALARY & SENIOR_SAVINGS
ALTER TABLE transaction_limits
    MODIFY COLUMN account_type ENUM('SAVINGS','CURRENT','SALARY','SENIOR_SAVINGS') NOT NULL;

INSERT IGNORE INTO transaction_limits
    (account_type, per_transaction_limit, daily_withdraw_limit, daily_transfer_limit)
VALUES
    ('SALARY',         75000.00,  40000.00, 150000.00),
    ('SENIOR_SAVINGS', 40000.00,  20000.00,  75000.00);

-- 5. Expand users with stable demo customer code (e.g. CUS100001) & primary flag
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS customer_code VARCHAR(20) NULL AFTER user_id;

-- Backfill existing users with deterministic customer codes
UPDATE users SET customer_code = CONCAT('CUS', 100000 + user_id) WHERE customer_code IS NULL;

-- 6. BRANCHES (fictional Unity Bank branches)
CREATE TABLE IF NOT EXISTS branches (
    branch_code VARCHAR(16)  PRIMARY KEY,
    branch_name VARCHAR(100) NOT NULL,
    city        VARCHAR(60)  NOT NULL,
    state       VARCHAR(60)  NOT NULL,
    address     VARCHAR(255) NOT NULL,
    ifsc_demo   VARCHAR(20)  NOT NULL,
    phone       VARCHAR(25)  NOT NULL,
    hours       VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

-- 7. CARDS (fictional masked identifiers only — NEVER stores real CVV/PAN)
CREATE TABLE IF NOT EXISTS cards (
    card_id            INT AUTO_INCREMENT PRIMARY KEY,
    card_ref           VARCHAR(24)  NOT NULL,
    user_id            INT          NOT NULL,
    account_id         INT          NOT NULL,
    card_type          ENUM('DEBIT','CREDIT') NOT NULL,
    network            ENUM('RUPAY_DEMO','VISA_DEMO','MASTERCARD_DEMO') NOT NULL DEFAULT 'VISA_DEMO',
    card_number_masked VARCHAR(24)  NOT NULL,
    holder_name        VARCHAR(100) NOT NULL,
    expiry_mm_yy       VARCHAR(7)   NOT NULL,
    credit_limit       DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    daily_limit        DECIMAL(15,2) NOT NULL DEFAULT 25000.00,
    status             ENUM('PENDING','ACTIVE','BLOCKED','CLOSED') NOT NULL DEFAULT 'PENDING',
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_cards_ref UNIQUE (card_ref),
    CONSTRAINT fk_cards_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_cards_acct FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    INDEX idx_cards_user (user_id),
    INDEX idx_cards_status (status)
) ENGINE=InnoDB;

-- 8. CARD_TRANSACTIONS (simulated card spend)
CREATE TABLE IF NOT EXISTS card_transactions (
    card_txn_id INT AUTO_INCREMENT PRIMARY KEY,
    card_id     INT          NOT NULL,
    merchant    VARCHAR(100) NOT NULL,
    category    VARCHAR(50)  NOT NULL,
    amount      DECIMAL(15,2) NOT NULL,
    status      ENUM('SIMULATED_OK','DECLINED') NOT NULL DEFAULT 'SIMULATED_OK',
    txn_date    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ctxn_card FOREIGN KEY (card_id) REFERENCES cards(card_id) ON DELETE CASCADE,
    INDEX idx_ctxn_card (card_id)
) ENGINE=InnoDB;

-- 9. KYC_RECORDS (demo verification status; never stores real Aadhaar/PAN)
CREATE TABLE IF NOT EXISTS kyc_records (
    kyc_id       INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT NOT NULL,
    doc_type     ENUM('DEMO_NATIONAL_ID','DEMO_TAX_CARD','DEMO_PASSPORT','DEMO_ADDRESS_PROOF') NOT NULL DEFAULT 'DEMO_NATIONAL_ID',
    doc_ref_demo VARCHAR(40) NOT NULL,
    status       ENUM('VERIFIED','PENDING','REJECTED','UNDER_REVIEW') NOT NULL DEFAULT 'PENDING',
    remarks      VARCHAR(255) NULL,
    reviewed_by  INT NULL,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at  TIMESTAMP NULL,
    CONSTRAINT uq_kyc_user UNIQUE (user_id),
    CONSTRAINT fk_kyc_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_kyc_admin FOREIGN KEY (reviewed_by) REFERENCES admin(admin_id),
    INDEX idx_kyc_status (status)
) ENGINE=InnoDB;

-- 10. FIXED_DEPOSITS (FD & RD demo records)
CREATE TABLE IF NOT EXISTS fixed_deposits (
    deposit_id      INT AUTO_INCREMENT PRIMARY KEY,
    deposit_number  VARCHAR(24) NOT NULL,
    user_id         INT NOT NULL,
    account_id      INT NOT NULL,
    deposit_type    ENUM('FD','RD') NOT NULL,
    principal       DECIMAL(15,2) NOT NULL,
    monthly_amount  DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    interest_rate   DECIMAL(5,2)  NOT NULL,
    tenure_months   INT NOT NULL,
    maturity_amount DECIMAL(15,2) NOT NULL,
    status          ENUM('ACTIVE','MATURED','CLOSED') NOT NULL DEFAULT 'ACTIVE',
    opened_at       DATE NOT NULL,
    maturity_date   DATE NOT NULL,
    CONSTRAINT uq_fd_num UNIQUE (deposit_number),
    CONSTRAINT fk_fd_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_fd_acct FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    INDEX idx_fd_user (user_id),
    INDEX idx_fd_status (status)
) ENGINE=InnoDB;

-- 11. DOCUMENTS (metadata for generated DEMO / NOT VALID PDFs)
CREATE TABLE IF NOT EXISTS documents (
    document_id INT AUTO_INCREMENT PRIMARY KEY,
    doc_code    VARCHAR(28) NOT NULL,
    user_id     INT NOT NULL,
    account_id  INT NULL,
    doc_type    ENUM('ACCOUNT_OPENING_FORM','ACCOUNT_STATEMENT','PASSBOOK','KYC_SUMMARY','ADDRESS_PROOF_DEMO','DEBIT_CARD_APP','FD_CERTIFICATE','LOAN_AGREEMENT_DEMO','TRANSACTION_RECEIPT','INTEREST_CERTIFICATE') NOT NULL,
    title       VARCHAR(150) NOT NULL,
    status      ENUM('ISSUED','VERIFIED','PENDING','REJECTED') NOT NULL DEFAULT 'ISSUED',
    remarks     VARCHAR(255) NULL,
    issued_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_doc_code UNIQUE (doc_code),
    CONSTRAINT fk_doc_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_doc_user (user_id),
    INDEX idx_doc_status (status)
) ENGINE=InnoDB;

-- 12. NOTIFICATIONS (user_id NULL = broadcast bank announcement)
CREATE TABLE IF NOT EXISTS notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NULL,
    title           VARCHAR(120) NOT NULL,
    message         VARCHAR(500) NOT NULL,
    category        ENUM('ALERT','ANNOUNCEMENT','SECURITY','TRANSACTION','ACCOUNT') NOT NULL DEFAULT 'ANNOUNCEMENT',
    is_read         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_notif_user (user_id),
    INDEX idx_notif_created (created_at)
) ENGINE=InnoDB;

-- 13. COMPLAINTS (customer support & grievance tickets)
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id   INT AUTO_INCREMENT PRIMARY KEY,
    ticket_no      VARCHAR(24) NOT NULL,
    user_id        INT NOT NULL,
    category       ENUM('ACCOUNT','TRANSACTION','CARD','LOAN','DEPOSIT','KYC','TECHNICAL','OTHER') NOT NULL,
    subject        VARCHAR(150) NOT NULL,
    description    VARCHAR(1000) NOT NULL,
    status         ENUM('OPEN','IN_PROGRESS','RESOLVED','CLOSED') NOT NULL DEFAULT 'OPEN',
    admin_response VARCHAR(1000) NULL,
    created_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_complaint_ticket UNIQUE (ticket_no),
    CONSTRAINT fk_comp_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_comp_user (user_id),
    INDEX idx_comp_status (status)
) ENGINE=InnoDB;

-- 14. LEGAL_DOCUMENTS (separate module from Policies)
CREATE TABLE IF NOT EXISTS legal_documents (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    slug           VARCHAR(60) NOT NULL,
    ref_no         VARCHAR(30) NOT NULL,
    title          VARCHAR(150) NOT NULL,
    version        VARCHAR(20) NOT NULL DEFAULT '1.0',
    effective_date DATE NOT NULL,
    updated_date   DATE NOT NULL,
    content        TEXT NOT NULL,
    CONSTRAINT uq_legal_slug UNIQUE (slug)
) ENGINE=InnoDB;

-- 15. POLICIES (separate module from Legal)
CREATE TABLE IF NOT EXISTS policies (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    slug           VARCHAR(60) NOT NULL,
    ref_no         VARCHAR(30) NOT NULL,
    title          VARCHAR(150) NOT NULL,
    version        VARCHAR(20) NOT NULL DEFAULT '1.0',
    effective_date DATE NOT NULL,
    updated_date   DATE NOT NULL,
    content        TEXT NOT NULL,
    CONSTRAINT uq_policy_slug UNIQUE (slug)
) ENGINE=InnoDB;
