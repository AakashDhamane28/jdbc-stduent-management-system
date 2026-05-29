package com.sms.service;

import com.sms.dto.MarkRequest;
import com.sms.dto.MarkResponse;
import com.sms.exception.ResourceNotFoundException;
import com.sms.model.Mark;
import com.sms.model.Student;
import com.sms.model.Subject;
import com.sms.repository.MarkRepository;
import com.sms.repository.StudentRepository;
import com.sms.repository.SubjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MarkService — Subject-wise marks management.
 * Implements the Map<Subject, Marks> concept via JPA relationships.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MarkService {

    private final MarkRepository markRepo;
    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final GradeCalculator gradeCalc;

    public MarkResponse saveMark(MarkRequest req) {
        Student student = studentRepo.findById(req.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + req.getStudentId()));
        Subject subject = subjectRepo.findById(req.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + req.getSubjectId()));

        // Upsert: update existing record or create new
        Mark mark = markRepo
                .findByStudentIdAndSubjectIdAndExamType(
                        req.getStudentId(), req.getSubjectId(), req.getExamType())
                .orElse(Mark.builder().student(student).subject(subject).build());

        int maxMarks = req.getMaxMarks() != null ? req.getMaxMarks() : subject.getMaxMarks();
        double pct = (req.getMarksObtained() / maxMarks) * 100.0;

        mark.setMarksObtained(req.getMarksObtained());
        mark.setMaxMarks(maxMarks);
        mark.setExamType(req.getExamType());
        mark.setAcademicYear(req.getAcademicYear());
        mark.setGrade(gradeCalc.calculateGrade(pct));

        return toResponse(markRepo.save(mark));
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> getMarksByStudent(Long studentId) {
        return markRepo.findByStudentId(studentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> getMarksByStudentAndExam(Long studentId, String examType) {
        return markRepo.findByStudentIdAndExamType(studentId, examType)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public void deleteMark(Long markId) {
        Mark mark = markRepo.findById(markId)
                .orElseThrow(() -> new ResourceNotFoundException("Mark not found: " + markId));
        markRepo.delete(mark);
    }

    // ── Bulk marks entry ─────────────────────────────────────────────────

    public List<MarkResponse> saveMarks(List<MarkRequest> requests) {
        return requests.stream().map(this::saveMark).collect(Collectors.toList());
    }

    // ── Mapper ───────────────────────────────────────────────────────────

    private MarkResponse toResponse(Mark m) {
        double pct = (m.getMarksObtained() / m.getMaxMarks()) * 100.0;
        return MarkResponse.builder()
                .id(m.getId())
                .studentId(m.getStudent().getId())
                .studentName(m.getStudent().getName())
                .rollNumber(m.getStudent().getRollNumber())
                .subjectId(m.getSubject().getId())
                .subjectName(m.getSubject().getName())
                .subjectCode(m.getSubject().getCode())
                .marksObtained(m.getMarksObtained())
                .maxMarks(m.getMaxMarks())
                .percentage(Math.round(pct * 100.0) / 100.0)
                .grade(m.getGrade() != null ? m.getGrade() : gradeCalc.calculateGrade(pct))
                .examType(m.getExamType())
                .academicYear(m.getAcademicYear())
                .passed(gradeCalc.isPassed(pct))
                .build();
    }
}