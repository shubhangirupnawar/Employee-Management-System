package com.ems.servlet;

import com.ems.dao.EmployeeDAO;
import com.ems.model.Employee;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON endpoint consumed by jQuery AJAX for live search and pagination.
 */
@WebServlet("/api/employees/search")
public class EmployeeAjaxServlet extends HttpServlet {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final Gson gson = new GsonBuilder().serializeNulls().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = req.getParameter("q");
        int page = parsePositiveInt(req.getParameter("page"), 1);
        int size = Math.min(25, parsePositiveInt(req.getParameter("size"), 5));

        int totalCount = employeeDAO.countSearch(q);
        int totalPages = Math.max(1, (int) Math.ceil((double) totalCount / size));
        page = Math.min(page, totalPages);
        int offset = (page - 1) * size;

        List<Employee> items = employeeDAO.searchPaginated(q, offset, size);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("items", items);
        payload.put("totalCount", totalCount);
        payload.put("page", page);
        payload.put("size", size);
        payload.put("totalPages", totalPages);

        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write(gson.toJson(payload));
    }

    private static int parsePositiveInt(String val, int fallback) {
        try {
            int parsed = Integer.parseInt(val);
            return parsed > 0 ? parsed : fallback;
        } catch (Exception e) {
            return fallback;
        }
    }
}
