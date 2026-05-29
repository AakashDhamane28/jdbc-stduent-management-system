package com.sms.controller;

import com.sms.dto.*;
import com.sms.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * StudentController — REST API for student CRUD and search.
 *
 * Endpoints:
 *  GET    /api/students              – list all active students
 *  GET    /api/students/{id}         – get by ID
 *  GET    /api/students/roll/{roll}  – get by roll number
 *  GET    /api/students/search?q=    – full-text search
 *  GET    /api/students/class/{name} – filter by class
 *  GET    /api/students/classes      – distinct class names
 *  GET    /api/students/rankings     – ranked by average marks
 *  POST   /api/students              – create (Admin only)
 *  PUT    /api/students/{id}         – update (Admin only)
 *  DELETE /api/students/{id}         – soft delete (Admin only)
 */
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getAllStudents()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getStudentById(id)));
    }

    @GetMapping("/roll/{rollNumber}")
    public ResponseEntity<ApiResponse<StudentResponse>> getByRoll(@PathVariable String rollNumber) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getStudentByRoll(rollNumber)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.searchStudents(q)));
    }

    @GetMapping("/class/{className}")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getByClass(@PathVariable String className) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getStudentsByClass(className)));
    }

    @GetMapping("/classes")
    public ResponseEntity<ApiResponse<List<String>>> getClasses() {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getAllClassNames()));
    }

    @GetMapping("/rankings")
    public ResponseEntity<ApiResponse<List<AnalyticsResponse.RankEntry>>> getRankings(
            @RequestParam(defaultValue = "FINAL") String examType) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getRankings(examType)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> create(@Valid @RequestBody StudentRequest req) {
        StudentResponse created = studentService.createStudent(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentResponse>> update(
            @PathVariable Long id, @Valid @RequestBody StudentRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Student updated successfully",
                studentService.updateStudent(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.ok("Student deactivated successfully", null));
    }
}