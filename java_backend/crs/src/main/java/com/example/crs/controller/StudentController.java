package com.example.crs.controller; // <-- Make sure this matches your controller package!

import com.example.crs.model.Student; // <-- Make sure this matches your Student model package!
import com.example.crs.model.StudentLoginRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@CrossOrigin(origins = "http://localhost:5173") // Allows Vue frontend requests (or use origins = "*" if your port differs)
@RestController
@RequestMapping("/api")
public class StudentController {

    // In-memory data store to hold registered students
    private static final Map<String, Student> studentDatabase = new ConcurrentHashMap<>();

    // Initialize default test account (1001 / 123456) when server starts
    static {
        studentDatabase.put("1001", new Student("1001", "123456", "Test Student", "test@student.edu"));
    }

    // Task 3: Refactored Login Endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody StudentLoginRequest loginRequest) {
        String userId = loginRequest.getUserId();
        String password = loginRequest.getPassword();
        String role = loginRequest.getRole(); // "STUDENT" or "FACULTY"
        Map<String, Object> response = new HashMap<>();

        if (userId == null || userId.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            response.put("status", "error");
            response.put("message", "User ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // 1. Faculty login (hardcoded test account)
        if ("FACULTY".equals(role)) {
            if ("faculty1".equals(userId) && "123".equals(password)) {
                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "FACULTY");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "Invalid Faculty credentials.");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        }

        // 2. Student login (userId = student ID)
        Student student = studentDatabase.get(userId);
        if (student != null && student.getPassword().equals(password)) {
            response.put("status", "success");
            response.put("userId", student.getStudentId());
            response.put("name", student.getName());
            response.put("role", "STUDENT");
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "Invalid Student ID or Password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    // Task 2: Registration Endpoint
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student newStudent) {
        // 1. Validate data, make sure not null or empty
        if (newStudent.getStudentId() == null || newStudent.getStudentId().trim().isEmpty() ||
            newStudent.getPassword() == null || newStudent.getPassword().trim().isEmpty()) {
            
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Student ID and Password cannot be empty.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        // 2. Check if studentId has already been created
        if (studentDatabase.containsKey(newStudent.getStudentId())) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Registration failed: Student ID already exists.");
            
            // Return 409 Conflict status code
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
        }

        // 3. If unique StudentID, insert into the simulated database
        studentDatabase.put(newStudent.getStudentId(), newStudent);

        // 4. Return 201 Created status code
        Map<String, String> successResponse = new HashMap<>();
        successResponse.put("message", "Registration successful!");
        return ResponseEntity.status(HttpStatus.CREATED).body(successResponse);
    }
    @PostMapping("/remove")
    public ResponseEntity<?> removeStudent(@RequestBody Map<String, String> removeRequest){
    	// 1.Validating Student ID and credential
    	String studentId = removeRequest.get("studentId");
        String password = removeRequest.get("password");
        
        // Checking that the ID and Password are not null
        if (studentId == null || studentId.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
                
                Map<String, String> error = new HashMap<>();
                error.put("message", "Student ID and Password cannot be empty.");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            // 2. Check the student existence in the dynamic map
            Student student = studentDatabase.get(studentId);
            
         // 3. Validate the info
            if (student != null && student.getPassword().equals(password)) {
                // Success, assemble the data back to Vue
                Map<String, String> response = new HashMap<>();
                response.put("id", student.getStudentId());
                response.put("name", student.getName());
                response.put("email", student.getEmail());
                
                //removing the student
                studentDatabase.remove(studentId);
                // Send 200 OK along with student info
                return ResponseEntity.ok(response);
            } else {
                // Credential Check fail
                Map<String, String> error = new HashMap<>();
                error.put("message", "Cannot be removed.Invalid Student ID or Password");
                
                // Send 401 Unauthorized
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
            }
    }
}