package com.ems.servlet;

import com.ems.config.AuditLogWorker;
import com.ems.dao.DepartmentDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.model.Department;
import com.ems.model.Employee;
import com.ems.service.EmployeeCsvService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(urlPatterns = {"/employees/export", "/employees/import"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class EmployeeCsvServlet extends HttpServlet {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();
    private final EmployeeCsvService csvService = new EmployeeCsvService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"employees.csv\"");
        List<Employee> employees = employeeDAO.findAll();
        csvService.exportCsv(employees, resp.getWriter());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Part filePart = req.getPart("csvFile");
        if (filePart == null || filePart.getSize() == 0) {
            resp.sendRedirect(req.getContextPath() + "/employees?importError=empty");
            return;
        }

        Map<String, Integer> deptMap = new HashMap<>();
        for (Department d : departmentDAO.findAll()) {
            deptMap.put(d.getName().toLowerCase(), d.getId());
        }

        Set<String> existingEmails = employeeDAO.findAllEmailsLowercase();
        List<Employee> parsed;
        try (InputStreamReader reader = new InputStreamReader(filePart.getInputStream(), StandardCharsets.UTF_8)) {
            parsed = csvService.parseCsv(reader, deptMap);
        }

        int inserted = 0;
        for (Employee emp : parsed) {
            if (!existingEmails.contains(emp.getEmail().toLowerCase())) {
                employeeDAO.create(emp);
                existingEmails.add(emp.getEmail().toLowerCase());
                inserted++;
            }
        }

        HttpSession session = req.getSession(false);
        String actor = session != null ? String.valueOf(session.getAttribute("loggedInUser")) : "admin";
        AuditLogWorker.logAsync(actor, "CSV_IMPORT", "Imported " + inserted + " employees from CSV");
        resp.sendRedirect(req.getContextPath() + "/employees?imported=" + inserted);
    }
}
