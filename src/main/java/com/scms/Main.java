package com.scms;

import com.scms.controller.AuthController;
import com.scms.controller.CourseController;
import com.scms.controller.EnrollmentController;
import com.scms.controller.StudentController;
import com.scms.util.ConnectionPoolManager;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting SCMS REST API Server...");

        // Initialize connection pool
        ConnectionPoolManager.initialize();

        // Configure Jackson to handle Java 8 dates (LocalDate)
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Start Javalin
        Javalin app = Javalin.create(config -> {
            config.jsonMapper(new JavalinJackson(mapper, false));
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> {
                    it.anyHost(); // Allow frontend to access the API
                });
            });
        }).start(8081);

        // --- MIDDLEWARE ---
        app.before("/api/*", com.scms.middleware.JwtAuthMiddleware::handle);

        // --- ROUTES ---
        
        // Auth
        app.post("/api/auth/login", AuthController::login);
        app.post("/api/auth/signup", AuthController::signup);

        // Students
        app.get("/api/students", StudentController::getAllStudents);
        app.get("/api/students/{id}", StudentController::getStudent);
        app.post("/api/students", StudentController::createStudent);
        app.put("/api/students/{id}", StudentController::updateStudent);
        app.delete("/api/students/{id}", StudentController::deleteStudent);

        // Courses
        app.get("/api/courses", CourseController::getAllCourses);
        app.get("/api/courses/{id}", CourseController::getCourse);
        app.post("/api/courses", CourseController::createCourse);
        app.put("/api/courses/{id}", CourseController::updateCourse);
        app.delete("/api/courses/{id}", CourseController::deleteCourse);

        // Enrollments
        app.get("/api/enrollments", EnrollmentController::getAllEnrollments);
        app.get("/api/students/{studentId}/enrollments", EnrollmentController::getEnrollmentsByStudent);
        app.get("/api/students/{studentId}/gpa", EnrollmentController::getStudentGPA);
        app.post("/api/enrollments", EnrollmentController::enrollStudent);
        app.post("/api/enrollments/grade", EnrollmentController::assignGrade);

        System.out.println("Server started on port 8081!");
        
        // Add a shutdown hook to cleanly close connection pool
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            ConnectionPoolManager.close();
            System.out.println("Server shut down gracefully.");
        }));
    }
}
