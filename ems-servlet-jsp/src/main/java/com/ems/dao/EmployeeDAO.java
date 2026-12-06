package com.ems.dao;

import com.ems.config.DBUtil;
import com.ems.exception.DatabaseException;
import com.ems.model.DeptSalaryStats;
import com.ems.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Employee CRUD, search + LIMIT/OFFSET pagination, aggregate stats (COUNT/MAX/MIN),
 * and SQL function fn_annual_bonus() invocation.
 */
public class EmployeeDAO {

    private static final String BASE_SELECT =
            "SELECT e.id, e.name, e.email, e.phone, e.salary, fn_annual_bonus(e.salary) AS annual_bonus, "
                    + "e.dept_id, d.name AS dept_name, e.status, e.created_at "
                    + "FROM employees e JOIN departments d ON e.dept_id = d.id ";

    public List<Employee> searchPaginated(String keyword, int offset, int limit) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = BASE_SELECT
                + "WHERE e.name LIKE ? OR e.email LIKE ? OR d.name LIKE ? "
                + "ORDER BY e.id DESC LIMIT ? OFFSET ?";
        List<Employee> list = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, limit);
            ps.setInt(5, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search employees", e);
        }
    }

    public int countSearch(String keyword) {
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = "SELECT COUNT(*) FROM employees e JOIN departments d ON e.dept_id = d.id "
                + "WHERE e.name LIKE ? OR e.email LIKE ? OR d.name LIKE ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count employees", e);
        }
    }

    public List<Employee> findAll() {
        String sql = BASE_SELECT + "ORDER BY e.id ASC";
        List<Employee> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load all employees", e);
        }
    }

    public Optional<Employee> findById(int id) {
        String sql = BASE_SELECT + "WHERE e.id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find employee id=" + id, e);
        }
    }

    public int create(Employee emp) {
        String sql = "INSERT INTO employees (name, email, phone, salary, dept_id, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindEmployee(ps, emp);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create employee: " + emp.getEmail(), e);
        }
    }

    public boolean update(Employee emp) {
        String sql = "UPDATE employees SET name = ?, email = ?, phone = ?, salary = ?, dept_id = ?, status = ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindEmployee(ps, emp);
            ps.setInt(7, emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update employee id=" + emp.getId(), e);
        }
    }

    public boolean deleteById(int id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete employee id=" + id, e);
        }
    }

    /**
     * Uses Set&lt;String&gt; to hold normalized existing emails for O(1) duplicate checks during CSV import.
     */
    public Set<String> findAllEmailsLowercase() {
        String sql = "SELECT LOWER(email) FROM employees";
        Set<String> emails = new HashSet<>();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                emails.add(rs.getString(1));
            }
            return emails;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load employee email set", e);
        }
    }

    /**
     * Aggregate COUNT, MAX, MIN, AVG across all employees for the dashboard.
     */
    public DeptSalaryStats getOverallStats() {
        String sql = "SELECT COUNT(*), COALESCE(MAX(salary), 0), COALESCE(MIN(salary), 0), "
                + "COALESCE(ROUND(AVG(salary), 2), 0) FROM employees";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            DeptSalaryStats stats = new DeptSalaryStats();
            stats.setDepartmentName("All Departments");
            if (rs.next()) {
                stats.setEmployeeCount(rs.getInt(1));
                stats.setMaxSalary(rs.getBigDecimal(2));
                stats.setMinSalary(rs.getBigDecimal(3));
                stats.setAvgSalary(rs.getBigDecimal(4));
            }
            return stats;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to compute overall salary stats", e);
        }
    }

    private static void bindEmployee(PreparedStatement ps, Employee emp) throws SQLException {
        ps.setString(1, emp.getName().trim());
        ps.setString(2, emp.getEmail().trim());
        ps.setString(3, emp.getPhone() == null ? null : emp.getPhone().trim());
        ps.setBigDecimal(4, emp.getSalary());
        ps.setInt(5, emp.getDeptId());
        ps.setString(6, emp.getStatus() == null || emp.getStatus().isBlank() ? "ACTIVE" : emp.getStatus().trim());
    }

    private static Employee mapRow(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setName(rs.getString("name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        emp.setSalary(rs.getBigDecimal("salary"));
        emp.setAnnualBonus(rs.getBigDecimal("annual_bonus"));
        emp.setDeptId(rs.getInt("dept_id"));
        emp.setDepartmentName(rs.getString("dept_name"));
        emp.setStatus(rs.getString("status"));
        if (rs.getTimestamp("created_at") != null) {
            emp.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        }
        return emp;
    }
}
