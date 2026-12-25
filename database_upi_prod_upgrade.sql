-- =====================================================================
-- FILE: database_upi_prod_upgrade.sql
-- UNITY BANK — UPI App, Bill Pay, QR & Production Reliability Schema
-- Safe, additive, repeatable migration (zero data deletion).
-- =====================================================================

USE bank_management_system;

-- 1. UPI Handles / VPAs (one primary UPI ID per customer account)
CREATE TABLE IF NOT EXISTS upi_handles (
    upi_handle_id INT AUTO_INCREMENT PRIMARY KEY,
    upi_id        VARCHAR(80) NOT NULL,
    user_id       INT NOT NULL,
    account_id    INT NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    is_primary    BOOLEAN NOT NULL DEFAULT TRUE,
    status        ENUM('ACTIVE','DISABLED') NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_upi_id UNIQUE (upi_id),
    CONSTRAINT fk_upi_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT fk_upi_acct FOREIGN KEY (account_id) REFERENCES accounts(account_id),
    INDEX idx_upi_user (user_id),
    INDEX idx_upi_acct (account_id)
) ENGINE=InnoDB;

-- 2. UPI Collect / Payment Requests (Request Money workflow)
CREATE TABLE IF NOT EXISTS upi_requests (
    request_id        INT AUTO_INCREMENT PRIMARY KEY,
    request_ref       VARCHAR(28) NOT NULL,
    requester_user_id INT NOT NULL,
    requester_upi     VARCHAR(80) NOT NULL,
    payer_user_id     INT NOT NULL,
    payer_upi         VARCHAR(80) NOT NULL,
    amount            DECIMAL(15,2) NOT NULL,
    note              VARCHAR(120) NULL,
    status            ENUM('PENDING','PAID','DECLINED','EXPIRED') NOT NULL DEFAULT 'PENDING',
    txn_reference     VARCHAR(28) NULL,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at       TIMESTAMP NULL,
    CONSTRAINT uq_upireq_ref UNIQUE (request_ref),
    CONSTRAINT fk_upireq_req FOREIGN KEY (requester_user_id) REFERENCES users(user_id),
    CONSTRAINT fk_upireq_pay FOREIGN KEY (payer_user_id) REFERENCES users(user_id),
    INDEX idx_upireq_payer (payer_user_id, status),
    INDEX idx_upireq_requester (requester_user_id)
) ENGINE=InnoDB;

-- 3. Demo Merchants & Utility Billers (for QR & Bill Pay simulation)
CREATE TABLE IF NOT EXISTS billers (
    biller_id    INT AUTO_INCREMENT PRIMARY KEY,
    biller_code  VARCHAR(24) NOT NULL,
    biller_name  VARCHAR(100) NOT NULL,
    category     ENUM('ELECTRICITY','MOBILE','BROADBAND','WATER','DTH','MERCHANT') NOT NULL,
    upi_id       VARCHAR(80) NOT NULL,
    default_amt  DECIMAL(15,2) NOT NULL DEFAULT 499.00,
    CONSTRAINT uq_biller_code UNIQUE (biller_code),
    CONSTRAINT uq_biller_upi UNIQUE (upi_id)
) ENGINE=InnoDB;

-- 4. Database-backed Idempotency Keys (Practice #27)
CREATE TABLE IF NOT EXISTS idempotency_keys (
    idempotency_key VARCHAR(80) PRIMARY KEY,
    user_id         INT NOT NULL,
    operation       VARCHAR(40) NOT NULL,
    payload_hash    VARCHAR(64) NOT NULL,
    status          ENUM('COMPLETED','FAILED') NOT NULL,
    result_ref      VARCHAR(40) NULL,
    result_message  VARCHAR(255) NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_idem_user (user_id),
    INDEX idx_idem_created (created_at)
) ENGINE=InnoDB;

-- 5. Backfill UPI Handles for all 500 customers (idempotent!)
INSERT IGNORE INTO upi_handles (upi_id, user_id, account_id, display_name, is_primary, status)
SELECT
    CASE
        WHEN u.email = 'customer@unitybank.demo' THEN 'aarav@unity'
        WHEN u.email = 'rahul@example.com' THEN 'rahul@unity'
        WHEN u.email = 'priya@example.com' THEN 'priya@unity'
        WHEN u.email = 'amit@example.com' THEN 'amit@unity'
        ELSE CONCAT('cus', u.user_id, '@unity')
    END AS upi_id,
    u.user_id,
    (SELECT a.account_id FROM accounts a WHERE a.user_id = u.user_id ORDER BY FIELD(a.status,'ACTIVE','FROZEN','PENDING','BLOCKED','CLOSED'), a.account_id LIMIT 1) AS account_id,
    u.full_name,
    TRUE,
    'ACTIVE'
FROM users u
WHERE EXISTS (SELECT 1 FROM accounts a WHERE a.user_id = u.user_id);

-- 6. Seed Demo Utility Billers & QR Merchants (idempotent!)
INSERT IGNORE INTO billers (biller_code, biller_name, category, upi_id, default_amt) VALUES
('ELEC-DEMO',  'MetroPower Electricity (Demo)', 'ELECTRICITY', 'metropower@unity', 1450.00),
('MOB-DEMO',   'UnityTel Mobile Recharge',      'MOBILE',      'unitytel@unity',    299.00),
('BB-DEMO',    'FiberNet Broadband (Demo)',     'BROADBAND',   'fibernet@unity',    799.00),
('WTR-DEMO',   'CivicWater Board (Demo)',       'WATER',       'civicwater@unity',  320.00),
('DTH-DEMO',   'SkyCast DTH Recharge (Demo)',   'DTH',         'skycast@unity',     420.00),
('MCH-CAFE',   'Horniman Roast Cafe (Demo QR)', 'MERCHANT',    'roastcafe@unity',   240.00),
('MCH-GROC',   'FreshMart Groceries (Demo QR)', 'MERCHANT',    'freshmart@unity',   685.00),
('MCH-METRO',  'CityMetro Smart Card (Demo QR)','MERCHANT',    'citymetro@unity',   150.00);

-- 7. Seed sample UPI Collect Requests (for immediate live demo!)
DROP PROCEDURE IF EXISTS seed_upi_requests_once;
DELIMITER $$
CREATE PROCEDURE seed_upi_requests_once()
BEGIN
  IF (SELECT COUNT(*) FROM upi_requests) = 0 THEN
    INSERT INTO upi_requests (request_ref, requester_user_id, requester_upi, payer_user_id, payer_upi, amount, note, status) VALUES
    ('UPR2026122501', 2, 'priya@unity', 4, 'aarav@unity', 750.00, 'Weekend coffee split (Demo)', 'PENDING'),
    ('UPR2026122502', 1, 'rahul@unity', 4, 'aarav@unity', 1200.00, 'Study books share (Demo)', 'PENDING'),
    ('UPR2026122503', 4, 'aarav@unity', 1, 'rahul@unity', 500.00, 'Movie tickets split (Demo)', 'PENDING');
  END IF;
END$$
DELIMITER ;
CALL seed_upi_requests_once();
DROP PROCEDURE IF EXISTS seed_upi_requests_once;
