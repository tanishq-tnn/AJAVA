CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

CREATE TABLE IF NOT EXISTS accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(20) NOT NULL,
    created_date DATE NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT NOT NULL,
    txn_type VARCHAR(10) NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    txn_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(200),
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
) ENGINE=InnoDB;

CREATE INDEX idx_transactions_account_date ON transactions(account_id, txn_date);

-- Optional sample accounts; run only once (emails must remain unique).
-- INSERT INTO accounts (account_holder, email, balance, account_type, created_date)
-- VALUES ('Aarav Mehta', 'aarav@example.com', 15000.00, 'Savings', CURRENT_DATE),
--        ('Anaya Shah', 'anaya@example.com', 10000.00, 'Current', CURRENT_DATE);
