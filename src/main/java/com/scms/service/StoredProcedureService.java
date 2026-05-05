package com.scms.service;

import com.scms.util.DatabaseConnection;

import java.sql.*;

public class StoredProcedureService {
    
    // Call stored procedure: assign_grade
    public static boolean assignGrade(int studentId, int courseId, double grade) {
        System.out.println("=== Calling Stored Procedure: assign_grade ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            String callSql = "{call assign_grade(?, ?, ?)}";
            CallableStatement cstmt = conn.prepareCall(callSql);
            
            // Set input parameters
            cstmt.setInt(1, studentId);
            cstmt.setInt(2, courseId);
            cstmt.setDouble(3, grade);
            
            try {
                cstmt.execute();
                System.out.printf("Grade %.1f assigned successfully to Student %d for Course %d%n", 
                                grade, studentId, courseId);
                return true;
                
            } catch (SQLException e) {
                System.err.println("Error assigning grade: " + e.getMessage());
                return false;
            } finally {
                cstmt.close();
            }
            
        } catch (SQLException e) {
            System.err.println("Database error in assignGrade: " + e.getMessage());
            return false;
        }
    }
    
    // Call stored function: get_student_avg
    public static double getStudentAverage(int studentId) {
        System.out.println("=== Calling Stored Function: get_student_avg ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            String functionSql = "{? = call get_student_avg(?)}";
            CallableStatement cstmt = conn.prepareCall(functionSql);
            
            // Register output parameter
            cstmt.registerOutParameter(1, Types.DECIMAL);
            
            // Set input parameter
            cstmt.setInt(2, studentId);
            
            cstmt.execute();
            
            double avgGrade = cstmt.getDouble(1);
            System.out.printf("Average grade for Student %d: %.2f%n", studentId, avgGrade);
            
            cstmt.close();
            return avgGrade;
            
        } catch (SQLException e) {
            System.err.println("Error getting student average: " + e.getMessage());
            return 0.0;
        }
    }
    
    // Call function: calculate_student_gpa
    public static double calculateStudentGPA(int studentId) {
        System.out.println("=== Calling Function: calculate_student_gpa ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            String functionSql = "{? = call calculate_student_gpa(?)}";
            CallableStatement cstmt = conn.prepareCall(functionSql);
            
            cstmt.registerOutParameter(1, Types.DECIMAL);
            cstmt.setInt(2, studentId);
            
            cstmt.execute();
            
            double gpa = cstmt.getDouble(1);
            System.out.printf("GPA for Student %d: %.2f%n", studentId, gpa);
            
            cstmt.close();
            return gpa;
            
        } catch (SQLException e) {
            System.err.println("Error calculating GPA: " + e.getMessage());
            return 0.0;
        }
    }
    
    // Call function: get_student_credits
    public static int getStudentCredits(int studentId) {
        System.out.println("=== Calling Function: get_student_credits ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            String functionSql = "{? = call get_student_credits(?)}";
            CallableStatement cstmt = conn.prepareCall(functionSql);
            
            cstmt.registerOutParameter(1, Types.INTEGER);
            cstmt.setInt(2, studentId);
            
            cstmt.execute();
            
            int credits = cstmt.getInt(1);
            System.out.printf("Total credits for Student %d: %d%n", studentId, credits);
            
            cstmt.close();
            return credits;
            
        } catch (SQLException e) {
            System.err.println("Error getting student credits: " + e.getMessage());
            return 0;
        }
    }
    
    // Call procedure: enroll_student
    public static boolean enrollStudent(int studentId, int courseId) {
        System.out.println("=== Calling Stored Procedure: enroll_student ===");
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            
            String functionSql = "{? = call enroll_student(?, ?)}";
            CallableStatement cstmt = conn.prepareCall(functionSql);
            
            // Register output parameter (returns Boolean)
            cstmt.registerOutParameter(1, Types.BOOLEAN);
            
            // Set input parameters
            cstmt.setInt(2, studentId);
            cstmt.setInt(3, courseId);
            
            cstmt.execute();
            
            boolean success = cstmt.getBoolean(1);
            
            if (success) {
                System.out.printf("Student %d successfully enrolled in Course %d%n", studentId, courseId);
            } else {
                System.out.printf("Failed to enroll Student %d in Course %d%n", studentId, courseId);
            }
            
            cstmt.close();
            return success;
            
        } catch (SQLException e) {
            System.err.println("Error enrolling student: " + e.getMessage());
            return false;
        }
    }
    
    // Demonstrate all stored procedures and functions
    public static void demonstrateAllStoredProcedures() {
        System.out.println("\n=== Stored Procedures and Functions Demo ===");
        
        try {
            // Test assign_grade procedure
            System.out.println("\n1. Testing assign_grade procedure:");
            assignGrade(1, 2, 88.5);
            
            // Test get_student_avg function
            System.out.println("\n2. Testing get_student_avg function:");
            double avg1 = getStudentAverage(1);
            
            // Test calculate_student_gpa function
            System.out.println("\n3. Testing calculate_student_gpa function:");
            double gpa1 = calculateStudentGPA(1);
            
            // Test get_student_credits function
            System.out.println("\n4. Testing get_student_credits function:");
            int credits1 = getStudentCredits(1);
            
            // Test enroll_student procedure
            System.out.println("\n5. Testing enroll_student procedure:");
            enrollStudent(1, 6); // Enroll student 1 in course 6
            
            // Test with a different student
            System.out.println("\n6. Testing with Student 2:");
            double avg2 = getStudentAverage(2);
            double gpa2 = calculateStudentGPA(2);
            int credits2 = getStudentCredits(2);
            
            // Assign a new grade and test again
            System.out.println("\n7. Assigning new grade and testing again:");
            assignGrade(2, 3, 92.0);
            double newAvg = getStudentAverage(2);
            
            System.out.println("\n=== Demo Summary ===");
            System.out.printf("Student 1 - Avg: %.2f, GPA: %.2f, Credits: %d%n", avg1, gpa1, credits1);
            System.out.printf("Student 2 - Old Avg: %.2f, New Avg: %.2f, GPA: %.2f, Credits: %d%n", 
                            avg2, newAvg, gpa2, credits2);
            
        } catch (Exception e) {
            System.err.println("Error in stored procedures demo: " + e.getMessage());
        }
    }
    
    // Batch grade assignment using stored procedure
    public static void batchAssignGrades(int[][] studentCoursePairs, double[] grades) {
        System.out.println("=== Batch Grade Assignment using Stored Procedure ===");
        
        if (studentCoursePairs.length != grades.length) {
            System.err.println("Error: Arrays must be of same length");
            return;
        }
        
        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
            conn.setAutoCommit(false);
            
            for (int i = 0; i < studentCoursePairs.length; i++) {
                String callSql = "{call assign_grade(?, ?, ?)}";
                CallableStatement cstmt = conn.prepareCall(callSql);
                
                cstmt.setInt(1, studentCoursePairs[i][0]); // student_id
                cstmt.setInt(2, studentCoursePairs[i][1]); // course_id
                cstmt.setDouble(3, grades[i]); // grade
                
                try {
                    cstmt.execute();
                    System.out.printf("Assigned grade %.1f to Student %d for Course %d%n", 
                                    grades[i], studentCoursePairs[i][0], studentCoursePairs[i][1]);
                } catch (SQLException e) {
                    System.err.printf("Error assigning grade to Student %d, Course %d: %s%n", 
                                    studentCoursePairs[i][0], studentCoursePairs[i][1], e.getMessage());
                    conn.rollback();
                    return;
                } finally {
                    cstmt.close();
                }
            }
            
            conn.commit();
            System.out.println("Batch grade assignment completed successfully!");
            conn.setAutoCommit(true);
            
        } catch (SQLException e) {
            System.err.println("Error in batch grade assignment: " + e.getMessage());
        }
    }
}
