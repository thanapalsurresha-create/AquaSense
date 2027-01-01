CREATE DATABASE IF NOT EXISTS aquasense;
USE aquasense;

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('HOUSEHOLD', 'ADMIN') NOT NULL DEFAULT 'HOUSEHOLD',
    household_size INT DEFAULT 1,
    state VARCHAR(50),
    baseline_usage DECIMAL(10,2) DEFAULT 0,
    baseline_month DATE NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE meter_readings (
    reading_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    reading_date DATE NOT NULL,
    reading_value DECIMAL(10,2) NOT NULL,
    note VARCHAR(255),
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE tariff_rates (
    tariff_id INT AUTO_INCREMENT PRIMARY KEY,
    state VARCHAR(50) NOT NULL,
    min_usage DECIMAL(10,2) NOT NULL,
    max_usage DECIMAL(10,2),
    rate_per_m3 DECIMAL(6,2) NOT NULL,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE alerts (
    alert_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    alert_date DATE NOT NULL,
    projected_usage DECIMAL(10,2) NOT NULL,
    last_month_usage DECIMAL(10,2) NOT NULL,
    message VARCHAR(255),
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

INSERT INTO users (full_name, email, password, role, household_size, state, baseline_usage, baseline_month) VALUES
('System Admin', 'admin@aquasense.com', 'admin123', 'ADMIN', 1, 'Melaka', 0, NULL),
('Demo Household', 'user@aquasense.com', 'user123', 'HOUSEHOLD', 4, 'Melaka', 23.00, '2026-11-01');

-- Melaka domestic tariff, Syarikat Air Melaka Berhad (SAMB), from 1 Aug 2025
-- (minimum charge RM9.40 per month is in BillCalculator.MELAKA_MINIMUM_CHARGE)
INSERT INTO tariff_rates (state, min_usage, max_usage, rate_per_m3) VALUES
('Melaka', 0, 20, 0.94),
('Melaka', 20, 35, 1.69),
('Melaka', 35, NULL, 2.26);

INSERT INTO meter_readings (user_id, reading_date, reading_value, note) VALUES
(2, '2026-09-30', 1222.00, 'Monthly reading'),
(2, '2026-10-31', 1247.00, 'Monthly reading'),
(2, '2026-11-30', 1270.00, 'Monthly reading'),
(2, '2026-12-03', 1274.00, 'Weekly check');