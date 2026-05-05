package com.scms.controller;

import com.scms.dao.StudentDAO;
import com.scms.model.Student;
import io.javalin.http.Context;

import java.time.LocalDate;
import java.util.List;

public class StudentController {
    private static final StudentDAO studentDAO = new StudentDAO();

    public static void getAllStudents(Context ctx) {
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(1);
        int limit = ctx.queryParamAsClass("limit", Integer.class).getOrDefault(10);
        String search = ctx.queryParam("search");
        String sortBy = ctx.queryParam("sortBy");
        String order = ctx.queryParam("order");

        int offset = (page - 1) * limit;
        
        List<Student> students = studentDAO.getStudentsPaged(offset, limit, search, sortBy, order);
        int total = studentDAO.countStudents(search);
        
        ctx.json(new com.scms.model.PaginatedResponse<>(students, total, page, limit));
    }

    public static void getStudent(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Student student = studentDAO.getStudentById(id);
        if (student != null) {
            ctx.json(student);
        } else {
            ctx.status(404).result("Student not found");
        }
    }

    public static void createStudent(Context ctx) {
        try {
            Student student = ctx.bodyAsClass(Student.class);
            studentDAO.insertStudent(student);
            ctx.status(201).json(student);
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void updateStudent(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            Student student = ctx.bodyAsClass(Student.class);
            student.setId(id);
            studentDAO.updateStudent(student);
            ctx.json(student);
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void deleteStudent(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        studentDAO.deleteStudent(id);
        ctx.status(204);
    }
}
