-- Stored Procedures and Functions for SCMS

-- Stored Procedure: assign_grade
CREATE OR REPLACE FUNCTION assign_grade(p_student_id INTEGER, p_course_id INTEGER, p_grade DECIMAL(5,2))
RETURNS VOID AS $$
BEGIN
    UPDATE enrollments 
    SET grade = p_grade 
    WHERE student_id = p_student_id AND course_id = p_course_id;
    
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Enrollment not found for student_id: % and course_id: %', p_student_id, p_course_id;
    END IF;
    
    IF p_grade < 0 OR p_grade > 100 THEN
        RAISE EXCEPTION 'Grade must be between 0 and 100, got: %', p_grade;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- Stored Function: get_student_avg
CREATE OR REPLACE FUNCTION get_student_avg(p_student_id INTEGER)
RETURNS DECIMAL(5,2) AS $$
DECLARE
    avg_grade DECIMAL(5,2);
BEGIN
    SELECT AVG(grade) INTO avg_grade
    FROM enrollments 
    WHERE student_id = p_student_id AND grade IS NOT NULL;
    
    IF avg_grade IS NULL THEN
        RETURN 0.0;
    END IF;
    
    RETURN avg_grade;
END;
$$ LANGUAGE plpgsql;

-- Additional useful functions

-- Function to get student GPA (same as get_student_avg but with different name for clarity)
CREATE OR REPLACE FUNCTION calculate_student_gpa(p_student_id INTEGER)
RETURNS DECIMAL(5,2) AS $$
BEGIN
    RETURN get_student_avg(p_student_id);
END;
$$ LANGUAGE plpgsql;

-- Function to get total credits for a student
CREATE OR REPLACE FUNCTION get_student_credits(p_student_id INTEGER)
RETURNS INTEGER AS $$
DECLARE
    total_credits INTEGER;
BEGIN
    SELECT COALESCE(SUM(c.credits), 0) INTO total_credits
    FROM enrollments e
    JOIN courses c ON e.course_id = c.id
    WHERE e.student_id = p_student_id;
    
    RETURN total_credits;
END;
$$ LANGUAGE plpgsql;

-- Procedure to enroll student in course with transaction handling
CREATE OR REPLACE FUNCTION enroll_student(p_student_id INTEGER, p_course_id INTEGER)
RETURNS BOOLEAN AS $$
BEGIN
    -- Check if student exists
    IF NOT EXISTS (SELECT 1 FROM students WHERE id = p_student_id) THEN
        RAISE EXCEPTION 'Student with ID % does not exist', p_student_id;
    END IF;
    
    -- Check if course exists
    IF NOT EXISTS (SELECT 1 FROM courses WHERE id = p_course_id) THEN
        RAISE EXCEPTION 'Course with ID % does not exist', p_course_id;
    END IF;
    
    -- Check if already enrolled
    IF EXISTS (SELECT 1 FROM enrollments WHERE student_id = p_student_id AND course_id = p_course_id) THEN
        RAISE EXCEPTION 'Student is already enrolled in this course';
    END IF;
    
    -- Insert enrollment
    INSERT INTO enrollments (student_id, course_id, grade)
    VALUES (p_student_id, p_course_id, NULL);
    
    RETURN TRUE;
EXCEPTION
    WHEN OTHERS THEN
        RAISE;
        RETURN FALSE;
END;
$$ LANGUAGE plpgsql;
