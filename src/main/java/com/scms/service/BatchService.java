package com.scms.service;

import com.scms.model.Student;
import com.scms.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BatchService {
    
    // Batch insert multiple students
    public static boolean batchInsertStudents(List<Student> students) {
        System.out.println("=== Batch Insert Students ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            // Disable auto-commit for batch operations
            conn.setAutoCommit(false);
            
            String sql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            // Add all students to batch
            for (Student student : students) {
                pstmt.setString(1, student.getName());
                pstmt.setString(2, student.getEmail());
                pstmt.setDate(3, Date.valueOf(student.getDob()));
                pstmt.addBatch();
            }
            
            // Execute batch
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            System.out.println("Batch insert completed. " + results.length + " students added.");
            
            // Reset auto-commit
            conn.setAutoCommit(true);
            pstmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in batch insert: " + e.getMessage());
            return false;
        }
    }
    
    // Batch update multiple students
    public static boolean batchUpdateStudents(List<Student> students) {
        System.out.println("=== Batch Update Students ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            String sql = "UPDATE students SET name = ?, email = ?, dob = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (Student student : students) {
                pstmt.setString(1, student.getName());
                pstmt.setString(2, student.getEmail());
                pstmt.setDate(3, Date.valueOf(student.getDob()));
                pstmt.setInt(4, student.getId());
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            System.out.println("Batch update completed. " + results.length + " students updated.");
            
            conn.setAutoCommit(true);
            pstmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in batch update: " + e.getMessage());
            return false;
        }
    }
    
    // Batch delete multiple enrollments
    public static boolean batchDeleteEnrollments(List<Integer> enrollmentIds) {
        System.out.println("=== Batch Delete Enrollments ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            String sql = "DELETE FROM enrollments WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (Integer id : enrollmentIds) {
                pstmt.setInt(1, id);
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            System.out.println("Batch delete completed. " + results.length + " enrollments deleted.");
            
            conn.setAutoCommit(true);
            pstmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in batch delete: " + e.getMessage());
            return false;
        }
    }
    
    // Batch assign grades to multiple enrollments
    public static boolean batchAssignGrades(List<Integer> enrollmentIds, List<Double> grades) {
        System.out.println("=== Batch Assign Grades ===");
        
        if (enrollmentIds.size() != grades.size()) {
            System.err.println("Error: Enrollment IDs and grades lists must be of same size.");
            return false;
        }
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            String sql = "UPDATE enrollments SET grade = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (int i = 0; i < enrollmentIds.size(); i++) {
                pstmt.setDouble(1, grades.get(i));
                pstmt.setInt(2, enrollmentIds.get(i));
                pstmt.addBatch();
            }
            
            int[] results = pstmt.executeBatch();
            conn.commit();
            
            System.out.println("Batch grade assignment completed. " + results.length + " grades updated.");
            
            conn.setAutoCommit(true);
            pstmt.close();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error in batch grade assignment: " + e.getMessage());
            return false;
        }
    }
    
    // Demonstrate batch performance comparison
    public static void demonstrateBatchPerformance() {
        System.out.println("=== Batch Performance Demo ===");
        
        // Create test data
        List<Student> testStudents = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            testStudents.add(new Student(0, 
                "Test Student " + i, 
                "teststudent" + i + "@example.com", 
                LocalDate.of(2000, 1, 1),
                "password123"));
        }
        
        // Performance test 1: Individual inserts
        long startTime = System.currentTimeMillis();
        individualInsertTest(testStudents);
        long individualTime = System.currentTimeMillis() - startTime;
        
        // Performance test 2: Batch insert
        startTime = System.currentTimeMillis();
        batchInsertTest(testStudents);
        long batchTime = System.currentTimeMillis() - startTime;
        
        System.out.println("\n=== Performance Comparison ===");
        System.out.printf("Individual inserts: %d ms%n", individualTime);
        System.out.printf("Batch insert: %d ms%n", batchTime);
        System.out.printf("Performance improvement: %.2fx faster%n", (double) individualTime / batchTime);
    }
    
    private static void individualInsertTest(List<Student> students) {
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            String sql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (Student student : students) {
                pstmt.setString(1, student.getName() + "_individual");
                pstmt.setString(2, student.getEmail().replace("@", "_individual@"));
                pstmt.setDate(3, Date.valueOf(student.getDob()));
                pstmt.executeUpdate();
            }
            
            pstmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in individual insert test: " + e.getMessage());
        }
    }
    
    private static void batchInsertTest(List<Student> students) {
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            String sql = "INSERT INTO students (name, email, dob) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            
            for (Student student : students) {
                pstmt.setString(1, student.getName() + "_batch");
                pstmt.setString(2, student.getEmail().replace("@", "_batch@"));
                pstmt.setDate(3, Date.valueOf(student.getDob()));
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            conn.commit();
            conn.setAutoCommit(true);
            
            pstmt.close();
            
        } catch (SQLException e) {
            System.err.println("Error in batch insert test: " + e.getMessage());
        }
    }
    
    // Clean up test data
    public static void cleanupTestData() {
        System.out.println("=== Cleaning Up Test Data ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool();
             Statement stmt = conn.createStatement()) {
            
            // Delete test students
            int deleted = stmt.executeUpdate("DELETE FROM students WHERE name LIKE 'Test Student%'");
            System.out.println("Deleted " + deleted + " test students.");
            
        } catch (SQLException e) {
            System.err.println("Error cleaning up test data: " + e.getMessage());
        }
    }
}
