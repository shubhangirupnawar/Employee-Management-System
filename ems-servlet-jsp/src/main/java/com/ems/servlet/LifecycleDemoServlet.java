package com.ems.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates the Servlet lifecycle: init(), service(), doGet(), and destroy().
 */
@WebServlet("/lifecycle-demo")
public class LifecycleDemoServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(LifecycleDemoServlet.class);
    private LocalDateTime initializedAt;
    private final AtomicInteger hitCounter = new AtomicInteger(0);

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.initializedAt = LocalDateTime.now();
        log.info("LifecycleDemoServlet.init() called at {}", initializedAt);
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int currentHit = hitCounter.incrementAndGet();
        log.info("LifecycleDemoServlet.service() hit #{} method={}", currentHit, req.getMethod());
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html><head><title>Servlet Lifecycle</title></head><body>");
        out.println("<h2>Servlet Lifecycle Demonstration</h2>");
        out.println("<p><strong>init() called at:</strong> " + initializedAt + "</p>");
        out.println("<p><strong>service() invocation count:</strong> " + hitCounter.get() + "</p>");
        out.println("<p><a href='" + req.getContextPath() + "/dashboard'>Back to Dashboard</a></p>");
        out.println("</body></html>");
    }

    @Override
    public void destroy() {
        log.info("LifecycleDemoServlet.destroy() called after {} requests", hitCounter.get());
    }
}
