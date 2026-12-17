CREATE DATABASE IF NOT EXISTS banking_db;
USE banking_db;
CREATE TABLE IF NOT EXISTS customers (
customer_id INT AUTO_INCREMENT KEY,
customer_name VARCHAR(100) NOT NULL,
email VARCHAR(100) UNIQUE NOT NULL,
phone VARCHAR(15) NOT NULL
)AUTO_INCREMENT = 1000000;

CREATE TABLE IF NOT EXISTS accounts (
account_number BIGINT AUTO_INCREMENT PRIMARY KEY,
customer_id INT NOT NULL,
account_type ENUM ('Savings', 'Current') NOT NULL,
balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
created_date DATE NOT NULL,
FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
)AUTO_INCREMENT = 1000000;


CREATE TABLE IF NOT EXISTS transactions(
transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
account_number BIGINT NOT NULL,
transaction_type ENUM ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER') NOT NULL,
amount DECIMAL(12,2) NOT NULL,
transaction_reference VARCHAR(50) NOT NULL,
transaction_date TIMESTAMP NOT NULL, 
FOREIGN KEY (account_number) REFERENCES accounts(account_number)
);