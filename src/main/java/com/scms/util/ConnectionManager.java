package com.scms.util;

import com.scms.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * ConnectionManager demonstrates all 3 JDBC connection creation methods
 * and explicit driver loading/registration.
 */
public class ConnectionManager {

    // ─── Driver Loading / Registration ────────────────────────────────
    static {
        try {
            // Explicitly load and register the PostgreSQL JDBC driver
            Class.forName("org.postgresql.Driver");
            System.out.println("[ConnectionManager] PostgreSQL Driver loaded successfully.");
        } catch (ClassNotFoundException e) {
            System.err.println("[ConnectionManager] ERROR: PostgreSQL Driver not found!");
            e.printStackTrace();
        }
    }

    // ─── Method 1: 3-String Method (URL, username, password) ──────────
    /**
     * Creates a connection using the 3-string method:
     * DriverManager.getConnection(url, username, password)
     */
    public static Connection getConnectionThreeString() throws SQLException {
        System.out.println("[ConnectionManager] Connecting via 3-string method...");
        Connection conn = DriverManager.getConnection(
                DatabaseConfig.JDBC_URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
        );
        System.out.println("[ConnectionManager] Connected successfully (3-string method).");
        return conn;
    }

    // ─── Method 2: 1-String Method (JDBC URL with parameters) ────────
    /**
     * Creates a connection using the 1-string method:
     * DriverManager.getConnection(jdbcUrlWithParams)
     */
    public static Connection getConnectionOneString() throws SQLException {
        System.out.println("[ConnectionManager] Connecting via 1-string method...");
        Connection conn = DriverManager.getConnection(DatabaseConfig.JDBC_URL_WITH_PARAMS);
        System.out.println("[ConnectionManager] Connected successfully (1-string method).");
        return conn;
    }

    // ─── Method 3: Properties Method (URL + Properties object) ───────
    /**
     * Creates a connection using JDBC URL + Properties object.
     */
    public static Connection getConnectionProperties() throws SQLException {
        System.out.println("[ConnectionManager] Connecting via Properties method...");
        Properties props = new Properties();
        props.setProperty("user", DatabaseConfig.USERNAME);
        props.setProperty("password", DatabaseConfig.PASSWORD);
        props.setProperty("ssl", "false");
        Connection conn = DriverManager.getConnection(DatabaseConfig.JDBC_URL, props);
        System.out.println("[ConnectionManager] Connected successfully (Properties method).");
        return conn;
    }

    // ─── Default Connection (uses 3-string method) ───────────────────
    /**
     * Returns a default connection using the 3-string method.
     */
    public static Connection getConnection() throws SQLException {
        return getConnectionThreeString();
    }

    // ─── Close Connection ─────────────────────────────────────────────
    /**
     * Safely closes a database connection.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("[ConnectionManager] Connection closed.");
            } catch (SQLException e) {
                System.err.println("[ConnectionManager] Error closing connection: " + e.getMessage());
            }
        }
    }
}
