package com.scms.service;

import com.scms.util.ConnectionManager;

import java.sql.*;
import java.util.List;

/**
 * TransactionManager demonstrates transaction management with
 * commit, rollback, and savepoints.
 * PDF Section 7: Transaction Management.
 */
public class TransactionManager {

    // ─── Single Course Enrollment with Transaction ────────────────────
    /**
     * Enrolls a student in a course within a transaction.
     * Step 1: Insert into enrollments.
     * Step 2: (Simulated) Deduct course credits.
     * Rolls back if any step fails.
     */
    public static void enrollStudentInCourse(int studentId, int courseId) {
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            System.out.println("\n🔄 Starting transaction: Enroll Student " + studentId + " in Course " + courseId);

            // Step 1: Insert enrollment
            System.out.println("   Step 1: Inserting enrollment record...");
            String insertSql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, NULL)";
            PreparedStatement pstmt = conn.prepareStatement(insertSql);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);
            pstmt.executeUpdate();
            System.out.println("   ✅ Step 1 complete: Enrollment inserted.");
            pstmt.close();

            // Step 2: Simulated credit deduction (log the credits for the course)
            System.out.println("   Step 2: Verifying course credits...");
            String creditSql = "SELECT credits FROM courses WHERE id = ?";
            PreparedStatement creditStmt = conn.prepareStatement(creditSql);
            creditStmt.setInt(1, courseId);
            ResultSet rs = creditStmt.executeQuery();
            if (rs.next()) {
                int credits = rs.getInt("credits");
                System.out.println("   ✅ Step 2 complete: Course has " + credits + " credits. (Credits deducted from student quota)");
            } else {
                throw new SQLException("Course not found with ID: " + courseId);
            }
            rs.close();
            creditStmt.close();

            // COMMIT the transaction
            conn.commit();
            System.out.println("✅ Transaction committed successfully! Student enrolled.");

        } catch (SQLException e) {
            System.err.println("❌ Transaction failed: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("🔄 Transaction rolled back.");
                } catch (SQLException ex) {
                    System.err.println("Error during rollback: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) { /* ignore */ }
            }
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── Multiple Course Enrollment with Savepoints ───────────────────
    /**
     * Enrolls a student in multiple courses using Savepoints.
     * Each course enrollment gets its own savepoint.
     * If one fails, only that savepoint is rolled back — others succeed.
     * PDF Section 7: Savepoint demo.
     */
    public static void enrollStudentInMultipleCourses(int studentId, List<Integer> courseIds) {
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            conn.setAutoCommit(false); // BEGIN TRANSACTION

            System.out.println("\n🔄 Starting multi-course enrollment for Student " + studentId);
            System.out.println("   Courses to enroll: " + courseIds);

            String insertSql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, NULL)";
            int successCount = 0;

            for (int courseId : courseIds) {
                // Create a savepoint for each course enrollment
                Savepoint savepoint = conn.setSavepoint("course_" + courseId);
                System.out.println("\n   📌 Savepoint created: course_" + courseId);

                try {
                    PreparedStatement pstmt = conn.prepareStatement(insertSql);
                    pstmt.setInt(1, studentId);
                    pstmt.setInt(2, courseId);
                    pstmt.executeUpdate();
                    pstmt.close();

                    System.out.println("   ✅ Enrolled in Course " + courseId + " successfully.");
                    successCount++;

                } catch (SQLException e) {
                    // Rollback only this savepoint, not the entire transaction
                    conn.rollback(savepoint);
                    System.out.println("   ❌ Failed to enroll in Course " + courseId + ": " + e.getMessage());
                    System.out.println("   🔄 Rolled back to savepoint: course_" + courseId);
                }
            }

            // COMMIT all successful enrollments
            conn.commit();
            System.out.println("\n✅ Multi-course enrollment complete! " +
                    successCount + "/" + courseIds.size() + " courses enrolled successfully.");

        } catch (SQLException e) {
            System.err.println("❌ Transaction error: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("🔄 Entire transaction rolled back.");
                } catch (SQLException ex) {
                    System.err.println("Error during rollback: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) { /* ignore */ }
            }
            ConnectionManager.closeConnection(conn);
        }
    }
}
