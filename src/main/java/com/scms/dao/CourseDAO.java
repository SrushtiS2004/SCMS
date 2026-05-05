package com.scms.dao;

import com.scms.model.Course;
import com.scms.util.ConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CourseDAO handles all CRUD operations for the courses table.
 */
public class CourseDAO {

    // ─── INSERT ───────────────────────────────────────────────────────
    /**
     * Inserts a new course.
     */
    public void insertCourse(Course course) {
        String sql = "INSERT INTO courses (name, credits) VALUES (?, ?)";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, course.getName());
            pstmt.setInt(2, course.getCredits());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    course.setId(generatedKeys.getInt(1));
                }
                System.out.println("✅ Course added successfully! ID: " + course.getId());
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error inserting course: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── UPDATE ───────────────────────────────────────────────────────
    /**
     * Updates course details (name, credits) by ID.
     */
    public void updateCourse(Course course) {
        String sql = "UPDATE courses SET name = ?, credits = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, course.getName());
            pstmt.setInt(2, course.getCredits());
            pstmt.setInt(3, course.getId());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Course updated successfully!");
            } else {
                System.out.println("⚠️ No course found with ID: " + course.getId());
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error updating course: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── DELETE ───────────────────────────────────────────────────────
    /**
     * Deletes a course by ID.
     */
    public void deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Course deleted successfully!");
            } else {
                System.out.println("⚠️ No course found with ID: " + id);
            }
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error deleting course: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
    }

    // ─── FETCH ALL ────────────────────────────────────────────────────
    /**
     * Fetches all courses.
     */
    public List<Course> getAllCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY id";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setCredits(rs.getInt("credits"));
                courses.add(c);
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching courses: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return courses;
    }

    // ─── FETCH PAGINATED & SEARCH ─────────────────────────────────────
    public List<Course> getCoursesPaged(int offset, int limit, String search, String sortBy, String order) {
        List<Course> courses = new ArrayList<>();
        String validSortBy = "id";
        if (sortBy != null && (sortBy.equals("name") || sortBy.equals("credits"))) {
            validSortBy = sortBy;
        }
        String validOrder = (order != null && order.equalsIgnoreCase("desc")) ? "DESC" : "ASC";
        
        String sql = "SELECT * FROM courses WHERE name ILIKE ? ORDER BY " + validSortBy + " " + validOrder + " LIMIT ? OFFSET ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + (search != null ? search : "") + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setInt(2, limit);
            pstmt.setInt(3, offset);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setCredits(rs.getInt("credits"));
                courses.add(c);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching courses paged: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return courses;
    }

    public int countCourses(String search) {
        String sql = "SELECT COUNT(*) FROM courses WHERE name ILIKE ?";
        Connection conn = null;
        int count = 0;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String searchPattern = "%" + (search != null ? search : "") + "%";
            pstmt.setString(1, searchPattern);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                count = rs.getInt(1);
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error counting courses: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return count;
    }

    // ─── FETCH BY ID ──────────────────────────────────────────────────
    /**
     * Fetches a single course by ID.
     */
    public Course getCourseById(int id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        Connection conn = null;

        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setCredits(rs.getInt("credits"));
                return c;
            }

            rs.close();
            pstmt.close();

        } catch (SQLException e) {
            System.err.println("❌ Error fetching course: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return null;
    }
}
