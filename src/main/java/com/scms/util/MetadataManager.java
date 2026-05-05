package com.scms.util;

import java.sql.*;

/**
 * MetadataManager demonstrates DatabaseMetaData and ResultSetMetaData.
 */
public class MetadataManager {

    // ─── Database Metadata ────────────────────────────────────────────
    /**
     * Displays database metadata: product name, version, driver version, tables.
     */
    public static void showDatabaseMetadata() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║       DATABASE METADATA                  ║");
        System.out.println("╚══════════════════════════════════════════╝");

        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();
            DatabaseMetaData dbMeta = conn.getMetaData();

            System.out.println("\n📋 Database Product Name : " + dbMeta.getDatabaseProductName());
            System.out.println("📋 Database Version      : " + dbMeta.getDatabaseProductVersion());
            System.out.println("📋 Driver Name           : " + dbMeta.getDriverName());
            System.out.println("📋 Driver Version        : " + dbMeta.getDriverVersion());
            System.out.println("📋 JDBC URL              : " + dbMeta.getURL());
            System.out.println("📋 Username              : " + dbMeta.getUserName());

            // List all tables
            System.out.println("\n📦 Available Tables:");
            System.out.println("─────────────────────────────────────────");
            ResultSet tables = dbMeta.getTables(null, "public", "%", new String[]{"TABLE"});
            int count = 1;
            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                String tableType = tables.getString("TABLE_TYPE");
                System.out.printf("   %d. %-30s [%s]%n", count++, tableName, tableType);
            }
            tables.close();

        } catch (SQLException e) {
            System.err.println("Error fetching database metadata: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── ResultSet Metadata ───────────────────────────────────────────
    /**
     * Dynamically prints column names and data from students table
     * using ResultSetMetaData.
     */
    public static void showResultSetMetadata() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║       RESULTSET METADATA                 ║");
        System.out.println("╚══════════════════════════════════════════╝");

        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM students");
            ResultSetMetaData rsMeta = rs.getMetaData();

            int columnCount = rsMeta.getColumnCount();

            // Print column metadata
            System.out.println("\n📊 Column Details for 'students' table:");
            System.out.println("─────────────────────────────────────────────────────────────────");
            System.out.printf("%-5s %-20s %-15s %-10s %-10s%n",
                    "No.", "Column Name", "Type", "Size", "Nullable");
            System.out.println("─────────────────────────────────────────────────────────────────");

            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%-5d %-20s %-15s %-10d %-10s%n",
                        i,
                        rsMeta.getColumnName(i),
                        rsMeta.getColumnTypeName(i),
                        rsMeta.getColumnDisplaySize(i),
                        rsMeta.isNullable(i) == ResultSetMetaData.columnNullable ? "YES" : "NO"
                );
            }

            // Print data dynamically using column names
            System.out.println("\n📋 Student Data (dynamically using column names):");
            System.out.println("─────────────────────────────────────────────────────────────────");

            // Print header
            StringBuilder header = new StringBuilder();
            for (int i = 1; i <= columnCount; i++) {
                header.append(String.format("%-25s", rsMeta.getColumnName(i)));
            }
            System.out.println(header);
            System.out.println("─────────────────────────────────────────────────────────────────");

            // Print rows dynamically
            while (rs.next()) {
                StringBuilder row = new StringBuilder();
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    row.append(String.format("%-25s", value != null ? value : "NULL"));
                }
                System.out.println(row);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("Error fetching ResultSet metadata: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }
}
