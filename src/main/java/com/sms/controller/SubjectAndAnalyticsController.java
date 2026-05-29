package com.sms.controller;

import com.sms.dto.*;
import com.sms.model.Subject;
import com.sms.service.AnalyticsService;
import com.sms.service.SubjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SubjectController — Subject CRUD.
 */
@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Subject>>> getAll() {
        return ResponseEntity.ok(ApiResponse.ok(subjectService.getAllSubjects()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Subject>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(subjectService.getById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Subject>> create(@Valid @RequestBody SubjectRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Subject created", subjectService.createSubject(req)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Subject>> update(
            @PathVariable Long id, @Valid @RequestBody SubjectRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Subject updated", subjectService.updateSubject(id, req)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(ApiResponse.ok("Subject deleted", null));
    }
}

/**
 * AnalyticsController — Class analytics and leaderboard.
 */
@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getAnalytics(
            @RequestParam(defaultValue = "FINAL") String examType) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getClassAnalytics(examType)));
    }
}