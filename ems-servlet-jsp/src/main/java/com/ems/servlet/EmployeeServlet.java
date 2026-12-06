package com.ems.servlet;

import com.ems.config.AuditLogWorker;
import com.ems.dao.DepartmentDAO;
import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(urlPatterns = {
        "/employees",
        "/employees/new",
        "/employees/edit",
        "/employees/save",
        "/employees/delete"
})
public class EmployeeServlet extends HttpServlet {

    private static final int DEFAULT_PAGE_SIZE = 5;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/employees/new" -> showForm(req, resp, new Employee());
            case "/employees/edit" -> showEditForm(req, resp);
            default -> listEmployees(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/employees/save".equals(path)) {
            saveEmployee(req, resp);
        } else if ("/employees/delete".equals(path)) {
            deleteEmployee(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        }
    }

    private void listEmployees(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        int page = parsePositiveInt(req.getParameter("page"), 1);
        int totalCount = employeeDAO.countSearch(q);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / DEFAULT_PAGE_SIZE));
        page = Math.min(page, totalPages);
        int offset = (page - 1) * DEFAULT_PAGE_SIZE;

        List<Employee> employees = employeeDAO.searchPaginated(q, offset, DEFAULT_PAGE_SIZE);
        req.setAttribute("employees", employees);
        req.setAttribute("query", q == null ? "" : q);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalCount", totalCount);
        req.setAttribute("departments", departmentDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/employees.jsp").forward(req, resp);
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Employee emp)
            throws ServletException, IOException {
        req.setAttribute("employee", emp);
        req.setAttribute("departments", departmentDAO.findAll());
        req.getRequestDispatcher("/WEB-INF/views/employee-form.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int id = parsePositiveInt(req.getParameter("id"), 0);
        Employee emp = employeeDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found for id=" + id));
        showForm(req, resp, emp);
    }

    private void saveEmployee(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Employee emp = extractAndValidate(req);
        if (req.getAttribute("formError") != null) {
            showForm(req, resp, emp);
            return;
        }

        String actor = currentUsername(req);
        if (emp.getId() > 0) {
            employeeDAO.update(emp);
            AuditLogWorker.logAsync(actor, "UPDATE_EMPLOYEE", "Updated employee id=" + emp.getId());
        } else {
            int newId = employeeDAO.create(emp);
            AuditLogWorker.logAsync(actor, "CREATE_EMPLOYEE", "Created employee id=" + newId);
        }
        resp.sendRedirect(req.getContextPath() + "/employees?saved=true");
    }

    private void deleteEmployee(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int id = parsePositiveInt(req.getParameter("id"), 0);
        if (id > 0 && employeeDAO.deleteById(id)) {
            AuditLogWorker.logAsync(currentUsername(req), "DELETE_EMPLOYEE", "Deleted employee id=" + id);
        }
        resp.sendRedirect(req.getContextPath() + "/employees?deleted=true");
    }

    private Employee extractAndValidate(HttpServletRequest req) {
        Employee emp = new Employee();
        emp.setId(parsePositiveInt(req.getParameter("id"), 0));
        emp.setName(req.getParameter("name"));
        emp.setEmail(req.getParameter("email"));
        emp.setPhone(req.getParameter("phone"));
        emp.setStatus(req.getParameter("status"));
        emp.setDeptId(parsePositiveInt(req.getParameter("deptId"), 0));

        String salaryRaw = req.getParameter("salary");
        try {
            BigDecimal salary = new BigDecimal(salaryRaw == null ? "" : salaryRaw.trim());
            if (salary.compareTo(BigDecimal.ZERO) < 0) {
                req.setAttribute("formError", "Salary must be non-negative.");
            }
            emp.setSalary(salary);
        } catch (NumberFormatException e) {
            req.setAttribute("formError", "Salary must be a valid decimal number.");
        }

        if (emp.getName() == null || emp.getName().isBlank() || emp.getEmail() == null || emp.getEmail().isBlank()) {
            req.setAttribute("formError", "Name and email are required.");
        } else if (emp.getDeptId() <= 0) {
            req.setAttribute("formError", "Please select a department.");
        }
        return emp;
    }

    private static int parsePositiveInt(String val, int fallback) {
        try {
            int parsed = Integer.parseInt(val);
            return parsed > 0 ? parsed : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }

    private static String currentUsername(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object user = session != null ? session.getAttribute("loggedInUser") : null;
        return user != null ? user.toString() : "unknown";
    }
}
