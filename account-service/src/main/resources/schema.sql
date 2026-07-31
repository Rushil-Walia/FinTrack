CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id BIGINT NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance DOUBLE DEFAULT 0.0,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    created_date TIMESTAMP,
    last_modified_date TIMESTAMP
);
