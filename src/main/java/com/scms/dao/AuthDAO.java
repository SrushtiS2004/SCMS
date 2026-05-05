package com.scms.dao;

import com.scms.model.Student;
import com.scms.util.ConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthDAO {

    public boolean adminLogin(String username, String password) {
        String sql = "SELECT * FROM admins WHERE username = ? AND password = ?";
        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            boolean success = rs.next();
            rs.close();
            pstmt.close();
            return success;
        } catch (SQLException e) {
            System.err.println("❌ Error checking admin login: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return false;
    }

    public Student studentLogin(String email, String password) {
        String sql = "SELECT * FROM students WHERE email = ? AND password = ?";
        Connection conn = null;
        try {
            conn = ConnectionManager.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setName(rs.getString("name"));
                s.setEmail(rs.getString("email"));
                s.setDob(rs.getDate("dob").toLocalDate());
                // Don't set password back on the returned object for security
                return s;
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            System.err.println("❌ Error checking student login: " + e.getMessage());
        } finally {
            ConnectionManager.closeConnection(conn);
        }
        return null;
    }
}
