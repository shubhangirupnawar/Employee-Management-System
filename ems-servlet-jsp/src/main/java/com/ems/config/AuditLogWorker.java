package com.ems.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Asynchronous audit logger using a single background thread (ExecutorService)
 * so HTTP request threads do not block on audit persistence.
 */
public final class AuditLogWorker {

    private static final Logger log = LoggerFactory.getLogger(AuditLogWorker.class);
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ems-audit-worker");
        t.setDaemon(true);
        return t;
    });

    private AuditLogWorker() {
    }

    public static void logAsync(String actor, String action, String details) {
        EXECUTOR.submit(() -> {
            String sql = "INSERT INTO audit_logs (actor, action, details) VALUES (?, ?, ?)";
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, actor);
                ps.setString(2, action);
                ps.setString(3, details);
                ps.executeUpdate();
            } catch (SQLException e) {
                log.warn("Audit log insert failed for actor={} action={}: {}", actor, action, e.getMessage());
            }
        });
    }

    public static void shutdown() {
        EXECUTOR.shutdown();
    }
}
