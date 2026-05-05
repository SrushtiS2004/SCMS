package com.scms.config;

public class DatabaseConfig {
    // Database connection parameters
    public static final String DB_NAME = "studentdb";
    public static final String HOST = "localhost";
    public static final String PORT = "5432";
    public static final String USERNAME = "postgres";
    public static final String PASSWORD = "postgres"; // Change as needed
    
    // JDBC URL formats
    public static final String JDBC_URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME;
    public static final String JDBC_URL_WITH_PARAMS = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME + 
            "?user=" + USERNAME + "&password=" + PASSWORD + "&ssl=false";
    
    // Connection pool settings
    public static final int MAX_POOL_SIZE = 10;
    public static final int MIN_IDLE_CONNECTIONS = 2;
    public static final long CONNECTION_TIMEOUT = 30000;
    public static final long IDLE_TIMEOUT = 600000;
    public static final long MAX_LIFETIME = 1800000;
}
