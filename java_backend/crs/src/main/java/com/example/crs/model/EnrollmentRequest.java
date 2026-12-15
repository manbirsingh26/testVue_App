package com.example.crs.model;

public class EnrollmentRequest {
	private String studentId;
    private Long courseId;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

}
