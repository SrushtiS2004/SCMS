package com.scms.service;

import com.scms.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConnectionPoolDemo {
    
    // Demo: Measure query execution with vs without pooling
    public static void demonstrateConnectionPooling() {
        System.out.println("=== Connection Pooling Performance Demo ===");
        
        // Test 1: Without connection pooling (creating new connections each time)
        long timeWithoutPooling = measureWithoutPooling();
        
        // Test 2: With connection pooling
        long timeWithPooling = measureWithPooling();
        
        // Test 3: Concurrent access test
        testConcurrentAccess();
        
        // Display results
        System.out.println("\n=== Performance Comparison Results ===");
        System.out.printf("Time without pooling: %d ms%n", timeWithoutPooling);
        System.out.printf("Time with pooling: %d ms%n", timeWithPooling);
        
        if (timeWithPooling > 0) {
            double improvement = (double) timeWithoutPooling / timeWithPooling;
            System.out.printf("Performance improvement: %.2fx faster%n", improvement);
        }
        
        // Show pool statistics
        DatabaseConnection.printPoolStatistics();
    }
    
    // Measure performance without connection pooling
    private static long measureWithoutPooling() {
        System.out.println("\n--- Testing without Connection Pooling ---");
        
        long startTime = System.currentTimeMillis();
        int numOperations = 50;
        
        try {
            for (int i = 0; i < numOperations; i++) {
                // Create new connection each time
                try (Connection conn = DatabaseConnection.getConnectionThreeString()) {
                    // Perform a simple query
                    performQuery(conn, "Query " + (i + 1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in without-pooling test: " + e.getMessage());
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.printf("Completed %d operations in %d ms%n", numOperations, duration);
        return duration;
    }
    
    // Measure performance with connection pooling
    private static long measureWithPooling() {
        System.out.println("\n--- Testing with Connection Pooling ---");
        
        long startTime = System.currentTimeMillis();
        int numOperations = 50;
        
        try {
            for (int i = 0; i < numOperations; i++) {
                // Get connection from pool
                try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
                    // Perform a simple query
                    performQuery(conn, "Query " + (i + 1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in with-pooling test: " + e.getMessage());
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.printf("Completed %d operations in %d ms%n", numOperations, duration);
        return duration;
    }
    
    // Perform a test query
    private static void performQuery(Connection conn, String queryName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1);
                // Simulate some processing
                try {
                    Thread.sleep(10); // 10ms processing time
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
    
    // Test concurrent access to connection pool
    private static void testConcurrentAccess() {
        System.out.println("\n--- Testing Concurrent Access ---");
        
        int numThreads = 10;
        int operationsPerThread = 5;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                for (int j = 0; j < operationsPerThread; j++) {
                    try {
                        try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
                            // Perform a query
                            String sql = "SELECT name FROM students WHERE id = ?";
                            PreparedStatement pstmt = conn.prepareStatement(sql);
                            pstmt.setInt(1, (threadId % 5) + 1); // Use student IDs 1-5
                            ResultSet rs = pstmt.executeQuery();
                            
                            if (rs.next()) {
                                String name = rs.getString("name");
                                // Simulate processing
                                Thread.sleep(20);
                            }
                            
                            rs.close();
                            pstmt.close();
                        }
                    } catch (SQLException | InterruptedException e) {
                        System.err.printf("Thread %d operation %d failed: %s%n", 
                                        threadId, j, e.getMessage());
                    }
                }
                System.out.printf("Thread %d completed%n", threadId);
            }, executor);
            
            futures.add(future);
        }
        
        // Wait for all threads to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .join();
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.printf("Concurrent test completed: %d threads, %d operations each in %d ms%n", 
                        numThreads, operationsPerThread, duration);
        
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    // Demonstrate pool configuration and monitoring
    public static void demonstratePoolConfiguration() {
        System.out.println("\n=== Connection Pool Configuration Demo ===");
        
        // Show initial pool statistics
        System.out.println("Initial pool statistics:");
        DatabaseConnection.printPoolStatistics();
        
        // Create multiple connections to test pool behavior
        List<Connection> connections = new ArrayList<>();
        
        try {
            System.out.println("\nAcquiring connections from pool...");
            for (int i = 0; i < 5; i++) {
                Connection conn = DatabaseConnection.getConnectionFromPool();
                connections.add(conn);
                System.out.printf("Acquired connection %d%n", i + 1);
                DatabaseConnection.printPoolStatistics();
            }
            
            // Simulate using connections
            System.out.println("\nSimulating connection usage...");
            Thread.sleep(1000);
            
            // Return connections to pool
            System.out.println("\nReturning connections to pool...");
            for (int i = 0; i < connections.size(); i++) {
                connections.get(i).close();
                System.out.printf("Returned connection %d%n", i + 1);
                DatabaseConnection.printPoolStatistics();
            }
            
        } catch (SQLException | InterruptedException e) {
            System.err.println("Error in pool configuration demo: " + e.getMessage());
        } finally {
            connections.clear();
        }
    }
    
    // Stress test the connection pool
    public static void stressTestConnectionPool() {
        System.out.println("\n=== Connection Pool Stress Test ===");
        
        int numOperations = 100;
        int numThreads = 20;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        
        List<CompletableFuture<Long>> futures = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < numOperations; i++) {
            final int operationId = i;
            CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
                long operationStart = System.currentTimeMillis();
                
                try {
                    try (Connection conn = DatabaseConnection.getConnectionFromPool()) {
                        // Perform a more complex query
                        String sql = "SELECT s.name, s.email, COUNT(e.course_id) as enrolled_courses " +
                                    "FROM students s LEFT JOIN enrollments e ON s.id = e.student_id " +
                                    "GROUP BY s.id, s.name, s.email ORDER BY s.name";
                        
                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery(sql)) {
                            
                            int studentCount = 0;
                            while (rs.next()) {
                                studentCount++;
                                // Simulate some processing
                                Thread.sleep(5);
                            }
                        }
                    }
                } catch (SQLException | InterruptedException e) {
                    System.err.printf("Stress test operation %d failed: %s%n", operationId, e.getMessage());
                }
                
                return System.currentTimeMillis() - operationStart;
            }, executor);
            
            futures.add(future);
        }
        
        // Wait for all operations to complete and collect results
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // Calculate statistics
        long totalOperationTime = futures.stream()
                .mapToLong(future -> future.join())
                .sum();
        
        double avgOperationTime = (double) totalOperationTime / numOperations;
        
        System.out.println("\n=== Stress Test Results ===");
        System.out.printf("Total operations: %d%n", numOperations);
        System.out.printf("Total time: %d ms%n", totalTime);
        System.out.printf("Average operation time: %.2f ms%n", avgOperationTime);
        System.out.printf("Operations per second: %.2f%n", (numOperations * 1000.0) / totalTime);
        
        DatabaseConnection.printPoolStatistics();
        
        executor.shutdown();
        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    // Complete connection pool demonstration
    public static void runCompleteDemo() {
        System.out.println("Starting Complete Connection Pool Demo...\n");
        
        demonstrateConnectionPooling();
        demonstratePoolConfiguration();
        stressTestConnectionPool();
        
        System.out.println("\nConnection Pool Demo Completed!");
    }
}
