-- ============================================================
-- 02_alter_migrations.sql : SQL ALTER TABLE practice & schema updates
-- ============================================================

USE ems_db;

-- Add phone and status columns to employees
ALTER TABLE employees
    ADD COLUMN phone VARCHAR(20) NULL AFTER email,
    ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' AFTER dept_id;

-- Modify salary column precision if needed
ALTER TABLE employees
    MODIFY COLUMN salary DECIMAL(14, 2) NOT NULL;

-- Add CHECK constraint on salary
ALTER TABLE employees
    ADD CONSTRAINT chk_employee_salary CHECK (salary >= 0);

-- Add index for faster name/email search
ALTER TABLE employees
    ADD INDEX idx_employees_name (name);
