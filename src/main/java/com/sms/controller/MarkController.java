package com.sms.controller;

import com.sms.dto.*;
import com.sms.service.MarkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * MarkController — Subject-wise marks management.
 *
 * GET    /api/marks/student/{id}              – all marks for a student
 * GET    /api/marks/student/{id}/{examType}   – marks by exam type
 * POST   /api/marks                           – save/update single mark
 * POST   /api/marks/bulk                      – bulk marks entry
 * DELETE /api/marks/{id}                      – delete a mark record
 */
@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarkController {

    private final MarkService markService;

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<MarkResponse>>> getByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(markService.getMarksByStudent(studentId)));
    }

    @GetMapping("/student/{studentId}/{examType}")
    public ResponseEntity<ApiResponse<List<MarkResponse>>> getByStudentAndExam(
            @PathVariable Long studentId, @PathVariable String examType) {
        return ResponseEntity.ok(ApiResponse.ok(
                markService.getMarksByStudentAndExam(studentId, examType)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MarkResponse>> saveMark(@Valid @RequestBody MarkRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Mark saved", markService.saveMark(req)));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<MarkResponse>>> saveBulk(
            @RequestBody List<@Valid MarkRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Marks saved", markService.saveMarks(requests)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteMark(@PathVariable Long id) {
        markService.deleteMark(id);
        return ResponseEntity.ok(ApiResponse.ok("Mark deleted", null));
    }
}