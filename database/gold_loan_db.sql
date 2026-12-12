-- ============================================================================
-- Gold Loan Management System - MySQL Database Schema & Seed Data
-- Database: gold_loan_db
-- Engine: InnoDB | Charset: utf8mb4
-- ============================================================================

CREATE DATABASE IF NOT EXISTS gold_loan_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gold_loan_db;

-- Drop tables in reverse dependency order for clean re-initialization
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS repayments;
DROP TABLE IF EXISTS loan_gold_items;
DROP TABLE IF EXISTS loans;
DROP TABLE IF EXISTS gold_details;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS admin;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Admin Table
-- ----------------------------------------------------------------------------
CREATE TABLE admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    role VARCHAR(30) NOT NULL DEFAULT 'BRANCH_MANAGER',
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP NULL DEFAULT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_admin_username (username),
    INDEX idx_admin_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Customers Table
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(120) NULL UNIQUE,
    address VARCHAR(300) NOT NULL,
    id_proof_type VARCHAR(40) NOT NULL DEFAULT 'AADHAAR',
    id_proof_ref VARCHAR(60) NOT NULL,
    registration_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customers_name (full_name),
    INDEX idx_customers_phone (phone),
    INDEX idx_customers_reg_date (registration_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. Gold Details Table
-- ----------------------------------------------------------------------------
CREATE TABLE gold_details (
    gold_id INT AUTO_INCREMENT PRIMARY KEY,
    gold_code VARCHAR(20) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    item_type VARCHAR(60) NOT NULL,
    description VARCHAR(255) NOT NULL,
    gross_weight DECIMAL(10,3) NOT NULL,
    net_weight DECIMAL(10,3) NOT NULL,
    purity_carats INT NOT NULL,
    purity_percentage DECIMAL(5,2) NOT NULL,
    market_price_per_gram DECIMAL(12,2) NOT NULL,
    estimated_value DECIMAL(14,2) NOT NULL,
    pledge_date DATE NOT NULL,
    status ENUM('AVAILABLE', 'PLEDGED', 'RELEASED') NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_gold_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT chk_gold_weights CHECK (gross_weight > 0 AND net_weight > 0 AND net_weight <= gross_weight),
    CONSTRAINT chk_gold_purity CHECK (purity_carats BETWEEN 1 AND 24 AND purity_percentage > 0 AND purity_percentage <= 100),
    CONSTRAINT chk_gold_price CHECK (market_price_per_gram > 0 AND estimated_value > 0),
    INDEX idx_gold_customer (customer_id),
    INDEX idx_gold_status (status),
    INDEX idx_gold_pledge_date (pledge_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Loans Table
-- ----------------------------------------------------------------------------
CREATE TABLE loans (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    loan_number VARCHAR(25) NOT NULL UNIQUE,
    customer_id INT NOT NULL,
    approved_by_admin_id INT NULL,
    total_gold_value DECIMAL(14,2) NOT NULL,
    ltv_percentage DECIMAL(5,2) NOT NULL,
    eligible_amount DECIMAL(14,2) NOT NULL,
    principal_amount DECIMAL(14,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    duration_months INT NOT NULL,
    interest_amount DECIMAL(14,2) NOT NULL,
    total_payable DECIMAL(14,2) NOT NULL,
    amount_paid DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    outstanding_balance DECIMAL(14,2) NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'ACTIVE', 'CLOSED') NOT NULL DEFAULT 'PENDING',
    application_date DATE NOT NULL,
    approval_date DATE NULL,
    disbursement_date DATE NULL,
    due_date DATE NULL,
    closed_date DATE NULL,
    remarks VARCHAR(300) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_loan_admin FOREIGN KEY (approved_by_admin_id)
        REFERENCES admin(admin_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT chk_loan_amounts CHECK (
        total_gold_value > 0
        AND principal_amount > 0
        AND interest_rate >= 0
        AND duration_months > 0
        AND total_payable >= principal_amount
        AND amount_paid >= 0
        AND outstanding_balance >= 0
    ),
    INDEX idx_loans_customer (customer_id),
    INDEX idx_loans_status (status),
    INDEX idx_loans_app_date (application_date),
    INDEX idx_loans_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4b. Loan - Gold Items Mapping Table (Supports multiple gold items per loan)
-- ----------------------------------------------------------------------------
CREATE TABLE loan_gold_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    loan_id INT NOT NULL,
    gold_id INT NOT NULL,
    pledged_value DECIMAL(14,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_loan_gold (loan_id, gold_id),
    CONSTRAINT fk_lgi_loan FOREIGN KEY (loan_id)
        REFERENCES loans(loan_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_lgi_gold FOREIGN KEY (gold_id)
        REFERENCES gold_details(gold_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    INDEX idx_lgi_gold (gold_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Repayments Table
-- ----------------------------------------------------------------------------
CREATE TABLE repayments (
    repayment_id INT AUTO_INCREMENT PRIMARY KEY,
    transaction_id VARCHAR(30) NOT NULL UNIQUE,
    loan_id INT NOT NULL,
    customer_id INT NOT NULL,
    recorded_by_admin_id INT NULL,
    amount_paid DECIMAL(14,2) NOT NULL,
    balance_before DECIMAL(14,2) NOT NULL,
    balance_after DECIMAL(14,2) NOT NULL,
    payment_mode ENUM('CASH', 'UPI', 'BANK_TRANSFER', 'CHEQUE', 'CARD') NOT NULL DEFAULT 'CASH',
    reference_note VARCHAR(200) NULL,
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_repayment_loan FOREIGN KEY (loan_id)
        REFERENCES loans(loan_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_repayment_customer FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_repayment_admin FOREIGN KEY (recorded_by_admin_id)
        REFERENCES admin(admin_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT chk_repayment_amount CHECK (amount_paid > 0 AND balance_after >= 0 AND balance_before >= balance_after),
    INDEX idx_repayments_loan (loan_id),
    INDEX idx_repayments_customer (customer_id),
    INDEX idx_repayments_date (payment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- Sample Seed Data
-- Default Admin Credentials:
--   Username: admin
--   Password: Admin@123 (stored as BCrypt hash)
--   Username: manager
--   Password: Manager@123 (stored as BCrypt hash)
-- ============================================================================

INSERT INTO admin (admin_id, username, password_hash, full_name, email, role, is_active) VALUES
(1, 'admin', '$2a$12$/Y/RxOuhPi4j1apVEhwRH.RJNB5H9mPWztrU7EEB5OhJUHWNYJeNK', 'Rakesh M.', 'admin@aurumbank.in', 'CHIEF_MANAGER', 1),
(2, 'manager', '$2a$12$dBhPH9wZhKoob9xOhI9PReh3v.Y8o6deE3Cvl6e9Abm..fhWLBBeC', 'Ananya Deshmukh', 'manager@aurumbank.in', 'LOAN_OFFICER', 1);

-- Customers
INSERT INTO customers (customer_id, customer_code, full_name, date_of_birth, gender, phone, email, address, id_proof_type, id_proof_ref, registration_date) VALUES
(1,  'CUST-1001', 'Pandiarajan',     '1988-05-14', 'MALE', '9876543210', 'pandiarajan@example.com',    '42 MG Road, Indiranagar, Bengaluru, Karnataka 560038',      'AADHAAR',  'AADHAAR-XXXX-4821', '2026-08-12'),
(2,  'CUST-1002', 'Iyyapan',         '1991-11-23', 'MALE', '9845012345', 'iyyapan@example.com',        '18 Panampilly Nagar, Kochi, Kerala 682036',                 'AADHAAR',  'AADHAAR-XXXX-7193', '2026-09-03'),
(3,  'CUST-1003', 'Vadakku Praveen', '1982-02-09', 'MALE', '9765432109', 'vadakku.praveen@example.com','74 Law College Road, Pune, Maharashtra 411004',             'PAN',      'PAN-XXXX-892K',     '2026-09-19'),
(4,  'CUST-1004', 'Anbu',            '1994-07-30', 'MALE', '9900112233', 'anbu@example.com',           '112 Besant Nagar, Chennai, Tamil Nadu 600090',              'AADHAAR',  'AADHAAR-XXXX-3350', '2026-10-08'),
(5,  'CUST-1005', 'Rakesh',          '1979-12-17', 'MALE', '9811223344', 'rakesh@example.com',         '205 Jubilee Hills, Hyderabad, Telangana 500033',            'PASSPORT', 'PASS-XXXX-6641',    '2026-11-15'),
(6,  'CUST-1006', 'Pacha Girish',    '1992-04-18', 'MALE', '9898765432', 'pacha.girish@example.com',   '88 MG Road, Kochi, Kerala 682016',                          'AADHAAR',  'AADHAAR-XXXX-9911', '2026-11-22'),
(7,  'CUST-1007', 'Palani',          '1990-03-11', 'MALE', '9840112207', 'palani@example.com',         '14 Anna Salai, Teynampet, Chennai, Tamil Nadu 600018',      'AADHAAR',  'AADHAAR-XXXX-7007', '2026-12-01'),
(8,  'CUST-1008', 'Rafie',           '1991-06-22', 'MALE', '9840112208', 'rafie@example.com',          '29 West Masi Street, Madurai, Tamil Nadu 625001',           'AADHAAR',  'AADHAAR-XXXX-7008', '2026-12-02'),
(9,  'CUST-1009', 'Sheru Bhai',      '1987-09-05', 'MALE', '9840112209', 'sheru.bhai@example.com',     '51 Gandhipuram Cross Cut Rd, Coimbatore, Tamil Nadu 641012','PAN',      'PAN-XXXX-7009B',    '2026-12-04'),
(10, 'CUST-1010', 'Vetrivel',        '1993-01-19', 'MALE', '9840112210', 'vetrivel@example.com',       '88 Thillai Nagar Main Rd, Tiruchirappalli, Tamil Nadu 620018','AADHAAR','AADHAAR-XXXX-7010', '2026-12-05'),
(11, 'CUST-1011', 'Topper Praveen',  '1995-08-14', 'MALE', '9840112211', 'topper.praveen@example.com', '12 Fairlands Main Rd, Salem, Tamil Nadu 636016',            'AADHAAR',  'AADHAAR-XXXX-7011', '2026-12-06'),
(12, 'CUST-1012', 'REC Raja',        '1989-11-27', 'MALE', '9840112212', 'rec.raja@example.com',       '73 Palayamkottai High Rd, Tirunelveli, Tamil Nadu 627002',  'PAN',      'PAN-XXXX-7012R',    '2026-12-07'),
(13, 'CUST-1013', 'Bullet Pandi',    '1986-04-03', 'MALE', '9840112213', 'bullet.pandi@example.com',   '36 OMR Navalur, Chengalpattu, Tamil Nadu 600130',           'AADHAAR',  'AADHAAR-XXXX-7013', '2026-12-08'),
(14, 'CUST-1014', 'Poona Mani',      '1992-10-30', 'MALE', '9840112214', 'poona.mani@example.com',     '104 Avinashi Road, Peelamedu, Coimbatore, Tamil Nadu 641004','AADHAAR','AADHAAR-XXXX-7014', '2026-12-09');

-- Gold Details
-- Purity mapping: 24K=100.00%, 22K=91.67%, 20K=83.33%, 18K=75.00%
-- Formula: estimated_value = ROUND(net_weight * market_price_per_gram * (purity_percentage / 100), 2)
INSERT INTO gold_details (gold_id, gold_code, customer_id, item_type, description, gross_weight, net_weight, purity_carats, purity_percentage, market_price_per_gram, estimated_value, pledge_date, status) VALUES
(1, 'GLD-2001', 1, 'Necklace', '22K Traditional Temple Gold Haram', 42.500, 40.000, 22, 91.67, 7600.00, 278676.80, '2026-08-15', 'PLEDGED'),
(2, 'GLD-2002', 1, 'Bangles', 'Pair of 22K Gold Carved Bangles', 24.000, 23.500, 22, 91.67, 7600.00, 163722.62, '2026-08-15', 'PLEDGED'),
(3, 'GLD-2003', 2, 'Chain', '22K Rope Gold Chain with Hallmark', 30.200, 30.000, 22, 91.67, 7600.00, 209007.60, '2026-09-05', 'PLEDGED'),
(4, 'GLD-2004', 3, 'Gold Coin', '24K 50g Sovereign Mint Gold Bar', 50.000, 50.000, 24, 100.00, 7700.00, 385000.00, '2026-09-20', 'RELEASED'),
(5, 'GLD-2005', 4, 'Bridal Set', '22K Kemp Choker and Jhumka Set', 36.800, 34.000, 22, 91.67, 7800.00, 243108.84, '2026-11-28', 'PLEDGED'),
(6, 'GLD-2006', 5, 'Ring', '18K Solitaire Band (Gold Weight Only)', 14.500, 12.000, 18, 75.00, 7800.00, 70200.00, '2026-12-01', 'AVAILABLE'),
(7, 'GLD-2007', 5, 'Bracelet', '22K Heavy Men Kada Bracelet', 28.500, 28.000, 22, 91.67, 7800.00, 200207.28, '2026-12-02', 'AVAILABLE');

-- Loans (Simple Interest = P * R * (months / 12) / 100)
INSERT INTO loans (loan_id, loan_number, customer_id, approved_by_admin_id, total_gold_value, ltv_percentage, eligible_amount, principal_amount, interest_rate, duration_months, interest_amount, total_payable, amount_paid, outstanding_balance, status, application_date, approval_date, disbursement_date, due_date, closed_date, remarks) VALUES
(1, 'GL-2026-0001', 1, 1, 442399.42, 75.00, 331799.57, 300000.00, 10.50, 12, 31500.00, 331500.00, 110000.00, 221500.00, 'ACTIVE', '2026-08-15', '2026-08-15', '2026-08-15', '2027-08-15', NULL, 'Approved against 22K necklace and bangles'),
(2, 'GL-2026-0002', 2, 1, 209007.60, 75.00, 156755.70, 140000.00, 11.00, 6, 7700.00, 147700.00, 47700.00, 100000.00, 'ACTIVE', '2026-09-05', '2026-09-06', '2026-09-06', '2027-03-06', NULL, 'Short-term working capital gold loan'),
(3, 'GL-2026-0003', 3, 1, 385000.00, 75.00, 288750.00, 250000.00, 9.60, 12, 24000.00, 274000.00, 274000.00, 0.00, 'CLOSED', '2026-09-20', '2026-09-20', '2026-09-20', '2027-09-20', '2026-11-25', 'Closed early with full repayment'),
(4, 'GL-2026-0004', 4, NULL, 243108.84, 75.00, 182331.63, 160000.00, 10.00, 12, 16000.00, 176000.00, 0.00, 176000.00, 'PENDING', '2026-11-28', NULL, NULL, NULL, NULL, 'Awaiting branch manager sanction');

-- Loan Gold Items mapping
INSERT INTO loan_gold_items (loan_id, gold_id, pledged_value) VALUES
(1, 1, 278676.80),
(1, 2, 163722.62),
(2, 3, 209007.60),
(3, 4, 385000.00),
(4, 5, 243108.84);

-- Repayments
INSERT INTO repayments (repayment_id, transaction_id, loan_id, customer_id, recorded_by_admin_id, amount_paid, balance_before, balance_after, payment_mode, reference_note, payment_date) VALUES
(1, 'TXN-20260915-0001', 1, 1, 1, 60000.00, 331500.00, 271500.00, 'UPI', 'First monthly installment via NEFT/UPI', '2026-09-15 11:20:00'),
(2, 'TXN-20261015-0002', 1, 1, 1, 50000.00, 271500.00, 221500.00, 'BANK_TRANSFER', 'Second installment cleared', '2026-10-15 15:45:00'),
(3, 'TXN-20261006-0003', 2, 2, 1, 27700.00, 147700.00, 120000.00, 'CASH', 'Counter cash deposit', '2026-10-06 10:15:00'),
(4, 'TXN-20261106-0004', 2, 2, 1, 20000.00, 120000.00, 100000.00, 'UPI', 'UPI transfer ref #88231', '2026-11-06 16:30:00'),
(5, 'TXN-20261020-0005', 3, 3, 1, 124000.00, 274000.00, 150000.00, 'BANK_TRANSFER', 'Part closure payment', '2026-10-20 12:05:00'),
(6, 'TXN-20261125-0006', 3, 3, 1, 150000.00, 150000.00, 0.00, 'BANK_TRANSFER', 'Final full settlement and gold release', '2026-11-25 14:10:00');
