package com.scms.util;

import com.scms.config.DatabaseConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.*;
import java.util.Properties;

public class DatabaseConnection {
    private static HikariDataSource dataSource;
    
    static {
        try {
            // Load PostgreSQL Driver
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL Driver loaded successfully!");
            
            // Initialize connection pool
            initializeConnectionPool();
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load PostgreSQL Driver: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Method 1: Three-string connection method
    public static Connection getConnectionThreeString() throws SQLException {
        System.out.println("Connecting using three-string method...");
        return DriverManager.getConnection(DatabaseConfig.JDBC_URL, 
                                         DatabaseConfig.USERNAME, 
                                         DatabaseConfig.PASSWORD);
    }
    
    // Method 2: Single JDBC URL with parameters
    public static Connection getConnectionSingleString() throws SQLException {
        System.out.println("Connecting using single-string method...");
        return DriverManager.getConnection(DatabaseConfig.JDBC_URL_WITH_PARAMS);
    }
    
    // Method 3: JDBC URL with Properties object
    public static Connection getConnectionWithProperties() throws SQLException {
        System.out.println("Connecting using Properties object method...");
        Properties props = new Properties();
        props.setProperty("user", DatabaseConfig.USERNAME);
        props.setProperty("password", DatabaseConfig.PASSWORD);
        props.setProperty("ssl", "false");
        props.setProperty("connectTimeout", "30");
        
        return DriverManager.getConnection(DatabaseConfig.JDBC_URL, props);
    }
    
    // Method 4: Connection from Pool
    public static Connection getConnectionFromPool() throws SQLException {
        System.out.println("Getting connection from pool...");
        if (dataSource == null) {
            initializeConnectionPool();
        }
        return dataSource.getConnection();
    }
    
    // Initialize HikariCP connection pool
    private static void initializeConnectionPool() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DatabaseConfig.JDBC_URL);
        config.setUsername(DatabaseConfig.USERNAME);
        config.setPassword(DatabaseConfig.PASSWORD);
        config.setDriverClassName("org.postgresql.Driver");
        
        // Pool configuration
        config.setMaximumPoolSize(DatabaseConfig.MAX_POOL_SIZE);
        config.setMinimumIdle(DatabaseConfig.MIN_IDLE_CONNECTIONS);
        config.setConnectionTimeout(DatabaseConfig.CONNECTION_TIMEOUT);
        config.setIdleTimeout(DatabaseConfig.IDLE_TIMEOUT);
        config.setMaxLifetime(DatabaseConfig.MAX_LIFETIME);
        
        // Performance optimizations
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        
        dataSource = new HikariDataSource(config);
        System.out.println("HikariCP connection pool initialized!");
    }
    
    // Close connection
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    // Close connection pool
    public static void closeConnectionPool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Connection pool closed.");
        }
    }
    
    // Test connection method
    public static boolean testConnection(Connection conn) {
        if (conn == null) return false;
        
        try {
            if (conn.isValid(5)) {
                System.out.println("Connection is valid!");
                return true;
            } else {
                System.out.println("Connection is not valid!");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("Error testing connection: " + e.getMessage());
            return false;
        }
    }
    
    // Get connection pool statistics
    public static void printPoolStatistics() {
        if (dataSource != null) {
            System.out.println("=== Connection Pool Statistics ===");
            System.out.println("Active connections: " + dataSource.getHikariPoolMXBean().getActiveConnections());
            System.out.println("Idle connections: " + dataSource.getHikariPoolMXBean().getIdleConnections());
            System.out.println("Total connections: " + dataSource.getHikariPoolMXBean().getTotalConnections());
            System.out.println("Threads awaiting connection: " + dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection());
            System.out.println("=================================");
        }
    }
}
