package com.ems.dao;

import com.ems.config.DBUtil;
import com.ems.exception.DatabaseException;
import com.ems.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Demonstrates explicit JDBC transaction management (setAutoCommit(false), commit, rollback).
 * Inserts a new Department and its first Employee atomically.
 */
public class OnboardingDAO {

    public int createDepartmentWithFirstEmployee(String departmentName, Employee employee) {
        String insertDeptSql = "INSERT INTO departments (name) VALUES (?)";
        String insertEmpSql = "INSERT INTO employees (name, email, phone, salary, dept_id, status) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try {
                int newDeptId;
                try (PreparedStatement deptPs = conn.prepareStatement(insertDeptSql, Statement.RETURN_GENERATED_KEYS)) {
                    deptPs.setString(1, departmentName.trim());
                    deptPs.executeUpdate();
                    try (ResultSet keys = deptPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to retrieve generated department id");
                        }
                        newDeptId = keys.getInt(1);
                    }
                }

                int newEmpId;
                try (PreparedStatement empPs = conn.prepareStatement(insertEmpSql, Statement.RETURN_GENERATED_KEYS)) {
                    empPs.setString(1, employee.getName().trim());
                    empPs.setString(2, employee.getEmail().trim());
                    empPs.setString(3, employee.getPhone() == null ? null : employee.getPhone().trim());
                    empPs.setBigDecimal(4, employee.getSalary());
                    empPs.setInt(5, newDeptId);
                    empPs.setString(6, "ACTIVE");
                    empPs.executeUpdate();
                    try (ResultSet keys = empPs.getGeneratedKeys()) {
                        newEmpId = keys.next() ? keys.getInt(1) : 0;
                    }
                }

                conn.commit();
                return newEmpId;
            } catch (SQLException ex) {
                conn.rollback();
                throw new DatabaseException("Transaction rolled back while onboarding department and employee", ex);
            } finally {
                conn.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to acquire/manage JDBC transaction connection", e);
        }
    }
}
