package com.scms.controller;

import com.scms.dao.EnrollmentDAO;
import com.scms.service.TransactionManager;
import io.javalin.http.Context;

import java.util.List;

public class EnrollmentController {
    private static final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    // DTO for Enrollment Requests
    public static class EnrollmentRequest {
        public int studentId;
        public int courseId;
    }

    // DTO for Grade Requests
    public static class GradeRequest {
        public int studentId;
        public int courseId;
        public double grade;
    }

    public static void getAllEnrollments(Context ctx) {
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(1);
        int limit = ctx.queryParamAsClass("limit", Integer.class).getOrDefault(10);
        String search = ctx.queryParam("search");
        String sortBy = ctx.queryParam("sortBy");
        String order = ctx.queryParam("order");

        int offset = (page - 1) * limit;
        
        List<com.scms.model.EnrollmentDto> enrollments = enrollmentDAO.getEnrollmentsPaged(offset, limit, search, sortBy, order);
        int total = enrollmentDAO.countEnrollments(search);
        
        ctx.json(new com.scms.model.PaginatedResponse<>(enrollments, total, page, limit));
    }

    public static void getEnrollmentsByStudent(Context ctx) {
        int studentId = Integer.parseInt(ctx.pathParam("studentId"));
        List<com.scms.model.StudentEnrollmentDto> enrollments = enrollmentDAO.getEnrollmentsByStudent(studentId);
        ctx.json(enrollments);
    }

    public static void enrollStudent(Context ctx) {
        try {
            EnrollmentRequest req = ctx.bodyAsClass(EnrollmentRequest.class);
            String userRole = ctx.attribute("userRole");
            Integer userId = ctx.attribute("userId");

            if ("student".equals(userRole) && (userId == null || req.studentId != userId)) {
                ctx.status(403).result("Forbidden: You can only enroll yourself");
                return;
            }

            // Uses TransactionManager
            TransactionManager.enrollStudentInCourse(req.studentId, req.courseId);
            ctx.status(201).result("Student enrolled successfully");
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void assignGrade(Context ctx) {
        try {
            GradeRequest req = ctx.bodyAsClass(GradeRequest.class);
            enrollmentDAO.assignGradeCallable(req.studentId, req.courseId, req.grade);
            ctx.status(200).result("Grade assigned successfully");
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void getStudentGPA(Context ctx) {
        int studentId = Integer.parseInt(ctx.pathParam("studentId"));
        double gpa = enrollmentDAO.getStudentAvgCallable(studentId);
        ctx.json(gpa);
    }
}
