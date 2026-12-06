package com.ems.servlet;

import com.ems.config.AuditLogWorker;
import com.ems.dao.OnboardingDAO;
import com.ems.model.Employee;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/onboarding")
public class OnboardingServlet extends HttpServlet {

    private final OnboardingDAO onboardingDAO = new OnboardingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/onboarding.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String deptName = req.getParameter("deptName");
        String empName = req.getParameter("empName");
        String empEmail = req.getParameter("empEmail");
        String empPhone = req.getParameter("empPhone");
        String salaryRaw = req.getParameter("salary");

        if (deptName == null || deptName.isBlank() || empName == null || empName.isBlank()
                || empEmail == null || empEmail.isBlank()) {
            req.setAttribute("error", "Department name, employee name, and email are required.");
            req.getRequestDispatcher("/WEB-INF/views/onboarding.jsp").forward(req, resp);
            return;
        }

        Employee emp = new Employee();
        emp.setName(empName);
        emp.setEmail(empEmail);
        emp.setPhone(empPhone);
        try {
            emp.setSalary(new BigDecimal(salaryRaw.trim()));
        } catch (Exception e) {
            req.setAttribute("error", "Salary must be a valid number.");
            req.getRequestDispatcher("/WEB-INF/views/onboarding.jsp").forward(req, resp);
            return;
        }

        try {
            int empId = onboardingDAO.createDepartmentWithFirstEmployee(deptName, emp);
            HttpSession session = req.getSession(false);
            String actor = session != null ? String.valueOf(session.getAttribute("loggedInUser")) : "admin";
            AuditLogWorker.logAsync(actor, "TX_ONBOARD", "Created dept=" + deptName + " & empId=" + empId);
            resp.sendRedirect(req.getContextPath() + "/employees?onboarded=true");
        } catch (RuntimeException ex) {
            req.setAttribute("error", "Transaction rolled back: " + ex.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/onboarding.jsp").forward(req, resp);
        }
    }
}
