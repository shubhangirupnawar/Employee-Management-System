package com.ems.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Ensures unauthenticated users cannot access protected routes.
 */
@WebFilter(urlPatterns = {
        "/dashboard",
        "/employees",
        "/employees/*",
        "/onboarding",
        "/reports/*",
        "/api/*",
        "/lifecycle-demo"
})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        Object user = (session != null) ? session.getAttribute("loggedInUser") : null;

        if (user == null) {
            String uri = req.getRequestURI();
            String ctx = req.getContextPath();
            if (uri.startsWith(ctx + "/api/")) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"error\":\"Unauthorized\"}");
                return;
            }
            resp.sendRedirect(ctx + "/login");
            return;
        }

        chain.doFilter(request, response);
    }
}
