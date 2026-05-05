package com.scms.controller;

import com.scms.dao.CourseDAO;
import com.scms.model.Course;
import io.javalin.http.Context;

import java.util.List;

public class CourseController {
    private static final CourseDAO courseDAO = new CourseDAO();

    public static void getAllCourses(Context ctx) {
        int page = ctx.queryParamAsClass("page", Integer.class).getOrDefault(1);
        int limit = ctx.queryParamAsClass("limit", Integer.class).getOrDefault(10);
        String search = ctx.queryParam("search");
        String sortBy = ctx.queryParam("sortBy");
        String order = ctx.queryParam("order");

        int offset = (page - 1) * limit;
        
        List<Course> courses = courseDAO.getCoursesPaged(offset, limit, search, sortBy, order);
        int total = courseDAO.countCourses(search);
        
        ctx.json(new com.scms.model.PaginatedResponse<>(courses, total, page, limit));
    }

    public static void getCourse(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        Course course = courseDAO.getCourseById(id);
        if (course != null) {
            ctx.json(course);
        } else {
            ctx.status(404).result("Course not found");
        }
    }

    public static void createCourse(Context ctx) {
        try {
            Course course = ctx.bodyAsClass(Course.class);
            courseDAO.insertCourse(course);
            ctx.status(201).json(course);
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void updateCourse(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        try {
            Course course = ctx.bodyAsClass(Course.class);
            course.setId(id);
            courseDAO.updateCourse(course);
            ctx.json(course);
        } catch (Exception e) {
            ctx.status(400).result("Invalid request body: " + e.getMessage());
        }
    }

    public static void deleteCourse(Context ctx) {
        int id = Integer.parseInt(ctx.pathParam("id"));
        courseDAO.deleteCourse(id);
        ctx.status(204);
    }
}
