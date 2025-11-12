-- ============================================================================
-- Banking Management System - Database Schema
-- Version: 1.0.0
-- Author: Your Name
-- Description: Complete database schema for banking management system
-- ============================================================================

-- Drop existing database if exists (CAUTION: This will delete all data!)
-- DROP DATABASE IF EXISTS banking_system;

-- Create Database
CREATE DATABASE IF NOT EXISTS banking_system
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Use the database
USE banking_system;

-- ============================================================================
-- TABLE: customers
-- Description: Stores customer personal information
-- ============================================================================
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15),
    address VARCHAR(255),
    date_of_birth DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Indexes for faster queries
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_full_name (first_name, last_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: accounts
-- Description: Stores bank account information
-- ============================================================================
CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id INT NOT NULL,
    account_type ENUM('SAVINGS', 'CURRENT', 'FIXED_DEPOSIT') NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00 NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE', 'CLOSED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key constraint
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    -- Indexes for faster queries
    INDEX idx_account_number (account_number),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_account_type (account_type),
    
    -- Constraint: Balance cannot be negative
    CONSTRAINT chk_balance CHECK (balance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: transactions
-- Description: Stores all transaction records
-- ============================================================================
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_reference VARCHAR(50) UNIQUE NOT NULL,
    account_id INT NOT NULL,
    transaction_type ENUM('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    balance_before DECIMAL(15, 2) NOT NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    to_account_id INT,
    description VARCHAR(255),
    status ENUM('PENDING', 'COMPLETED', 'FAILED', 'ROLLED_BACK') DEFAULT 'PENDING',
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_by VARCHAR(50),
    
    -- Foreign key constraints
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    FOREIGN KEY (to_account_id) REFERENCES accounts(account_id) 
        ON DELETE SET NULL 
        ON UPDATE CASCADE,
    
    -- Indexes for faster queries
    INDEX idx_account_id (account_id),
    INDEX idx_transaction_date (transaction_date),
    INDEX idx_transaction_reference (transaction_reference),
    INDEX idx_transaction_type (transaction_type),
    INDEX idx_status (status),
    INDEX idx_to_account_id (to_account_id),
    
    -- Constraint: Amount must be positive
    CONSTRAINT chk_amount CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: transaction_locks
-- Description: Used for concurrency control during transactions
-- ============================================================================
CREATE TABLE IF NOT EXISTS transaction_locks (
    lock_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL UNIQUE,
    locked_by VARCHAR(100),
    locked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraint
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    -- Index
    INDEX idx_locked_at (locked_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: users
-- Description: System users for authentication
-- ============================================================================
CREATE TABLE IF NOT EXISTS users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    user_role ENUM('ADMIN', 'CUSTOMER', 'TELLER') DEFAULT 'CUSTOMER',
    customer_id INT,
    is_active BOOLEAN DEFAULT TRUE,
    last_login TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key constraint
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) 
        ON DELETE SET NULL 
        ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_username (username),
    INDEX idx_customer_id (customer_id),
    INDEX idx_user_role (user_role),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: user_sessions
-- Description: Tracks active user sessions
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_sessions (
    session_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    session_token VARCHAR(100) UNIQUE NOT NULL,
    ip_address VARCHAR(45),
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    
    -- Foreign key constraint
    FOREIGN KEY (user_id) REFERENCES users(user_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_session_token (session_token),
    INDEX idx_user_id (user_id),
    INDEX idx_is_active (is_active),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: user_activity_log
-- Description: Audit trail for user activities
-- ============================================================================
CREATE TABLE IF NOT EXISTS user_activity_log (
    activity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    description TEXT,
    ip_address VARCHAR(45),
    activity_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign key constraint
    FOREIGN KEY (user_id) REFERENCES users(user_id) 
        ON DELETE CASCADE 
        ON UPDATE CASCADE,
    
    -- Indexes
    INDEX idx_user_id (user_id),
    INDEX idx_activity_time (activity_time),
    INDEX idx_activity_type (activity_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: audit_logs
-- Description: System-wide audit logs
-- ============================================================================
CREATE TABLE IF NOT EXISTS audit_logs (
    log_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    entity_type VARCHAR(50) NOT NULL,
    entity_id INT NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    performed_by VARCHAR(50),
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_performed_at (performed_at),
    INDEX idx_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- VIEWS: For convenient data access
-- ============================================================================

-- View: account_summary
-- Description: Shows account details with customer information
CREATE OR REPLACE VIEW account_summary AS
SELECT 
    a.account_id,
    a.account_number,
    a.account_type,
    a.balance,
    a.status,
    a.created_at AS account_created_at,
    c.customer_id,
    CONCAT(c.first_name, ' ', c.last_name) AS customer_name,
    c.email AS customer_email,
    c.phone AS customer_phone,
    COUNT(DISTINCT t.transaction_id) AS total_transactions,
    COALESCE(SUM(CASE WHEN t.transaction_type = 'DEPOSIT' THEN t.amount ELSE 0 END), 0) AS total_deposits,
    COALESCE(SUM(CASE WHEN t.transaction_type = 'WITHDRAWAL' THEN t.amount ELSE 0 END), 0) AS total_withdrawals
FROM accounts a
JOIN customers c ON a.customer_id = c.customer_id
LEFT JOIN transactions t ON a.account_id = t.account_id AND t.status = 'COMPLETED'
GROUP BY 
    a.account_id, a.account_number, a.account_type, a.balance, a.status, 
    a.created_at, c.customer_id, c.first_name, c.last_name, c.email, c.phone;

-- View: recent_transactions
-- Description: Shows recent transactions with account and customer details
CREATE OR REPLACE VIEW recent_transactions AS
SELECT 
    t.transaction_id,
    t.transaction_reference,
    t.transaction_type,
    t.amount,
    t.status,
    t.transaction_date,
    t.description,
    a.account_number AS from_account,
    CONCAT(c.first_name, ' ', c.last_name) AS customer_name,
    c.email AS customer_email,
    CASE 
        WHEN t.to_account_id IS NOT NULL THEN a2.account_number 
        ELSE NULL 
    END AS to_account,
    t.balance_after
FROM transactions t
JOIN accounts a ON t.account_id = a.account_id
JOIN customers c ON a.customer_id = c.customer_id
LEFT JOIN accounts a2 ON t.to_account_id = a2.account_id
ORDER BY t.transaction_date DESC
LIMIT 100;

-- View: user_info_view
-- Description: Shows user information with linked customer details
CREATE OR REPLACE VIEW user_info_view AS
SELECT 
    u.user_id,
    u.username,
    u.user_role,
    u.is_active,
    u.last_login,
    u.created_at AS user_created_at,
    c.customer_id,
    CONCAT(c.first_name, ' ', c.last_name) AS full_name,
    c.email,
    c.phone,
    c.address
FROM users u
LEFT JOIN customers c ON u.customer_id = c.customer_id;

-- View: daily_transaction_summary
-- Description: Summary of transactions by date
CREATE OR REPLACE VIEW daily_transaction_summary AS
SELECT 
    DATE(transaction_date) AS transaction_day,
    COUNT(*) AS total_transactions,
    SUM(CASE WHEN transaction_type = 'DEPOSIT' THEN 1 ELSE 0 END) AS deposits_count,
    SUM(CASE WHEN transaction_type = 'WITHDRAWAL' THEN 1 ELSE 0 END) AS withdrawals_count,
    SUM(CASE WHEN transaction_type = 'TRANSFER' THEN 1 ELSE 0 END) AS transfers_count,
    SUM(CASE WHEN transaction_type = 'DEPOSIT' THEN amount ELSE 0 END) AS total_deposits,
    SUM(CASE WHEN transaction_type = 'WITHDRAWAL' THEN amount ELSE 0 END) AS total_withdrawals,
    SUM(CASE WHEN transaction_type = 'TRANSFER' THEN amount ELSE 0 END) AS total_transfers
FROM transactions
WHERE status = 'COMPLETED'
GROUP BY DATE(transaction_date)
ORDER BY transaction_day DESC;

-- ============================================================================
-- SAMPLE DATA: Initial data for testing
-- ============================================================================

-- Insert Sample Customers
INSERT INTO customers (first_name, last_name, email, phone, address, date_of_birth) VALUES
('John', 'Doe', 'john.doe@email.com', '1234567890', '123 Main St, New York, NY 10001', '1990-05-15'),
('Jane', 'Smith', 'jane.smith@email.com', '9876543210', '456 Oak Ave, Los Angeles, CA 90001', '1985-08-22'),
('Robert', 'Johnson', 'robert.j@email.com', '5551234567', '789 Pine Rd, Chicago, IL 60601', '1992-11-30'),
('Emily', 'Williams', 'emily.w@email.com', '5559876543', '321 Elm St, Houston, TX 77001', '1988-03-12'),
('Michael', 'Brown', 'michael.b@email.com', '5556543210', '654 Maple Dr, Phoenix, AZ 85001', '1995-07-25');

-- Insert Sample Accounts
INSERT INTO accounts (account_number, customer_id, account_type, balance, status) VALUES
('ACC1001', 1, 'SAVINGS', 50000.00, 'ACTIVE'),
('ACC1002', 1, 'CURRENT', 25000.00, 'ACTIVE'),
('ACC1003', 2, 'SAVINGS', 100000.00, 'ACTIVE'),
('ACC1004', 3, 'CURRENT', 75000.00, 'ACTIVE'),
('ACC1005', 4, 'SAVINGS', 150000.00, 'ACTIVE'),
('ACC1006', 5, 'FIXED_DEPOSIT', 200000.00, 'ACTIVE');

-- Insert Sample Users
-- Note: In production, passwords should be properly hashed
INSERT INTO users (username, password_hash, user_role, customer_id, is_active) VALUES
('admin', 'admin123', 'ADMIN', NULL, TRUE),
('john_doe', 'password123', 'CUSTOMER', 1, TRUE),
('jane_smith', 'password123', 'CUSTOMER', 2, TRUE),
('robert_j', 'password123', 'CUSTOMER', 3, TRUE),
('teller1', 'teller123', 'TELLER', NULL, TRUE),
('teller2', 'teller123', 'TELLER', NULL, TRUE);

-- Insert Sample Transactions (for transaction history)
INSERT INTO transactions (transaction_reference, account_id, transaction_type, amount, balance_before, balance_after, description, status, processed_by) VALUES
('TXN001', 1, 'DEPOSIT', 10000.00, 40000.00, 50000.00, 'Initial deposit', 'COMPLETED', 'system'),
('TXN002', 2, 'DEPOSIT', 25000.00, 0.00, 25000.00, 'Account opening', 'COMPLETED', 'system'),
('TXN003', 3, 'DEPOSIT', 100000.00, 0.00, 100000.00, 'Initial deposit', 'COMPLETED', 'system'),
('TXN004', 4, 'DEPOSIT', 75000.00, 0.00, 75000.00, 'Business deposit', 'COMPLETED', 'system'),
('TXN005', 1, 'WITHDRAWAL', 5000.00, 50000.00, 45000.00, 'ATM withdrawal', 'COMPLETED', 'john_doe'),
('TXN006', 3, 'WITHDRAWAL', 15000.00, 100000.00, 85000.00, 'Cash withdrawal', 'COMPLETED', 'jane_smith');

-- ============================================================================
-- STORED PROCEDURES: Common database operations
-- ============================================================================

-- Procedure: Get account balance
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS GetAccountBalance(IN acc_num VARCHAR(20))
BEGIN
    SELECT account_number, balance, status
    FROM accounts
    WHERE account_number = acc_num;
END //
DELIMITER ;

-- Procedure: Get transaction history
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS GetTransactionHistory(
    IN acc_num VARCHAR(20),
    IN limit_count INT
)
BEGIN
    SELECT 
        t.transaction_reference,
        t.transaction_type,
        t.amount,
        t.balance_after,
        t.description,
        t.status,
        t.transaction_date
    FROM transactions t
    JOIN accounts a ON t.account_id = a.account_id
    WHERE a.account_number = acc_num
    ORDER BY t.transaction_date DESC
    LIMIT limit_count;
END //
DELIMITER ;

-- Procedure: Get customer accounts
DELIMITER //
CREATE PROCEDURE IF NOT EXISTS GetCustomerAccounts(IN cust_id INT)
BEGIN
    SELECT 
        account_id,
        account_number,
        account_type,
        balance,
        status,
        created_at
    FROM accounts
    WHERE customer_id = cust_id
    ORDER BY created_at DESC;
END //
DELIMITER ;

-- ============================================================================
-- TRIGGERS: Automatic operations
-- ============================================================================

-- Trigger: Update account balance after transaction
DELIMITER //
CREATE TRIGGER IF NOT EXISTS after_transaction_insert
AFTER INSERT ON transactions
FOR EACH ROW
BEGIN
    IF NEW.status = 'COMPLETED' THEN
        -- Log to audit_logs
        INSERT INTO audit_logs (entity_type, entity_id, action, new_value, performed_by)
        VALUES ('TRANSACTION', NEW.transaction_id, 'INSERT', 
                CONCAT('Amount: ', NEW.amount, ', Type: ', NEW.transaction_type), 
                NEW.processed_by);
    END IF;
END //
DELIMITER ;

-- Trigger: Log account updates
DELIMITER //
CREATE TRIGGER IF NOT EXISTS after_account_update
AFTER UPDATE ON accounts
FOR EACH ROW
BEGIN
    INSERT INTO audit_logs (entity_type, entity_id, action, old_value, new_value, performed_by)
    VALUES ('ACCOUNT', NEW.account_id, 'UPDATE',
            CONCAT('Balance: ', OLD.balance, ', Status: ', OLD.status),
            CONCAT('Balance: ', NEW.balance, ', Status: ', NEW.status),
            USER());
END //
DELIMITER ;

DELIMITER ;

-- ============================================================================
-- VERIFICATION QUERIES
-- ============================================================================

-- Display all tables
SHOW TABLES;

-- Display table structures
DESCRIBE customers;
DESCRIBE accounts;
DESCRIBE transactions;
DESCRIBE users;

-- Display sample data
SELECT 'Customers:' AS Info;
SELECT * FROM customers;

SELECT 'Accounts:' AS Info;
SELECT * FROM accounts;

SELECT 'Users:' AS Info;
SELECT * FROM users;

SELECT 'Account Summary View:' AS Info;
SELECT * FROM account_summary;

-- Display statistics
SELECT 
    'Database Statistics' AS Info,
    (SELECT COUNT(*) FROM customers) AS Total_Customers,
    (SELECT COUNT(*) FROM accounts) AS Total_Accounts,
    (SELECT COUNT(*) FROM transactions) AS Total_Transactions,
    (SELECT COUNT(*) FROM users) AS Total_Users,
    (SELECT SUM(balance) FROM accounts WHERE status = 'ACTIVE') AS Total_Bank_Balance;

-- ============================================================================
-- END OF SCHEMA
-- ============================================================================

-- Success message
SELECT '✅ Banking System Database Schema Created Successfully!' AS Status;
SELECT 'Database: banking_system' AS Info;
SELECT 'Tables: 8 tables created' AS Info;
SELECT 'Views: 4 views created' AS Info;
SELECT 'Sample Data: Inserted successfully' AS Info;
SELECT 'Ready to use!' AS Info;