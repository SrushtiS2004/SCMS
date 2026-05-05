package com.scms.util;

import com.scms.config.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * ConnectionPoolManager manages HikariCP connection pooling.
 * Used for the connection pooling demo (with vs. without pooling).
 */
public class ConnectionPoolManager {

    private static HikariDataSource dataSource;

    /**
     * Initializes the HikariCP connection pool.
     */
    public static void initialize() {
        if (dataSource == null) {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(DatabaseConfig.JDBC_URL);
            config.setUsername(DatabaseConfig.USERNAME);
            config.setPassword(DatabaseConfig.PASSWORD);
            config.setMaximumPoolSize(DatabaseConfig.MAX_POOL_SIZE);
            config.setMinimumIdle(DatabaseConfig.MIN_IDLE_CONNECTIONS);
            config.setConnectionTimeout(DatabaseConfig.CONNECTION_TIMEOUT);
            config.setIdleTimeout(DatabaseConfig.IDLE_TIMEOUT);
            config.setMaxLifetime(DatabaseConfig.MAX_LIFETIME);
            config.setPoolName("SCMS-HikariPool");

            dataSource = new HikariDataSource(config);
            System.out.println("[ConnectionPoolManager] HikariCP pool initialized.");
        }
    }

    /**
     * Gets a pooled connection from HikariCP.
     */
    public static Connection getPooledConnection() throws SQLException {
        if (dataSource == null) {
            initialize();
        }
        return dataSource.getConnection();
    }

    /**
     * Closes the HikariCP connection pool.
     */
    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            dataSource = null;
            System.out.println("[ConnectionPoolManager] HikariCP pool closed.");
        }
    }
}
