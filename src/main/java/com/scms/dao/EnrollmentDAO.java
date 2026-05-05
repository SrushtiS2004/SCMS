package com.scms.dao;

import com.scms.model.Enrollment;
import com.scms.model.EnrollmentDto;
import com.scms.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EnrollmentDAO handles CRUD operations for the enrollments table.
 * Demonstrates CallableStatement for stored procedures/functions.
 */
public class EnrollmentDAO {

    // ─── INSERT ENROLLMENT ────────────────────────────────────────────
    /**
     * Inserts a new enrollment with grade = NULL initially.
     */
    public void insertEnrollment(int studentId, int courseId) {
        String sql = "INSERT INTO enrollments (student_id, course_id, grade) VALUES (?, ?, NULL)";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, studentId);
            pstmt.setInt(2, courseId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet keys = pstmt.getGeneratedKeys();
                if (keys.next()) {
                    System.out.println("✅ Enrollment created successfully! ID: " + keys.getInt(1));
                }
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error creating enrollment: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── UPDATE GRADE ─────────────────────────────────────────────────
    /**
     * Updates the grade for a specific enrollment.
     */
    public void updateGrade(int studentId, int courseId, double grade) {
        String sql = "UPDATE enrollments SET grade = ? WHERE student_id = ? AND course_id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, grade);
            pstmt.setInt(2, studentId);
            pstmt.setInt(3, courseId);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Grade updated successfully!");
            } else {
                System.out.println("⚠️ No enrollment found for Student ID: " + studentId + ", Course ID: " + courseId);
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error updating grade: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── DELETE ENROLLMENT ────────────────────────────────────────────
    /**
     * Deletes an enrollment by ID.
     */
    public void deleteEnrollment(int id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Enrollment deleted successfully!");
            } else {
                System.out.println("⚠️ No enrollment found with ID: " + id);
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error deleting enrollment: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── FETCH BY STUDENT ─────────────────────────────────────────────
    /**
     * Fetches all enrollments for a specific student.
     */
    public List<com.scms.model.StudentEnrollmentDto> getEnrollmentsByStudent(int studentId) {
        List<com.scms.model.StudentEnrollmentDto> enrollments = new ArrayList<>();
        String sql = "SELECT e.id, c.name AS course_name, c.credits, e.grade " +
                     "FROM enrollments e JOIN courses c ON e.course_id = c.id " +
                     "WHERE e.student_id = ? ORDER BY e.id";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                com.scms.model.StudentEnrollmentDto dto = new com.scms.model.StudentEnrollmentDto();
                dto.setId(rs.getInt("id"));
                dto.setCourseName(rs.getString("course_name"));
                dto.setCredits(rs.getInt("credits"));
                double grade = rs.getDouble("grade");
                if (!rs.wasNull()) {
                    dto.setGrade(grade);
                }
                enrollments.add(dto);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching enrollments: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return enrollments;
    }

    // ─── FETCH ALL ENROLLMENTS ────────────────────────────────────────
    /**
     * Fetches all enrollments with student name and course name.
     */
    public List<String> getAllEnrollments() {
        List<String> enrollments = new ArrayList<>();
        String sql = "SELECT e.id, s.name AS student_name, c.name AS course_name, e.grade " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "ORDER BY e.id";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                int id = rs.getInt("id");
                String studentName = rs.getString("student_name");
                String courseName = rs.getString("course_name");
                double grade = rs.getDouble("grade");
                boolean gradeNull = rs.wasNull();

                String entry = String.format("  [%d] %-20s → %-30s | Grade: %s",
                        id, studentName, courseName,
                        gradeNull ? "Not assigned" : String.format("%.2f", grade));
                enrollments.add(entry);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching enrollments: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return enrollments;
    }

    // ─── FETCH PAGINATED ENROLLMENTS ──────────────────────────────────
    public List<EnrollmentDto> getEnrollmentsPaged(int offset, int limit, String search, String sortBy, String order) {
        List<EnrollmentDto> enrollments = new ArrayList<>();
        
        String validSortBy = "e.id";
        if (sortBy != null) {
            if (sortBy.equals("studentName")) validSortBy = "s.name";
            else if (sortBy.equals("courseName")) validSortBy = "c.name";
            else if (sortBy.equals("grade")) validSortBy = "e.grade";
        }
        String validOrder = (order != null && order.equalsIgnoreCase("desc")) ? "DESC" : "ASC";

        String sql = "SELECT e.id, e.student_id, s.name AS student_name, e.course_id, c.name AS course_name, e.grade " +
                     "FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE s.name ILIKE ? OR c.name ILIKE ? " +
                     "ORDER BY " + validSortBy + " " + validOrder + " LIMIT ? OFFSET ?";
        
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + (search != null ? search : "") + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setInt(3, limit);
            pstmt.setInt(4, offset);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                EnrollmentDto dto = new EnrollmentDto();
                dto.setId(rs.getInt("id"));
                dto.setStudentId(rs.getInt("student_id"));
                dto.setStudentName(rs.getString("student_name"));
                dto.setCourseId(rs.getInt("course_id"));
                dto.setCourseName(rs.getString("course_name"));
                double grade = rs.getDouble("grade");
                if (!rs.wasNull()) {
                    dto.setGrade(grade);
                }
                enrollments.add(dto);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching enrollments paged: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return enrollments;
    }

    public int countEnrollments(String search) {
        String sql = "SELECT COUNT(*) FROM enrollments e " +
                     "JOIN students s ON e.student_id = s.id " +
                     "JOIN courses c ON e.course_id = c.id " +
                     "WHERE s.name ILIKE ? OR c.name ILIKE ?";
        Connection conn = null;
        int count = 0;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + (search != null ? search : "") + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                count = rs.getInt(1);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error counting enrollments: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return count;
    }

    // ─── CALLABLE STATEMENT: assign_grade (Stored Procedure) ─────────
    /**
     * Calls the assign_grade stored procedure using CallableStatement.
     * PDF Section 4 & 6: CallableStatement demo.
     */
    public void assignGradeCallable(int studentId, int courseId, double grade) throws Exception {
        String sql = "{ CALL assign_grade(?, ?, ?) }";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            CallableStatement cstmt = conn.prepareCall(sql);
            cstmt.setInt(1, studentId);
            cstmt.setInt(2, courseId);
            cstmt.setBigDecimal(3, java.math.BigDecimal.valueOf(grade));

            cstmt.execute();
            System.out.println("✅ Grade assigned successfully via stored procedure!");
            System.out.println("   Student ID: " + studentId + ", Course ID: " + courseId + ", Grade: " + grade);

            cstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error calling assign_grade procedure: " + e.getMessage());
            throw new Exception(e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── CALLABLE STATEMENT: get_student_avg (Stored Function) ───────
    /**
     * Calls the get_student_avg stored function using CallableStatement.
     * PDF Section 4 & 6: CallableStatement demo for functions.
     */
    public double getStudentAvgCallable(int studentId) {
        String sql = "{ ? = CALL get_student_avg(?) }";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            CallableStatement cstmt = conn.prepareCall(sql);
            cstmt.registerOutParameter(1, Types.NUMERIC);
            cstmt.setInt(2, studentId);

            cstmt.execute();
            double avg = cstmt.getDouble(1);

            System.out.println("📊 Student GPA (Avg Grade): " + String.format("%.2f", avg));

            cstmt.close();
            return avg;

        } catch (SQLException e) {
            System.err.println("❌ Error calling get_student_avg function: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return 0.0;
    }
}
