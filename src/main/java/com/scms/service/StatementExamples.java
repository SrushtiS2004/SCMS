package com.scms.service;

import com.scms.util.DatabaseConnection;

import java.sql.*;

public class StatementExamples {
    
    // Example 1: Using Statement for simple query
    public static void demonstrateStatement() {
        System.out.println("\n=== Statement Example ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool();
             Statement stmt = conn.createStatement()) {
            
            // Simple query without parameters
            String sql = "SELECT * FROM students ORDER BY name";
            ResultSet rs = stmt.executeQuery(sql);
            
            System.out.println("All Students (using Statement):");
            while (rs.next()) {
                System.out.printf("ID: %d, Name: %s, Email: %s, DOB: %s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getDate("dob"));
            }
            
            rs.close();
            
        } catch (SQLException e) {
            System.err.println("Error in Statement example: " + e.getMessage());
        }
    }
    
    // Example 2: Using PreparedStatement for parameterized query
    public static void demonstratePreparedStatement() {
        System.out.println("\n=== PreparedStatement Example ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            // Insert student with parameters
            String insertSql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            
            insertStmt.setString(1, "Test Student");
            insertStmt.setString(2, "test.student@example.com");
            insertStmt.setDate(3, Date.valueOf(java.time.LocalDate.of(2000, 1, 1)));
            
            int rowsAffected = insertStmt.executeUpdate();
            System.out.println("Rows inserted: " + rowsAffected);
            
            // Query with parameters
            String selectSql = "SELECT * FROM students WHERE name LIKE ? ORDER BY id";
            PreparedStatement selectStmt = conn.prepareStatement(selectSql);
            selectStmt.setString(1, "%Test%");
            
            ResultSet rs = selectStmt.executeQuery();
            
            System.out.println("Students with 'Test' in name (using PreparedStatement):");
            while (rs.next()) {
                System.out.printf("ID: %d, Name: %s, Email: %s%n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"));
            }
            
            rs.close();
            insertStmt.close();
            selectStmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in PreparedStatement example: " + e.getMessage());
        }
    }
    
    // Example 3: Using CallableStatement for stored procedure
    public static void demonstrateCallableStatement() {
        System.out.println("\n=== CallableStatement Example ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            // Call stored procedure assign_grade
            String callSql = "{call assign_grade(?, ?, ?)}";
            CallableStatement cstmt = conn.prepareCall(callSql);
            
            // Set parameters for the stored procedure
            cstmt.setInt(1, 1); // student_id
            cstmt.setInt(2, 1); // course_id
            cstmt.setDouble(3, 95.0); // grade
            
            try {
                cstmt.execute();
                System.out.println("Grade assigned successfully using CallableStatement!");
            } catch (SQLException e) {
                System.err.println("Error calling stored procedure: " + e.getMessage());
            }
            
            cstmt.close();
            
            // Call stored function get_student_avg
            String functionSql = "{? = call get_student_avg(?)}";
            CallableStatement funcStmt = conn.prepareCall(functionSql);
            
            // Register output parameter
            funcStmt.registerOutParameter(1, Types.DECIMAL);
            funcStmt.setInt(2, 1); // student_id
            
            funcStmt.execute();
            
            double avgGrade = funcStmt.getDouble(1);
            System.out.printf("Average grade for student ID 1: %.2f%n", avgGrade);
            
            funcStmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in CallableStatement example: " + e.getMessage());
        }
    }
    
    // Example 4: Dynamic query building with PreparedStatement
    public static void demonstrateDynamicQuery() {
        System.out.println("\n=== Dynamic Query Example ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            // Build dynamic query based on conditions
            StringBuilder sql = new StringBuilder("SELECT s.name, s.email, c.name as course_name, e.grade ");
            sql.append("FROM students s ");
            sql.append("JOIN enrollments e ON s.id = e.student_id ");
            sql.append("JOIN courses c ON e.course_id = c.id ");
            
            boolean hasConditions = false;
            
            // Add condition for minimum grade
            double minGrade = 80.0;
            if (minGrade > 0) {
                sql.append("WHERE e.grade >= ? ");
                hasConditions = true;
            }
            
            sql.append("ORDER BY s.name, c.name");
            
            PreparedStatement pstmt = conn.prepareStatement(sql.toString());
            
            // Set parameters if conditions exist
            if (hasConditions) {
                pstmt.setDouble(1, minGrade);
            }
            
            ResultSet rs = pstmt.executeQuery();
            
            System.out.printf("Students with grades >= %.1f:%n", minGrade);
            while (rs.next()) {
                System.out.printf("Student: %s, Course: %s, Grade: %.1f%n",
                        rs.getString("name"),
                        rs.getString("course_name"),
                        rs.getDouble("grade"));
            }
            
            rs.close();
            pstmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in dynamic query example: " + e.getMessage());
        }
    }
    
    // Example 5: Batch operations with PreparedStatement
    public static void demonstrateBatchOperations() {
        System.out.println("\n=== Batch Operations Example ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            // Disable auto-commit for batch operations
            conn.setAutoCommit(false);
            
            String sql = "INSERT INTO courses (name, credits) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            // Add multiple courses to batch
            String[] courses = {"Advanced Java", "Machine Learning", "Cloud Computing"};
            int[] credits = {4, 3, 3};
            
            for (int i = 0; i < courses.length; i++) {
                pstmt.setString(1, courses[i]);
                pstmt.setInt(2, credits[i]);
                pstmt.addBatch();
            }
            
            // Execute batch
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            System.out.println("Batch insert completed. Results:");
            for (int i = 0; i < results.length; i++) {
                System.out.printf("Course %d: %d rows affected%n", i + 1, results[i]);
            }
            
            // Reset auto-commit
            conn.setAutoCommit(true);
            pstmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in batch operations example: " + e.getMessage());
        }
    }
}
