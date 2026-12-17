CREATE DATABASE IF NOT EXISTS bank_management_system;
USE bank_management_system;

CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(30) PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    address VARCHAR(200) NOT NULL
);

CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'CUSTOMER') NOT NULL,
    customer_id VARCHAR(30) NULL,
    CONSTRAINT fk_users_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    customer_id VARCHAR(30) NOT NULL,
    account_type ENUM('SAVINGS', 'CHECKING') NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    status ENUM('ACTIVE', 'FROZEN', 'CLOSED') NOT NULL DEFAULT 'ACTIVE',
    interest_rate DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    overdraft_limit DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    overdraft_fee DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_IN', 'TRANSFER_OUT') NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    related_account VARCHAR(20) NULL,
    transfer_reference VARCHAR(50) NULL,
    amount DECIMAL(15, 2) NOT NULL,
    resulting_balance DECIMAL(15, 2) NOT NULL,
    transaction_time DATETIME(6) NOT NULL,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE RESTRICT
);

-- Default administrator login (username: admin, password: admin123)
INSERT IGNORE INTO users (username, password_hash, role, customer_id)
VALUES ('admin', 'admin123', 'ADMIN', NULL);