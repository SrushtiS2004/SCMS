package com.scms.middleware;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.scms.util.JwtUtil;
import io.javalin.http.Context;
import io.javalin.http.UnauthorizedResponse;
import io.javalin.http.ForbiddenResponse;

public class JwtAuthMiddleware {
    
    public static void handle(Context ctx) {
        String path = ctx.path();
        String method = ctx.method().name();
        
        // Skip CORS preflight requests (browser sends OPTIONS before actual request)
        if ("OPTIONS".equals(method)) {
            return;
        }
        
        // Skip authentication for login and signup routes
        if (path.startsWith("/api/auth/")) {
            return;
        }

        String header = ctx.header("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new UnauthorizedResponse("Missing or invalid token");
        }

        String token = header.substring(7);
        DecodedJWT decodedJWT = JwtUtil.verifyToken(token);
        
        if (decodedJWT == null) {
            throw new UnauthorizedResponse("Invalid or expired token");
        }

        // Store user info in context for controllers to access
        ctx.attribute("userId", decodedJWT.getClaim("id").asInt());
        ctx.attribute("userRole", decodedJWT.getClaim("role").asString());
        
        String role = ctx.attribute("userRole");
        
        // Admin-only write operations on students
        if (path.startsWith("/api/students") && "student".equals(role)) {
            if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method)) {
                throw new ForbiddenResponse("Admin access required");
            }
        }
        
        // Admin-only write operations on courses
        if (path.startsWith("/api/courses") && "student".equals(role)) {
            if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method)) {
                throw new ForbiddenResponse("Admin access required");
            }
        }

        // Admin-only: grade assignment and enrollment write operations
        if ("student".equals(role)) {
            if (path.startsWith("/api/enrollments/grade")) {
                throw new ForbiddenResponse("Admin access required");
            }
            if (path.equals("/api/enrollments") && ("PUT".equals(method) || "DELETE".equals(method))) {
                throw new ForbiddenResponse("Admin access required");
            }
        }
    }
}
