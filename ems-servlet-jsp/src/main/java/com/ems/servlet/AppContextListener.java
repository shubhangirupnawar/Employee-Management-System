package com.ems.servlet;

import com.ems.config.AuditLogWorker;
import com.ems.config.DBUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        AuditLogWorker.shutdown();
        DBUtil.shutdown();
    }
}
