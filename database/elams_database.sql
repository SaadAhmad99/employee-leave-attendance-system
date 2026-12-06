
-- =====================================================
-- Employee Leave and Attendance Management System
-- Database Schema and Demonstration Data
-- =====================================================

CREATE DATABASE IF NOT EXISTS employee_leave_attendance;

USE employee_leave_attendance;

-- =====================================================
-- 1. EMPLOYEES
-- =====================================================

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department VARCHAR(100),
    joining_date DATE NOT NULL,
    monthly_salary DECIMAL(12,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- =====================================================
-- 2. LEAVE TYPES
-- =====================================================

CREATE TABLE IF NOT EXISTS leave_types (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

-- =====================================================
-- 3. USERS
-- =====================================================

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    employee_id BIGINT UNIQUE,

    CONSTRAINT fk_users_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id)
) ENGINE=InnoDB;

-- =====================================================
-- 4. ATTENDANCE
-- =====================================================

CREATE TABLE IF NOT EXISTS attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attendance_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    employee_id BIGINT NOT NULL,

    CONSTRAINT fk_attendance_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT uk_attendance_employee_date
        UNIQUE (employee_id, attendance_date)
) ENGINE=InnoDB;

-- =====================================================
-- 5. LEAVE BALANCES
-- =====================================================

CREATE TABLE IF NOT EXISTS leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    allocated_days DECIMAL(5,1) NOT NULL,
    used_days DECIMAL(5,1) NOT NULL DEFAULT 0.0,
    `year` INT NOT NULL,
    employee_id BIGINT NOT NULL,
    leave_type_id BIGINT NOT NULL,

    CONSTRAINT fk_leave_balance_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_leave_balance_type
        FOREIGN KEY (leave_type_id)
        REFERENCES leave_types(id),

    CONSTRAINT uk_leave_balance_employee_type_year
        UNIQUE (employee_id, leave_type_id, `year`)
) ENGINE=InnoDB;

-- =====================================================
-- 6. PAYROLL SUMMARIES
-- =====================================================

CREATE TABLE IF NOT EXISTS payroll_summaries (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    month INT NOT NULL,
    `year` INT NOT NULL,
    gross_salary DECIMAL(12,2) NOT NULL,
    deductions DECIMAL(12,2) NOT NULL,
    net_salary DECIMAL(12,2) NOT NULL,
    employee_id BIGINT NOT NULL,

    CONSTRAINT fk_payroll_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT uk_payroll_employee_month_year
        UNIQUE (employee_id, month, `year`)
) ENGINE=InnoDB;

-- =====================================================
-- 7. LEAVE REQUESTS
-- =====================================================

CREATE TABLE IF NOT EXISTS leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_days DECIMAL(5,1) NOT NULL,
    reason VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    employee_id BIGINT NOT NULL,
    leave_type_id BIGINT NOT NULL,
    reviewed_by BIGINT,
    reviewed_at DATETIME,

    CONSTRAINT fk_leave_request_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_leave_request_type
        FOREIGN KEY (leave_type_id)
        REFERENCES leave_types(id),

    CONSTRAINT fk_leave_request_reviewer
        FOREIGN KEY (reviewed_by)
        REFERENCES users(id)
) ENGINE=InnoDB;

-- =====================================================
-- DEMONSTRATION DATA
-- These records are examples, not real employee data.
-- =====================================================

-- Add demonstration employee if it does not already exist.

INSERT INTO employees (
    employee_code,
    full_name,
    email,
    department,
    joining_date,
    monthly_salary,
    active
)
SELECT
    'EMP-DEMO-001',
    'Demo Employee',
    'demo.employee@example.com',
    'IT',
    '2025-01-01',
    50000.00,
    TRUE
WHERE NOT EXISTS (
    SELECT 1
    FROM employees
    WHERE employee_code = 'EMP-DEMO-001'
);

-- Add demonstration leave types if they do not exist.

INSERT INTO leave_types (name, description, active)
SELECT 'Annual Leave', 'Annual paid leave', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM leave_types WHERE name = 'Annual Leave'
);

INSERT INTO leave_types (name, description, active)
SELECT 'Sick Leave', 'Leave for illness or medical reasons', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM leave_types WHERE name = 'Sick Leave'
);

-- Add a demonstration attendance record.

INSERT INTO attendance (
    attendance_date,
    status,
    employee_id
)
SELECT
    '2026-11-30',
    'PRESENT',
    e.id
FROM employees e
WHERE e.employee_code = 'EMP-DEMO-001'
AND NOT EXISTS (
    SELECT 1
    FROM attendance a
    WHERE a.employee_id = e.id
      AND a.attendance_date = '2026-11-30'
);

-- Add an annual leave balance for the demonstration employee.

INSERT INTO leave_balances (
    allocated_days,
    used_days,
    `year`,
    employee_id,
    leave_type_id
)
SELECT
    20.0,
    0.0,
    2026,
    e.id,
    lt.id
FROM employees e
JOIN leave_types lt ON lt.name = 'Annual Leave'
WHERE e.employee_code = 'EMP-DEMO-001'
AND NOT EXISTS (
    SELECT 1
    FROM leave_balances lb
    WHERE lb.employee_id = e.id
      AND lb.leave_type_id = lt.id
      AND lb.`year` = 2026
);

-- =====================================================
-- END OF DATABASE SCRIPT
-- =====================================================
