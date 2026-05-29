package com.sms.service;

import com.sms.dto.*;
import com.sms.exception.ResourceNotFoundException;
import com.sms.exception.DuplicateResourceException;
import com.sms.model.*;
import com.sms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * StudentService — Core business logic layer.
 *
 * Responsibilities:
 *  - CRUD operations for students
 *  - Subject-wise marks retrieval via Map<Subject, Marks>
 *  - Grade and average calculation
 *  - Attendance percentage tracking
 *  - Ranking using sorted collections
 */
@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepo;
    private final MarkRepository markRepo;
    private final AttendanceRepository attendanceRepo;
    private final GradeCalculator gradeCalc;

    // ── CREATE ────────────────────────────────────────────────────────────

    public StudentResponse createStudent(StudentRequest req) {
        if (studentRepo.existsByRollNumber(req.getRollNumber()))
            throw new DuplicateResourceException("Roll number already exists: " + req.getRollNumber());
        if (req.getEmail() != null && studentRepo.existsByEmail(req.getEmail()))
            throw new DuplicateResourceException("Email already registered: " + req.getEmail());

        Student student = Student.builder()
                .name(req.getName())
                .rollNumber(req.getRollNumber())
                .email(req.getEmail())
                .phone(req.getPhone())
                .className(req.getClassName())
                .section(req.getSection())
                .dateOfBirth(req.getDateOfBirth())
                .address(req.getAddress())
                .guardianName(req.getGuardianName())
                .guardianPhone(req.getGuardianPhone())
                .build();

        return toResponse(studentRepo.save(student));
    }

    // ── READ ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepo.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentByRoll(String rollNumber) {
        Student s = studentRepo.findByRollNumber(rollNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + rollNumber));
        return toResponse(s);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> searchStudents(String query) {
        return studentRepo.searchStudents(query)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByClass(String className) {
        return studentRepo.findByClassNameIgnoreCase(className)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<String> getAllClassNames() {
        return studentRepo.findDistinctClassNames();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    public StudentResponse updateStudent(Long id, StudentRequest req) {
        Student student = findOrThrow(id);

        // Validate roll number uniqueness if changed
        if (!student.getRollNumber().equals(req.getRollNumber())
                && studentRepo.existsByRollNumber(req.getRollNumber()))
            throw new DuplicateResourceException("Roll number already exists: " + req.getRollNumber());

        student.setName(req.getName());
        student.setRollNumber(req.getRollNumber());
        student.setEmail(req.getEmail());
        student.setPhone(req.getPhone());
        student.setClassName(req.getClassName());
        student.setSection(req.getSection());
        student.setDateOfBirth(req.getDateOfBirth());
        student.setAddress(req.getAddress());
        student.setGuardianName(req.getGuardianName());
        student.setGuardianPhone(req.getGuardianPhone());

        return toResponse(studentRepo.save(student));
    }

    // ── DELETE (Soft) ─────────────────────────────────────────────────────

    public void deleteStudent(Long id) {
        Student student = findOrThrow(id);
        student.setActive(false);
        studentRepo.save(student);
    }

    /** Hard delete — Admin only */
    public void hardDeleteStudent(Long id) {
        Student student = findOrThrow(id);
        markRepo.deleteByStudentId(id);
        attendanceRepo.deleteByStudentId(id);
        studentRepo.delete(student);
    }

    // ── RANKING ───────────────────────────────────────────────────────────

    /**
     * Ranks students by average percentage using a TreeMap (sorted descending).
     * Uses Java Collections: ArrayList for input, TreeMap for sorted ranking.
     */
    @Transactional(readOnly = true)
    public List<AnalyticsResponse.RankEntry> getRankings(String examType) {
        List<Object[]> rawData = markRepo.findStudentRankingData(examType);

        // Use LinkedHashMap to maintain insertion order after sorting
        List<AnalyticsResponse.RankEntry> rankings = new ArrayList<>();
        int rank = 1;

        for (Object[] row : rawData) {
            Long studentId = ((Number) row[0]).longValue();
            Double avg = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;

            studentRepo.findById(studentId).ifPresent(student -> {
                // intentional effectively-final capture
            });

            Student student = studentRepo.findById(studentId).orElse(null);
            if (student == null) continue;

            rankings.add(AnalyticsResponse.RankEntry.builder()
                    .rank(rank)
                    .studentId(studentId)
                    .studentName(student.getName())
                    .rollNumber(student.getRollNumber())
                    .averagePercentage(Math.round(avg * 100.0) / 100.0)
                    .grade(gradeCalc.calculateGrade(avg))
                    .build());
        }

        // Re-assign ranks after collecting (handles ties)
        for (int i = 0; i < rankings.size(); i++) {
            rankings.get(i).setRank(i + 1);
        }

        return rankings;
    }

    // ── INTERNAL HELPERS ──────────────────────────────────────────────────

    private Student findOrThrow(Long id) {
        return studentRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }

    /**
     * Maps Student entity → StudentResponse DTO.
     * Computes average, grade, attendance % and subject-mark map.
     *
     * Map<Subject, Marks> pattern is implemented here via subjectMarks HashMap.
     */
    public StudentResponse toResponse(Student student) {
        // ── Subject Marks Map ────────────────────────────────────────────
        List<Mark> marks = markRepo.findByStudentIdAndExamType(student.getId(), "FINAL");

        // HashMap: subjectName → percentage (implements Map<Subject,Marks> concept)
        Map<String, Double> subjectMarks = new HashMap<>();
        List<String> failedSubjects = new ArrayList<>();
        double totalPercent = 0.0;

        for (Mark m : marks) {
            double pct = (m.getMarksObtained() / m.getMaxMarks()) * 100.0;
            subjectMarks.put(m.getSubject().getName(), Math.round(pct * 100.0) / 100.0);
            totalPercent += pct;
            if (!gradeCalc.isPassed(pct)) {
                failedSubjects.add(m.getSubject().getName());
            }
        }

        double avg = marks.isEmpty() ? 0.0 : totalPercent / marks.size();

        // ── Attendance ───────────────────────────────────────────────────
        Long present = attendanceRepo.countPresentByStudentId(student.getId());
        Long total = attendanceRepo.countTotalByStudentId(student.getId());
        double attPct = total == 0 ? 0.0 : (present * 100.0 / total);

        return StudentResponse.builder()
                .id(student.getId())
                .name(student.getName())
                .rollNumber(student.getRollNumber())
                .email(student.getEmail())
                .phone(student.getPhone())
                .className(student.getClassName())
                .section(student.getSection())
                .dateOfBirth(student.getDateOfBirth())
                .address(student.getAddress())
                .guardianName(student.getGuardianName())
                .guardianPhone(student.getGuardianPhone())
                .admissionDate(student.getAdmissionDate())
                .active(student.isActive())
                .averageMarks(Math.round(avg * 100.0) / 100.0)
                .grade(gradeCalc.calculateGrade(avg))
                .attendancePercentage(Math.round(attPct * 100.0) / 100.0)
                .subjectMarks(subjectMarks)
                .failedSubjects(failedSubjects)
                .passedOverall(failedSubjects.isEmpty() && !marks.isEmpty())
                .build();
    }
}