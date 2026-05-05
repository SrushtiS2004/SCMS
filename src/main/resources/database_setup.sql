-- Student Course Management System Database Schema
-- Create database (run this separately if needed)
-- CREATE DATABASE studentdb;

-- Use the database
-- \c studentdb;

-- Drop existing tables if they exist (for fresh setup)
DROP TABLE IF EXISTS enrollments CASCADE;
DROP TABLE IF EXISTS courses CASCADE;
DROP TABLE IF EXISTS students CASCADE;

-- Create students table
CREATE TABLE students (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    dob DATE NOT NULL
);

-- Create courses table
CREATE TABLE courses (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    credits INTEGER NOT NULL CHECK (credits > 0)
);

-- Create enrollments table
CREATE TABLE enrollments (
    id SERIAL PRIMARY KEY,
    student_id INTEGER NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    course_id INTEGER NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    grade DECIMAL(5,2) CHECK (grade >= 0 AND grade <= 100),
    UNIQUE(student_id, course_id) -- Prevent duplicate enrollments
);

-- Insert sample data
INSERT INTO students (name, email, dob) VALUES
('John Doe', 'john.doe@example.com', '2000-01-15'),
('Jane Smith', 'jane.smith@example.com', '2001-03-22'),
('Bob Johnson', 'bob.johnson@example.com', '1999-11-08'),
('Alice Brown', 'alice.brown@example.com', '2000-07-30'),
('Charlie Wilson', 'charlie.wilson@example.com', '2001-02-14');

INSERT INTO courses (name, credits) VALUES
('Introduction to Computer Science', 3),
('Data Structures and Algorithms', 4),
('Database Management Systems', 3),
('Software Engineering', 4),
('Web Development', 3),
('Artificial Intelligence', 4);

INSERT INTO enrollments (student_id, course_id, grade) VALUES
(1, 1, 85.5),
(1, 2, 78.0),
(2, 1, 92.0),
(2, 3, 88.5),
(3, 2, 76.0),
(3, 4, 81.0),
(4, 5, 89.0),
(5, 6, NULL); -- Grade not assigned yet

-- Create indexes for better performance
CREATE INDEX idx_enrollments_student_id ON enrollments(student_id);
CREATE INDEX idx_enrollments_course_id ON enrollments(course_id);
CREATE INDEX idx_students_email ON students(email);
