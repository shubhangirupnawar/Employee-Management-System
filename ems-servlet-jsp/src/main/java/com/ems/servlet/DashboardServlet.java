package com.ems.servlet;

import com.ems.dao.DepartmentDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.dao.ReportDAO;
import com.ems.model.Department;
import com.ems.model.DeptSalaryStats;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        DeptSalaryStats overall = employeeDAO.getOverallStats();
        List<Department> departments = departmentDAO.findAll();

        List<DeptSalaryStats> deptStats = new ArrayList<>();
        for (Department dept : departments) {
            deptStats.add(reportDAO.getDepartmentSalaryStats(dept.getId(), dept.getName()));
        }

        req.setAttribute("overallStats", overall);
        req.setAttribute("deptStatsList", deptStats);
        req.setAttribute("departments", departments);
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
