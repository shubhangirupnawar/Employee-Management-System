package com.ems.servlet;

import com.ems.config.AuditLogWorker;
import com.ems.dao.ReportDAO;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/reports/raise")
public class DepartmentRaiseServlet extends HttpServlet {

    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int deptId = Integer.parseInt(req.getParameter("deptId"));
        BigDecimal percent = new BigDecimal(req.getParameter("percent"));
        if (percent.compareTo(BigDecimal.ZERO) > 0 && percent.compareTo(new BigDecimal("50")) <= 0) {
            reportDAO.applyDepartmentRaise(deptId, percent);
            HttpSession session = req.getSession(false);
            String actor = session != null ? String.valueOf(session.getAttribute("loggedInUser")) : "admin";
            AuditLogWorker.logAsync(actor, "DEPT_RAISE", "Applied " + percent + "% raise to deptId=" + deptId);
        }
        resp.sendRedirect(req.getContextPath() + "/dashboard?raiseApplied=true");
    }
}
