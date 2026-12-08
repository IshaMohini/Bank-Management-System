-- ============================================================================
-- Bank Management System - MySQL Database Schema & Sample Data
-- Compatible with MySQL 8.0+ and MySQL Workbench
-- ============================================================================

CREATE DATABASE IF NOT EXISTS bank_management_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bank_management_db;

-- Drop tables in reverse dependency order for clean re-initialization
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS credentials;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS customers;

-- ============================================================================
-- 1. Customers Table: Stores personal and KYC details
-- ============================================================================
CREATE TABLE customers (
    customer_id      VARCHAR(20)  PRIMARY KEY,
    full_name        VARCHAR(100) NOT NULL,
    date_of_birth    DATE         NOT NULL,
    gender           VARCHAR(15)  NOT NULL,
    phone            VARCHAR(15)  NOT NULL UNIQUE,
    email            VARCHAR(100) NOT NULL UNIQUE,
    address          VARCHAR(255) NOT NULL,
    id_proof_type    VARCHAR(40)  NOT NULL,
    id_proof_number  VARCHAR(40)  NOT NULL UNIQUE,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================================================
-- 2. Accounts Table: Stores bank account numbers, customer link, and balance
-- ============================================================================
CREATE TABLE accounts (
    account_number   VARCHAR(20)    PRIMARY KEY,
    customer_id      VARCHAR(20)    NOT NULL,
    account_type     VARCHAR(20)    NOT NULL DEFAULT 'SAVINGS',
    balance          DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status           VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',
    opened_at        TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_accounts_balance CHECK (balance >= 0.00),
    CONSTRAINT chk_accounts_type CHECK (account_type IN ('SAVINGS', 'CURRENT')),
    CONSTRAINT chk_accounts_status CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))
) ENGINE=InnoDB;

-- ============================================================================
-- 3. Credentials Table: Stores login identifiers and salted SHA-256 PIN hashes
-- ============================================================================
CREATE TABLE credentials (
    credential_id    INT          AUTO_INCREMENT PRIMARY KEY,
    customer_id      VARCHAR(20)  NOT NULL UNIQUE,
    account_number   VARCHAR(20)  NOT NULL UNIQUE,
    pin_hash         VARCHAR(128) NOT NULL,
    pin_salt         VARCHAR(64)  NOT NULL,
    updated_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_credentials_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_credentials_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 4. Transactions Table: Stores immutable deposit and withdrawal records
-- ============================================================================
CREATE TABLE transactions (
    transaction_id   BIGINT         AUTO_INCREMENT PRIMARY KEY,
    reference_no     VARCHAR(32)    NOT NULL UNIQUE,
    account_number   VARCHAR(20)    NOT NULL,
    transaction_type VARCHAR(20)    NOT NULL,
    amount           DECIMAL(15, 2) NOT NULL,
    balance_after    DECIMAL(15, 2) NOT NULL,
    description      VARCHAR(255)   NOT NULL,
    transaction_date TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT chk_transactions_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL')),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0.00),
    CONSTRAINT chk_transactions_balance_after CHECK (balance_after >= 0.00)
) ENGINE=InnoDB;

-- Helpful indexes for fast mini statement lookups
CREATE INDEX idx_transactions_account_date
    ON transactions (account_number, transaction_date DESC);

-- ============================================================================
-- Sample Data for Testing & Interview Demonstration
-- ============================================================================
-- Sample User 1: Customer ID = CUST1001 | Account = ACC1000001 | PIN = 1234
-- Sample User 2: Customer ID = CUST1002 | Account = ACC1000002 | PIN = 5678
-- (PINs are stored using SHA-256(salt + ":" + pin) matching SecurityUtil.java)
-- ============================================================================

INSERT INTO customers (customer_id, full_name, date_of_birth, gender, phone, email, address, id_proof_type, id_proof_number)
VALUES
    ('CUST1001', 'Aarav Sharma', '1999-05-14', 'Male', '9876543210', 'aarav.sharma@example.com', '42 MG Road, Bengaluru, Karnataka', 'Aadhaar', 'AADHAAR-1001-2001'),
    ('CUST1002', 'Priya Verma',  '2001-09-22', 'Female', '9123456780', 'priya.verma@example.com', '18 Park Street, Kolkata, West Bengal', 'PAN', 'PANPV9081K');

INSERT INTO accounts (account_number, customer_id, account_type, balance, status)
VALUES
    ('ACC1000001', 'CUST1001', 'SAVINGS', 25500.00, 'ACTIVE'),
    ('ACC1000002', 'CUST1002', 'CURRENT', 48000.00, 'ACTIVE');

-- Salt & SHA-256 hashes computed with SecurityUtil.hashPin(pin, salt):
-- CUST1001: salt = "bank_demo_salt_01", PIN = "1234"
-- CUST1002: salt = "bank_demo_salt_02", PIN = "5678"
INSERT INTO credentials (customer_id, account_number, pin_hash, pin_salt)
VALUES
    ('CUST1001', 'ACC1000001', '4824419264fe67f326e991ec2362ab72c902a116a1db05dd7d4f45e47b27fa0e', 'bank_demo_salt_01'),
    ('CUST1002', 'ACC1000002', 'b4d416741803c17290ca2f868fbe0fc81afdc47cf949b66ed07c3fd8085526fe', 'bank_demo_salt_02');

INSERT INTO transactions (reference_no, account_number, transaction_type, amount, balance_after, description, transaction_date)
VALUES
    ('TXN202601010001', 'ACC1000001', 'DEPOSIT',    20000.00, 20000.00, 'Initial Account Opening Deposit', '2026-12-01 10:15:00'),
    ('TXN202601010002', 'ACC1000001', 'DEPOSIT',     8000.00, 28000.00, 'Cash Deposit at Branch Counter',  '2026-12-03 14:20:00'),
    ('TXN202601010003', 'ACC1000001', 'WITHDRAWAL',  2500.00, 25500.00, 'ATM Cash Withdrawal',             '2026-12-05 18:45:00'),
    ('TXN202601020001', 'ACC1000002', 'DEPOSIT',    50000.00, 50000.00, 'Initial Account Opening Deposit', '2026-12-02 11:00:00'),
    ('TXN202601020002', 'ACC1000002', 'WITHDRAWAL',  2000.00, 48000.00, 'ATM Cash Withdrawal',             '2026-12-06 09:30:00');
