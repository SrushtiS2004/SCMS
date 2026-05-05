package com.scms.service;

import com.scms.util.DatabaseConnection;

import java.sql.*;

public class MetadataService {
    
    // Demonstrate Database Metadata
    public static void demonstrateDatabaseMetadata() {
        System.out.println("=== Database Metadata Demo ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            DatabaseMetaData dbMetaData = conn.getMetaData();
            
            // Basic database information
            System.out.println("\n--- Database Information ---");
            System.out.printf("Database Product Name: %s%n", dbMetaData.getDatabaseProductName());
            System.out.printf("Database Product Version: %s%n", dbMetaData.getDatabaseProductVersion());
            System.out.printf("Database Major Version: %d%n", dbMetaData.getDatabaseMajorVersion());
            System.out.printf("Database Minor Version: %d%n", dbMetaData.getDatabaseMinorVersion());
            
            // Driver information
            System.out.println("\n--- Driver Information ---");
            System.out.printf("Driver Name: %s%n", dbMetaData.getDriverName());
            System.out.printf("Driver Version: %s%n", dbMetaData.getDriverVersion());
            System.out.printf("Driver Major Version: %d%n", dbMetaData.getDriverMajorVersion());
            System.out.printf("Driver Minor Version: %d%n", dbMetaData.getDriverMinorVersion());
            
            // Connection information
            System.out.println("\n--- Connection Information ---");
            System.out.printf("URL: %s%n", dbMetaData.getURL());
            System.out.printf("Username: %s%n", dbMetaData.getUserName());
            System.out.printf("Transaction Isolation: %s%n", getTransactionIsolationName(conn.getTransactionIsolation()));
            System.out.printf("Auto Commit: %s%n", conn.getAutoCommit());
            System.out.printf("Read Only: %s%n", conn.isReadOnly());
            
            // Database capabilities
            System.out.println("\n--- Database Capabilities ---");
            System.out.printf("Supports Transactions: %s%n", dbMetaData.supportsTransactions());
            System.out.printf("Supports Savepoints: %s%n", dbMetaData.supportsSavepoints());
            System.out.printf("Supports Batch Updates: %s%n", dbMetaData.supportsBatchUpdates());
            System.out.printf("Supports Named Parameters: %s%n", dbMetaData.supportsNamedParameters());
            System.out.printf("Supports Multiple Result Sets: %s%n", dbMetaData.supportsMultipleResultSets());
            System.out.printf("Supports GetGeneratedKeys: %s%n", dbMetaData.supportsGetGeneratedKeys());
            
            // SQL capabilities
            System.out.println("\n--- SQL Capabilities ---");
            System.out.printf("ANSI SQL Compliance Level: %s%n", dbMetaData.getSQLKeywords());
            System.out.printf("Numeric Functions: %s%n", dbMetaData.getNumericFunctions());
            System.out.printf("String Functions: %s%n", dbMetaData.getStringFunctions());
            System.out.printf("System Functions: %s%n", dbMetaData.getSystemFunctions());
            System.out.printf("Date/Time Functions: %s%n", dbMetaData.getTimeDateFunctions());
            
            // Table information
            System.out.println("\n--- Available Tables ---");
            displayAvailableTables(dbMetaData);
            
            // Schema information
            System.out.println("\n--- Schema Information ---");
            displaySchemaInformation(dbMetaData);
            
        } catch (SQLException e) {
            System.err.println("Error demonstrating database metadata: " + e.getMessage());
        }
    }
    
    // Display available tables
    private static void displayAvailableTables(DatabaseMetaData dbMetaData) {
        try (ResultSet rs = dbMetaData.getTables(null, null, "%", new String[]{"TABLE"})) {
            System.out.println("Tables in the database:");
            while (rs.next()) {
                System.out.printf("  - %s (Schema: %s, Type: %s)%n", 
                                rs.getString("TABLE_NAME"),
                                rs.getString("TABLE_SCHEM"),
                                rs.getString("TABLE_TYPE"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting table information: " + e.getMessage());
        }
    }
    
    // Display schema information
    private static void displaySchemaInformation(DatabaseMetaData dbMetaData) {
        try {
            System.out.println("Available schemas:");
            try (ResultSet rs = dbMetaData.getSchemas()) {
                while (rs.next()) {
                    System.out.printf("  - %s%n", rs.getString("TABLE_SCHEM"));
                }
            }
            
            System.out.println("\nCatalog information:");
            try (ResultSet rs = dbMetaData.getCatalogs()) {
                while (rs.next()) {
                    System.out.printf("  - %s%n", rs.getString("TABLE_CAT"));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting schema information: " + e.getMessage());
        }
    }
    
    // Demonstrate ResultSet Metadata
    public static void demonstrateResultSetMetadata() {
        System.out.println("\n=== ResultSet Metadata Demo ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            // Example 1: Students table metadata
            System.out.println("\n--- Students Table Metadata ---");
            displayResultSetMetadata(conn, "SELECT * FROM students");
            
            // Example 2: Complex query metadata
            System.out.println("\n--- Complex Query Metadata ---");
            String complexQuery = "SELECT s.name, s.email, s.dob, c.name as course_name, " +
                                 "c.credits, e.grade " +
                                 "FROM students s " +
                                 "JOIN enrollments e ON s.id = e.student_id " +
                                 "JOIN courses c ON e.course_id = c.id " +
                                 "WHERE s.id = 1";
            displayResultSetMetadata(conn, complexQuery);
            
            // Example 3: Dynamic column display
            System.out.println("\n--- Dynamic Column Display ---");
            displayDataWithDynamicColumns(conn, "SELECT * FROM students ORDER BY id");
            
            // Example 4: Column type analysis
            System.out.println("\n--- Column Type Analysis ---");
            analyzeColumnTypes(conn, "students");
            
        } catch (SQLException e) {
            System.err.println("Error demonstrating ResultSet metadata: " + e.getMessage());
        }
    }
    
    // Display ResultSet metadata for a query
    private static void displayResultSetMetadata(Connection conn, String query) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            ResultSetMetaData rsMetaData = rs.getMetaData();
            int columnCount = rsMetaData.getColumnCount();
            
            System.out.printf("Query: %s%n", query);
            System.out.printf("Number of columns: %d%n", columnCount);
            
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("Column %d:%n", i);
                System.out.printf("  Name: %s%n", rsMetaData.getColumnName(i));
                System.out.printf("  Label: %s%n", rsMetaData.getColumnLabel(i));
                System.out.printf("  Type: %s (%d)%n", 
                                getSqlTypeName(rsMetaData.getColumnType(i)), 
                                rsMetaData.getColumnType(i));
                System.out.printf("  Class Name: %s%n", rsMetaData.getColumnClassName(i));
                System.out.printf("  Display Size: %d%n", rsMetaData.getColumnDisplaySize(i));
                System.out.printf("  Precision: %d%n", rsMetaData.getPrecision(i));
                System.out.printf("  Scale: %d%n", rsMetaData.getScale(i));
                System.out.printf("  Nullable: %s%n", getNullableName(rsMetaData.isNullable(i)));
                System.out.printf("  Auto Increment: %s%n", rsMetaData.isAutoIncrement(i));
                System.out.printf("  Case Sensitive: %s%n", rsMetaData.isCaseSensitive(i));
                System.out.printf("  Searchable: %s%n", rsMetaData.isSearchable(i));
                System.out.printf("  Currency: %s%n", rsMetaData.isCurrency(i));
                System.out.printf("  Signed: %s%n", rsMetaData.isSigned(i));
                System.out.printf("  Writable: %s%n", rsMetaData.isWritable(i));
                System.out.printf("  Definitely Writable: %s%n", rsMetaData.isDefinitelyWritable(i));
                System.out.printf("  Read Only: %s%n", rsMetaData.isReadOnly(i));
                System.out.println();
            }
            
        } catch (SQLException e) {
            System.err.println("Error displaying ResultSet metadata: " + e.getMessage());
        }
    }
    
    // Display data with dynamic column names
    private static void displayDataWithDynamicColumns(Connection conn, String query) {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            ResultSetMetaData rsMetaData = rs.getMetaData();
            int columnCount = rsMetaData.getColumnCount();
            
            // Build header dynamically
            StringBuilder header = new StringBuilder();
            StringBuilder separator = new StringBuilder();
            
            for (int i = 1; i <= columnCount; i++) {
                String columnName = rsMetaData.getColumnName(i);
                int displaySize = Math.max(columnName.length(), rsMetaData.getColumnDisplaySize(i));
                
                header.append(String.format("%-" + displaySize + "s", columnName)).append(" | ");
                separator.append(String.format("%-" + displaySize + "s", "-".repeat(displaySize))).append("-+-");
            }
            
            // Remove trailing separators
            if (header.length() > 3) header.setLength(header.length() - 3);
            if (separator.length() > 3) separator.setLength(separator.length() - 3);
            
            System.out.println(header.toString());
            System.out.println(separator.toString());
            
            // Display rows
            int rowCount = 0;
            while (rs.next()) {
                StringBuilder row = new StringBuilder();
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    if (value == null) value = "NULL";
                    
                    int displaySize = Math.max(rsMetaData.getColumnName(i).length(), 
                                              rsMetaData.getColumnDisplaySize(i));
                    row.append(String.format("%-" + displaySize + "s", value)).append(" | ");
                }
                
                if (row.length() > 3) row.setLength(row.length() - 3);
                System.out.println(row.toString());
                rowCount++;
            }
            
            System.out.printf("(%d rows)%n", rowCount);
            
        } catch (SQLException e) {
            System.err.println("Error displaying data with dynamic columns: " + e.getMessage());
        }
    }
    
    // Analyze column types for a specific table
    private static void analyzeColumnTypes(Connection conn, String tableName) {
        try {
            DatabaseMetaData dbMetaData = conn.getMetaData();
            
            System.out.printf("Column analysis for table: %s%n", tableName);
            
            try (ResultSet rs = dbMetaData.getColumns(null, null, tableName, null)) {
                while (rs.next()) {
                    String columnName = rs.getString("COLUMN_NAME");
                    String typeName = rs.getString("TYPE_NAME");
                    int columnSize = rs.getInt("COLUMN_SIZE");
                    int nullable = rs.getInt("NULLABLE");
                    String defaultValue = rs.getString("COLUMN_DEF");
                    
                    System.out.printf("  %s: %s(%d)", columnName, typeName, columnSize);
                    System.out.printf(" [%s]", getNullableName(nullable));
                    
                    if (defaultValue != null) {
                        System.out.printf(" Default: %s", defaultValue);
                    }
                    
                    System.out.println();
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error analyzing column types: " + e.getMessage());
        }
    }
    
    // Helper methods for metadata interpretation
    private static String getTransactionIsolationName(int level) {
        switch (level) {
            case Connection.TRANSACTION_NONE:
                return "None";
            case Connection.TRANSACTION_READ_UNCOMMITTED:
                return "Read Uncommitted";
            case Connection.TRANSACTION_READ_COMMITTED:
                return "Read Committed";
            case Connection.TRANSACTION_REPEATABLE_READ:
                return "Repeatable Read";
            case Connection.TRANSACTION_SERIALIZABLE:
                return "Serializable";
            default:
                return "Unknown (" + level + ")";
        }
    }
    
    private static String getSqlTypeName(int type) {
        switch (type) {
            case Types.INTEGER: return "INTEGER";
            case Types.BIGINT: return "BIGINT";
            case Types.SMALLINT: return "SMALLINT";
            case Types.DECIMAL: return "DECIMAL";
            case Types.NUMERIC: return "NUMERIC";
            case Types.FLOAT: return "FLOAT";
            case Types.REAL: return "REAL";
            case Types.DOUBLE: return "DOUBLE";
            case Types.CHAR: return "CHAR";
            case Types.VARCHAR: return "VARCHAR";
            case Types.LONGVARCHAR: return "LONGVARCHAR";
            case Types.DATE: return "DATE";
            case Types.TIME: return "TIME";
            case Types.TIMESTAMP: return "TIMESTAMP";
            case Types.BINARY: return "BINARY";
            case Types.VARBINARY: return "VARBINARY";
            case Types.LONGVARBINARY: return "LONGVARBINARY";
            case Types.NULL: return "NULL";
            case Types.OTHER: return "OTHER";
            case Types.JAVA_OBJECT: return "JAVA_OBJECT";
            case Types.DISTINCT: return "DISTINCT";
            case Types.STRUCT: return "STRUCT";
            case Types.ARRAY: return "ARRAY";
            case Types.BLOB: return "BLOB";
            case Types.CLOB: return "CLOB";
            case Types.REF: return "REF";
            case Types.DATALINK: return "DATALINK";
            case Types.BOOLEAN: return "BOOLEAN";
            case Types.ROWID: return "ROWID";
            case Types.NCHAR: return "NCHAR";
            case Types.NVARCHAR: return "NVARCHAR";
            case Types.LONGNVARCHAR: return "LONGNVARCHAR";
            case Types.NCLOB: return "NCLOB";
            case Types.SQLXML: return "SQLXML";
            case Types.REF_CURSOR: return "REF_CURSOR";
            case Types.TIME_WITH_TIMEZONE: return "TIME_WITH_TIMEZONE";
            case Types.TIMESTAMP_WITH_TIMEZONE: return "TIMESTAMP_WITH_TIMEZONE";
            default:
                return "UNKNOWN_TYPE_" + type;
        }
    }
    
    private static String getNullableName(int nullable) {
        switch (nullable) {
            case ResultSetMetaData.columnNoNulls:
                return "NOT NULL";
            case ResultSetMetaData.columnNullable:
                return "NULLABLE";
            case ResultSetMetaData.columnNullableUnknown:
                return "NULLABILITY UNKNOWN";
            default:
                return "UNKNOWN (" + nullable + ")";
        }
    }
    
    // Complete metadata demonstration
    public static void runCompleteMetadataDemo() {
        System.out.println("Starting Complete Metadata Demo...\n");
        demonstrateDatabaseMetadata();
        demonstrateResultSetMetadata();
        System.out.println("\nMetadata Demo Completed!");
    }
}
