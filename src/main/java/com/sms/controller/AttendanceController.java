package com.sms.controller;

import com.sms.dto.*;
import com.sms.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * AttendanceController — Daily attendance tracking.
 *
 * GET    /api/attendance/student/{id}         – all records for student
 * GET    /api/attendance/student/{id}/summary – attendance percentage
 * GET    /api/attendance/date/{date}          – all records on a date
 * POST   /api/attendance                      – mark single
 * POST   /api/attendance/bulk                 – mark whole class
 */
@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getAttendanceByStudent(studentId)));
    }

    @GetMapping("/student/{studentId}/summary")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSummary(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getAttendanceSummary(studentId)));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getAttendanceByDate(date)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AttendanceResponse>> markAttendance(
            @Valid @RequestBody AttendanceRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Attendance marked", attendanceService.markAttendance(req)));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> markBulk(
            @RequestBody List<@Valid AttendanceRequest> requests) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Bulk attendance marked",
                        attendanceService.markBulkAttendance(requests)));
    }
}