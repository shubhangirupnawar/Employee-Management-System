-- ============================================================
-- 03_functions_procedures.sql : MySQL Function & Stored Procedures
-- ============================================================

USE ems_db;

DROP FUNCTION IF EXISTS fn_annual_bonus;
DROP PROCEDURE IF EXISTS sp_dept_salary_stats;
DROP PROCEDURE IF EXISTS sp_give_dept_raise;

DELIMITER $$

-- SQL Function: computes 10% annual bonus for a given salary
CREATE FUNCTION fn_annual_bonus(p_salary DECIMAL(14, 2))
RETURNS DECIMAL(14, 2)
DETERMINISTIC
BEGIN
    RETURN ROUND(p_salary * 0.10, 2);
END$$

-- Stored Procedure: returns COUNT, MAX, MIN, AVG salary for a department via OUT params
CREATE PROCEDURE sp_dept_salary_stats(
    IN  p_dept_id    INT,
    OUT p_emp_count  INT,
    OUT p_max_salary DECIMAL(14, 2),
    OUT p_min_salary DECIMAL(14, 2),
    OUT p_avg_salary DECIMAL(14, 2)
)
BEGIN
    SELECT COUNT(*),
           COALESCE(MAX(salary), 0),
           COALESCE(MIN(salary), 0),
           COALESCE(ROUND(AVG(salary), 2), 0)
    INTO p_emp_count, p_max_salary, p_min_salary, p_avg_salary
    FROM employees
    WHERE dept_id = p_dept_id;
END$$

-- Stored Procedure: applies percentage raise to all ACTIVE employees in a department
CREATE PROCEDURE sp_give_dept_raise(
    IN p_dept_id INT,
    IN p_percent DECIMAL(5, 2)
)
BEGIN
    UPDATE employees
    SET salary = ROUND(salary * (1 + (p_percent / 100)), 2)
    WHERE dept_id = p_dept_id
      AND status = 'ACTIVE';
END$$

DELIMITER ;
