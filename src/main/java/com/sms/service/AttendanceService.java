package com.sms.service;

import com.sms.dto.AttendanceRequest;
import com.sms.dto.AttendanceResponse;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Attendance;
import com.sms.model.Student;
import com.sms.model.Subject;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.StudentRepository;
import com.sms.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AttendanceService — Daily attendance tracking and percentage calculation.
 * Uses ArrayDeque (Queue) internally for recent-records processing.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceService {

    private final AttendanceRepository attendanceRepo;
    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;

    public AttendanceResponse markAttendance(AttendanceRequest req) {
        Student student = studentRepo.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + req.getStudentId()));

        // Upsert for the day
        Attendance att = attendanceRepo
                .findByStudentIdAndDate(req.getStudentId(), req.getDate())
                .orElse(Attendance.builder().student(student).build());

        att.setDate(req.getDate());
        att.setPresent(req.getPresent());
        att.setStatus(req.getPresent() ? "PRESENT" : (req.getStatus() != null ? req.getStatus() : "ABSENT"));
        att.setRemarks(req.getRemarks());
        att.setAcademicYear(req.getAcademicYear());

        if (req.getSubjectId() != null) {
            Subject subject = subjectRepo.findById(req.getSubjectId()).orElse(null);
            att.setSubject(subject);
        }

        return toResponse(attendanceRepo.save(att));
    }

    /** Bulk attendance marking for a whole class */
    public List<AttendanceResponse> markBulkAttendance(List<AttendanceRequest> requests) {
        // Use ArrayDeque as a Queue to process records
        Queue<AttendanceRequest> queue = new ArrayDeque<>(requests);
        List<AttendanceResponse> results = new ArrayList<>();
        while (!queue.isEmpty()) {
            results.add(markAttendance(queue.poll()));
        }
        return results;
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStudent(Long studentId) {
        return attendanceRepo.findByStudentIdOrderByDateDesc(studentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getAttendanceSummary(Long studentId) {
        Long present = attendanceRepo.countPresentByStudentId(studentId);
        Long total = attendanceRepo.countTotalByStudentId(studentId);
        double pct = total == 0 ? 0.0 : (present * 100.0 / total);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalDays", total);
        summary.put("presentDays", present);
        summary.put("absentDays", total - present);
        summary.put("percentage", Math.round(pct * 100.0) / 100.0);
        summary.put("status", pct >= 75 ? "GOOD" : pct >= 60 ? "WARNING" : "CRITICAL");
        return summary;
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByDate(LocalDate date) {
        return attendanceRepo.findByDate(date)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private AttendanceResponse toResponse(Attendance a) {
        return AttendanceResponse.builder()
                .id(a.getId())
                .studentId(a.getStudent().getId())
                .studentName(a.getStudent().getName())
                .rollNumber(a.getStudent().getRollNumber())
                .date(a.getDate())
                .present(a.getPresent())
                .status(a.getStatus())
                .subjectName(a.getSubject() != null ? a.getSubject().getName() : null)
                .remarks(a.getRemarks())
                .academicYear(a.getAcademicYear())
                .build();
    }
}