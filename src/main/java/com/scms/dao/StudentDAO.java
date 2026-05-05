package com.scms.dao;

import com.scms.model.Student;
import com.scms.util.ConnectionManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * StudentDAO handles all CRUD operations for the students table.
 * Demonstrates Statement, PreparedStatement, and Batch execution.
 */
public class StudentDAO {

    // ─── INSERT (PreparedStatement) ───────────────────────────────────
    /**
     * Inserts a new student using PreparedStatement with parameters.
     * PDF Section 4: PreparedStatement demo.
     */
    public void insertStudent(Student student) {
        String sql = "INSERT INTO students (name, email, dob, password) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setDate(3, Date.valueOf(student.getDob()));
            pstmt.setString(4, student.getPassword() != null ? student.getPassword() : "password123");

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    student.setId(generatedKeys.getInt(1));
                }
                System.out.println("✅ Student inserted successfully! ID: " + student.getId());
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error inserting student: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────
    /**
     * Updates student details (name, email, dob) by ID.
     */
    public void updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, email = ?, dob = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getEmail());
            pstmt.setDate(3, Date.valueOf(student.getDob()));
            pstmt.setInt(4, student.getId());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Student updated successfully!");
            } else {
                System.out.println("⚠️ No student found with ID: " + student.getId());
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error updating student: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────
    /**
     * Deletes a student by ID.
     */
    public void deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Student deleted successfully!");
            } else {
                System.out.println("⚠️ No student found with ID: " + id);
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error deleting student: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── FETCH ALL (Statement) ────────────────────────────────────────
    /**
     * Fetches all students using a simple Statement.
     * PDF Section 4: Statement demo — SELECT * FROM students.
     */
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setDob(rs.getDate("dob").toLocalDate());
                students.add(s);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching students: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return students;
    }

    // ─── FETCH PAGINATED & SEARCH ─────────────────────────────────────
    public List<Student> getStudentsPaged(int offset, int limit, String search, String sortBy, String order) {
        List<Student> students = new ArrayList<>();
        // Basic validation for sortBy and order to prevent SQL injection
        String validSortBy = "id";
        if (sortBy != null && (sortBy.equals("name") || sortBy.equals("email") || sortBy.equals("dob"))) {
            validSortBy = sortBy;
        }
        String validOrder = (order != null && order.equalsIgnoreCase("desc")) ? "DESC" : "ASC";
        
        String sql = "SELECT * FROM students WHERE name ILIKE ? OR email ILIKE ? ORDER BY " + validSortBy + " " + validOrder + " LIMIT ? OFFSET ?";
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
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                if (rs.getDate("dob") != null) {
                    s.setDob(rs.getDate("dob").toLocalDate());
                }
                students.add(s);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching students paged: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return students;
    }

    public int countStudents(String search) {
        String sql = "SELECT COUNT(*) FROM students WHERE name ILIKE ? OR email ILIKE ?";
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
            System.err.println("❌ Error counting students: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return count;
    }

    // ─── FETCH BY ID ──────────────────────────────────────────────────
    /**
     * Fetches a single student by ID.
     */
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setDob(rs.getDate("dob").toLocalDate());
                return s;
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching student: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return null;
    }

    // ─── BATCH INSERT ─────────────────────────────────────────────────
    /**
     * Inserts multiple students at once using batch execution.
     * PDF Section 5: Batch Execution demo.
     */
    public void batchInsertStudents(List<Student> students) {
        String sql = "INSERT INTO students (name, email, dob, password) VALUES (?, ?, ?, ?)";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            conn.setAutoCommit(false); // Start transaction for batch

            PreparedStatement pstmt = conn.prepareStatement(sql);

            System.out.println("\n📦 Adding " + students.size() + " students to batch...");
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                pstmt.setString(1, s.getName());
                pstmt.setString(2, s.getEmail());
                pstmt.setDate(3, Date.valueOf(s.getDob()));
                pstmt.setString(4, s.getPassword() != null ? s.getPassword() : "password123");
                pstmt.addBatch();
                System.out.println("   ➕ Added to batch: " + s.getName());
            }

            System.out.println("\n⏳ Executing batch...");
            int[] results = pstmt.executeBatch();
            conn.commit();

            int successCount = 0;
            for (int result : results) {
                if (result >= 0 || result == Statement.SUCCESS_NO_INFO) {
                    successCount++;
                }
            }

            System.out.println("✅ Batch execution complete! " + successCount + "/" + students.size() + " students inserted.");

            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Batch insert failed: " + e.getMessage());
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
                } catch (SQLException e) {
                    // ignore
                }
            }
            ConnectionManager.closeConnection(conn);
        }
    }
}
