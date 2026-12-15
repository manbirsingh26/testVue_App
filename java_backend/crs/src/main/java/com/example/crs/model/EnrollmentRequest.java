package com.example.crs.model;

public class EnrollmentRequest {
    private String studentId;
    private Long courseId;

    public EnrollmentRequest() {}

    public EnrollmentRequest(String studentId, Long courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
}
