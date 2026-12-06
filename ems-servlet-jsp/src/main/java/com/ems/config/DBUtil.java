package com.ems.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralized JDBC connection pool utility backed by HikariCP.
 */
public final class DBUtil {

    private static final Logger log = LoggerFactory.getLogger(DBUtil.class);
    private static volatile HikariDataSource dataSource;

    private DBUtil() {
    }

    private static void initPool() {
        if (dataSource != null) {
            return;
        }
        synchronized (DBUtil.class) {
            if (dataSource != null) {
                return;
            }
            Properties props = new Properties();
            try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
                if (in == null) {
                    throw new IllegalStateException("db.properties not found on classpath");
                }
                props.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Failed to load db.properties", e);
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setDriverClassName(props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("hikari.maximumPoolSize", "10")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("hikari.minimumIdle", "2")));
            config.setConnectionTimeout(Long.parseLong(props.getProperty("hikari.connectionTimeoutMs", "30000")));
            config.setPoolName("EMS-HikariPool");

            dataSource = new HikariDataSource(config);
            log.info("Initialized HikariCP pool: {}", config.getPoolName());
        }
    }

    /**
     * Returns a pooled JDBC Connection. Caller must close it (try-with-resources) to return it to the pool.
     */
    public static Connection getConnection() throws SQLException {
        initPool();
        return dataSource.getConnection();
    }

    /**
     * Closes the HikariCP pool cleanly on application shutdown.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("Closed HikariCP pool");
        }
    }
}
