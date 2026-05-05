package com.scms.service;

import com.scms.util.DatabaseConnection;

import java.sql.*;

public class TransactionService {
    
    // Simple transaction example: Student course enrollment
    public static boolean enrollStudentInCourse(int studentId, int courseId) {
        System.out.println("=== Simple Transaction: Student Course Enrollment ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            // Disable auto-commit
            conn.setAutoCommit(false);
            
            try {
                // Step 1: Insert into enrollments
                String insertEnrollment = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, ?)";
                PreparedStatement pstmt1 = conn.prepareStatement(insertEnrollment);
                pstmt1.setInt(1, studentId);
                pstmt1.setInt(2, courseId);
                pstmt1.setNull(3, Types.DECIMAL); // Grade is null initially
                pstmt1.executeUpdate();
                pstmt1.close();
                
                // Step 2: Update course enrollment count (if we had such a field)
                // For now, we'll just log this step
                System.out.println("Step 1: Enrollment record created");
                System.out.println("Step 2: Course enrollment would be updated here");
                
                // If all steps succeed, commit the transaction
                conn.commit();
                System.out.println("Transaction committed successfully!");
                
                return true;
                
            } catch (SQLException e) {
                // If any step fails, rollback the transaction
                conn.rollback();
                System.err.println("Transaction rolled back due to error: " + e.getMessage());
                return false;
            } finally {
                // Reset auto-commit
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database error in enrollment transaction: " + e.getMessage());
            return false;
        }
    }
    
    // Transaction with savepoints: Enrolling in multiple courses
    public static boolean enrollStudentInMultipleCourses(int studentId, int[] courseIds) {
        System.out.println("=== Transaction with Savepoints: Multiple Course Enrollment ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            // Create initial savepoint
            Savepoint initialSavepoint = conn.setSavepoint("initial");
            System.out.println("Initial savepoint created");
            
            try {
                for (int i = 0; i < courseIds.length; i++) {
                    int courseId = courseIds[i];
                    
                    // Create savepoint before each enrollment
                    Savepoint courseSavepoint = conn.setSavepoint("course_" + i);
                    
                    try {
                        // Check if student exists
                        if (!studentExists(conn, studentId)) {
                            throw new SQLException("Student " + studentId + " does not exist");
                        }
                        
                        // Check if course exists
                        if (!courseExists(conn, courseId)) {
                            throw new SQLException("Course " + courseId + " does not exist");
                        }
                        
                        // Check if already enrolled
                        if (isAlreadyEnrolled(conn, studentId, courseId)) {
                            System.out.println("Student already enrolled in course " + courseId + ", skipping...");
                            continue;
                        }
                        
                        // Insert enrollment
                        String sql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, ?)";
                        PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setInt(1, studentId);
                        pstmt.setInt(2, courseId);
                        pstmt.setNull(3, Types.DECIMAL);
                        pstmt.executeUpdate();
                        pstmt.close();
                        
                        System.out.println("Successfully enrolled student " + studentId + " in course " + courseId);
                        
                    } catch (SQLException e) {
                        // Rollback to the savepoint for this specific course
                        conn.rollback(courseSavepoint);
                        System.err.println("Failed to enroll in course " + courseId + ": " + e.getMessage());
                        System.err.println("Rolled back to savepoint course_" + i);
                        
                        // Decide whether to continue with other courses or abort completely
                        if (e.getMessage().contains("does not exist")) {
                            // If student or course doesn't exist, abort completely
                            conn.rollback(initialSavepoint);
                            System.err.println("Critical error - aborting entire transaction");
                            return false;
                        }
                        // Otherwise, continue with next course
                    }
                }
                
                // Commit all successful enrollments
                conn.commit();
                System.out.println("Multiple course enrollment transaction committed successfully!");
                return true;
                
            } catch (SQLException e) {
                // Rollback everything
                conn.rollback(initialSavepoint);
                System.err.println("Transaction completely rolled back: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database error in multiple enrollment: " + e.getMessage());
            return false;
        }
    }
    
    // Complex transaction: Grade assignment with validation
    public static boolean assignGradeWithValidation(int studentId, int courseId, double grade) {
        System.out.println("=== Complex Transaction: Grade Assignment with Validation ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            Savepoint validationSavepoint = conn.setSavepoint("validation_complete");
            
            try {
                // Step 1: Validate grade range
                if (grade < 0 || grade > 100) {
                    throw new SQLException("Grade must be between 0 and 100");
                }
                
                // Step 2: Check if enrollment exists
                if (!isAlreadyEnrolled(conn, studentId, courseId)) {
                    throw new SQLException("No enrollment found for student " + studentId + " in course " + courseId);
                }
                
                // Step 3: Get previous grade (if any)
                double previousGrade = getPreviousGrade(conn, studentId, courseId);
                
                // Step 4: Update the grade
                String updateSql = "UPDATE enrollments SET grade = ? WHERE student_id = ? AND course_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(updateSql);
                pstmt.setDouble(1, grade);
                pstmt.setInt(2, studentId);
                pstmt.setInt(3, courseId);
                int rowsUpdated = pstmt.executeUpdate();
                pstmt.close();
                
                if (rowsUpdated == 0) {
                    throw new SQLException("No rows were updated");
                }
                
                // Step 5: Log the grade change (would typically go to an audit table)
                System.out.printf("Grade updated for Student %d, Course %d: %.1f -> %.1f%n", 
                                studentId, courseId, previousGrade, grade);
                
                // Step 6: Update student's average (if we had a cached average field)
                System.out.println("Student average would be updated here");
                
                conn.commit();
                System.out.println("Grade assignment transaction committed successfully!");
                return true;
                
            } catch (SQLException e) {
                conn.rollback(validationSavepoint);
                System.err.println("Grade assignment rolled back: " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database error in grade assignment: " + e.getMessage());
            return false;
        }
    }
    
    // Transaction with nested savepoints demonstration
    public static void demonstrateNestedSavepoints() {
        System.out.println("=== Nested Savepoints Demonstration ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            Savepoint mainSavepoint = conn.setSavepoint("main_operation");
            
            try {
                // First operation: Add a new course
                Savepoint courseSavepoint = conn.setSavepoint("add_course");
                try {
                    String sql = "INSERT INTO courses (name, credits) VALUES (?, ?)";
                    PreparedStatement pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, "Test Course for Savepoints");
                    pstmt.setInt(2, 3);
                    pstmt.executeUpdate();
                    pstmt.close();
                    System.out.println("Test course added successfully");
                } catch (SQLException e) {
                    conn.rollback(courseSavepoint);
                    System.err.println("Failed to add course, rolled back: " + e.getMessage());
                }
                
                // Second operation: Try to enroll multiple students
                Savepoint enrollmentSavepoint = conn.setSavepoint("enroll_students");
                try {
                    int[] courseIds = {1, 2, 999}; // Course 999 doesn't exist to trigger rollback
                    for (int courseId : courseIds) {
                        if (courseExists(conn, courseId)) {
                            String sql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, ?)";
                            PreparedStatement pstmt = conn.prepareStatement(sql);
                            pstmt.setInt(1, 1); // Student 1
                            pstmt.setInt(2, courseId);
                            pstmt.setNull(3, Types.DECIMAL);
                            pstmt.executeUpdate();
                            pstmt.close();
                            System.out.println("Enrolled student 1 in course " + courseId);
                        } else {
                            throw new SQLException("Course " + courseId + " does not exist");
                        }
                    }
                } catch (SQLException e) {
                    conn.rollback(enrollmentSavepoint);
                    System.err.println("Enrollment failed, rolled back: " + e.getMessage());
                }
                
                // Commit whatever succeeded
                conn.commit();
                System.out.println("Nested savepoints demo completed and committed");
                
            } catch (SQLException e) {
                conn.rollback(mainSavepoint);
                System.err.println("Main operation failed, complete rollback: " + e.getMessage());
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (SQLException e) {
            System.err.println("Database error in nested savepoints demo: " + e.getMessage());
        }
    }
    
    // Helper methods
    private static boolean studentExists(Connection conn, int studentId) throws SQLException {
        String sql = "SELECT 1 FROM students WHERE id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, studentId);
        ResultSet rs = pstmt.executeQuery();
        boolean exists = rs.next();
        rs.close();
        pstmt.close();
        return exists;
    }
    
    private static boolean courseExists(Connection conn, int courseId) throws SQLException {
        String sql = "SELECT 1 FROM courses WHERE id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, courseId);
        ResultSet rs = pstmt.executeQuery();
        boolean exists = rs.next();
        rs.close();
        pstmt.close();
        return exists;
    }
    
    private static boolean isAlreadyEnrolled(Connection conn, int studentId, int courseId) throws SQLException {
        String sql = "SELECT 1 FROM enrollments WHERE student_id = ? AND course_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, studentId);
        pstmt.setInt(2, courseId);
        ResultSet rs = pstmt.executeQuery();
        boolean enrolled = rs.next();
        rs.close();
        pstmt.close();
        return enrolled;
    }
    
    private static double getPreviousGrade(Connection conn, int studentId, int courseId) throws SQLException {
        String sql = "SELECT grade FROM enrollments WHERE student_id = ? AND course_id = ?";
        PreparedStatement pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, studentId);
        pstmt.setInt(2, courseId);
        ResultSet rs = pstmt.executeQuery();
        
        double grade = 0.0;
        if (rs.next()) {
            grade = rs.getDouble("grade");
            if (rs.wasNull()) {
                grade = 0.0;
            }
        }
        
        rs.close();
        pstmt.close();
        return grade;
    }
}
