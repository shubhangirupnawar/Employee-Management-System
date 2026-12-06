package com.ems.servlet;

import com.ems.dao.DepartmentDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Included by JSP pages via RequestDispatcher.include() / jsp:include
 * to demonstrate Servlet chaining (include).
 */
@WebServlet("/fragments/header")
public class HeaderIncludeServlet extends HttpServlet {

    private final DepartmentDAO departmentDAO = new DepartmentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("departmentCount", departmentDAO.findAll().size());
        req.getRequestDispatcher("/WEB-INF/views/common/header.jsp").include(req, resp);
    }
}
