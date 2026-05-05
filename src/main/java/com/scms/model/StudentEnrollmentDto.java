package com.scms.model;

public class StudentEnrollmentDto {
    private int id;
    private String courseName;
    private int credits;
    private Double grade;
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    
    public Double getGrade() { return grade; }
    public void setGrade(Double grade) { this.grade = grade; }
}
