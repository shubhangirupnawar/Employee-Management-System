package com.ems.dao;

import com.ems.config.DBUtil;
import com.ems.exception.DatabaseException;
import com.ems.model.Department;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates JDBC Statement (for static parameterless queries),
 * PreparedStatement (for parameterized inserts), and Map/List collections.
 */
public class DepartmentDAO {

    public List<Department> findAll() {
        String sql = "SELECT id, name FROM departments ORDER BY name ASC";
        List<Department> departments = new ArrayList<>();

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                departments.add(new Department(rs.getInt("id"), rs.getString("name")));
            }
            return departments;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load departments", e);
        }
    }

    public Map<Integer, String> getDepartmentLookupMap() {
        Map<Integer, String> map = new LinkedHashMap<>();
        for (Department dept : findAll()) {
            map.put(dept.getId(), dept.getName());
        }
        return map;
    }

    public int create(String name) {
        String sql = "INSERT INTO departments (name) VALUES (?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to create department: " + name, e);
        }
    }
}
