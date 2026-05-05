package com.scms.controller;

import com.scms.dao.AuthDAO;
import com.scms.dao.StudentDAO;
import com.scms.model.Student;
import io.javalin.http.Context;

import com.scms.util.JwtUtil;

public class AuthController {
    private static final AuthDAO authDAO = new AuthDAO();
    private static final StudentDAO studentDAO = new StudentDAO();

    public static class LoginRequest {
        public String role;
        public String identifier; // email for student, username for admin
        public String password;
    }

    public static class AuthResponse {
        public boolean success;
        public String role;
        public Student studentData; // null for admin
        public String message;
        public String token; // The JWT token
        
        public AuthResponse(boolean success, String role, Student studentData, String message, String token) {
            this.success = success;
            this.role = role;
            this.studentData = studentData;
            this.message = message;
            this.token = token;
        }
    }

    public static void login(Context ctx) {
        try {
            LoginRequest req = ctx.bodyAsClass(LoginRequest.class);
            
            if ("admin".equals(req.role)) {
                if (authDAO.adminLogin(req.identifier, req.password)) {
                    String token = JwtUtil.generateToken(req.identifier, "admin", 0);
                    ctx.json(new AuthResponse(true, "admin", null, "Login successful", token));
                } else {
                    ctx.status(401).json(new AuthResponse(false, null, null, "Invalid admin credentials", null));
                }
            } else if ("student".equals(req.role)) {
                Student s = authDAO.studentLogin(req.identifier, req.password);
                if (s != null) {
                    String token = JwtUtil.generateToken(req.identifier, "student", s.getId());
                    ctx.json(new AuthResponse(true, "student", s, "Login successful", token));
                } else {
                    ctx.status(401).json(new AuthResponse(false, null, null, "Invalid student credentials", null));
                }
            } else {
                ctx.status(400).result("Invalid role specified");
            }
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void signup(Context ctx) {
        try {
            Student student = ctx.bodyAsClass(Student.class);
            // Check if password is provided
            if(student.getPassword() == null || student.getPassword().trim().isEmpty()) {
                ctx.status(400).result("Password is required");
                return;
            }
            studentDAO.insertStudent(student);
            ctx.status(201).json(student);
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }
}
