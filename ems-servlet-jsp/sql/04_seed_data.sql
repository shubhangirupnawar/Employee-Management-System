-- ============================================================
-- 04_seed_data.sql : Initial users, departments, and employees
-- ============================================================

USE ems_db;

-- Default passwords (BCrypt cost 10):
--   admin / admin123
--   user  / user123
INSERT INTO users (username, password_hash, role) VALUES
    ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
    ('user',  '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E0X9p2v7Y8z1n7F2M2yL8c4nL5uK', 'USER')
ON DUPLICATE KEY UPDATE role = VALUES(role);

INSERT INTO departments (name) VALUES
    ('Engineering'),
    ('Human Resources'),
    ('Finance'),
    ('Operations')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO employees (name, email, phone, salary, dept_id, status) VALUES
    ('Aarav Kulkarni',  'aarav.k@ems.local',   '9876543210', 85000.00, 1, 'ACTIVE'),
    ('Sneha Deshmukh',  'sneha.d@ems.local',   '9876543211', 92000.00, 1, 'ACTIVE'),
    ('Rohan Patil',     'rohan.p@ems.local',   '9876543212', 64000.00, 2, 'ACTIVE'),
    ('Priya Joshi',     'priya.j@ems.local',   '9876543213', 73000.00, 3, 'ACTIVE'),
    ('Vikram Shinde',   'vikram.s@ems.local',  '9876543214', 58000.00, 4, 'ACTIVE'),
    ('Meera Nair',      'meera.n@ems.local',   '9876543215', 99000.00, 1, 'ACTIVE')
ON DUPLICATE KEY UPDATE name = VALUES(name);
