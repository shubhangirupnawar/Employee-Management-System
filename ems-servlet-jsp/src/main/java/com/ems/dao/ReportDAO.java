package com.ems.dao;

import com.ems.config.DBUtil;
import com.ems.exception.DatabaseException;
import com.ems.model.DeptSalaryStats;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Demonstrates JDBC CallableStatement with MySQL Stored Procedures (IN &amp; OUT parameters).
 */
public class ReportDAO {

    public DeptSalaryStats getDepartmentSalaryStats(int deptId, String deptName) {
        String call = "{CALL sp_dept_salary_stats(?, ?, ?, ?, ?)}";
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setInt(1, deptId);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.registerOutParameter(3, Types.DECIMAL);
            cs.registerOutParameter(4, Types.DECIMAL);
            cs.registerOutParameter(5, Types.DECIMAL);

            cs.execute();

            DeptSalaryStats stats = new DeptSalaryStats();
            stats.setDepartmentId(deptId);
            stats.setDepartmentName(deptName);
            stats.setEmployeeCount(cs.getInt(2));
            stats.setMaxSalary(cs.getBigDecimal(3));
            stats.setMinSalary(cs.getBigDecimal(4));
            stats.setAvgSalary(cs.getBigDecimal(5));
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to execute sp_dept_salary_stats for deptId=" + deptId, e);
        }
    }

    public void applyDepartmentRaise(int deptId, BigDecimal percent) {
        String call = "{CALL sp_give_dept_raise(?, ?)}";
        try (Connection conn = DBUtil.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setInt(1, deptId);
            cs.setBigDecimal(2, percent);
            cs.execute();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to execute sp_give_dept_raise for deptId=" + deptId, e);
        }
    }
}
