package com.example.crs.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.crs.model.Course;
import com.example.crs.model.CourseRepository;
import com.example.crs.model.EnrollmentRequest;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class EnrollmentController {

    @Autowired
    CourseRepository courseRepository;

    private final List<EnrollmentRequest> enrollments = new CopyOnWriteArrayList<>();

    // Enrolling a student in an existing course
    @PostMapping("/enrollments")
    public ResponseEntity<?> enrollCourse(@RequestBody EnrollmentRequest request) {
        // Check if studentId and courseId are provided
        if (request == null || request.getStudentId() == null || request.getStudentId().isBlank()
                || request.getCourseId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(errorBody("studentId and courseId are required."));
        }

        // Checking if the course exists in the course repository
        Optional<Course> course = courseRepository.findById(request.getCourseId());
        if (course.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(errorBody("Course with id " + request.getCourseId() + " does not exist."));
        }

        // Checking if the student is not already enrolled in this course
        boolean alreadyEnrolled = enrollments.stream().anyMatch(e ->
                e.getStudentId().equals(request.getStudentId())
                        && e.getCourseId().equals(request.getCourseId()));
        if (alreadyEnrolled) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(errorBody("Student is already enrolled in this course."));
        }

        // Saving the enrollment in memory
        enrollments.add(new EnrollmentRequest(request.getStudentId(), request.getCourseId()));

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }

    // Getting the courses enrolled by a student
    @GetMapping("/enrollments")
    public ResponseEntity<?> getEnrolledCourses(@RequestParam String studentId) {
        List<Map<String, Object>> result = new ArrayList<>();

        // Return matching enrollments with course details for the given studentId
        for (EnrollmentRequest e : enrollments) {
            if (e.getStudentId().equals(studentId)) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("studentId", e.getStudentId());
                item.put("courseId", e.getCourseId());
                courseRepository.findById(e.getCourseId()).ifPresent(c -> {
                    item.put("courseCode", c.getCode());
                    item.put("courseTitle", c.getCode() + " - " + c.getTitle());
                });
                result.add(item);
            }
        }

        return ResponseEntity.ok(result);
    }

    private Map<String, String> errorBody(String message) {
        Map<String, String> body = new HashMap<>();
        body.put("message", message);
        return body;
    }
}