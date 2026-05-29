package com.sms.service;

import com.sms.dto.AnalyticsResponse;
import com.sms.model.Mark;
import com.sms.repository.AttendanceRepository;
import com.sms.repository.MarkRepository;
import com.sms.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * AnalyticsService — Class-level statistical insights.
 * Computes: averages, grade distribution, pass/fail stats, top performers.
 * Uses TreeMap for sorted subject averages, LinkedHashMap for ordered grade maps.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final StudentRepository studentRepo;
    private final MarkRepository markRepo;
    private final AttendanceRepository attendanceRepo;
    private final GradeCalculator gradeCalc;

    public AnalyticsResponse getClassAnalytics(String examType) {
        List<Object[]> rankData = markRepo.findStudentRankingData(examType);

        long totalStudents = studentRepo.countByActiveTrue();
        long passCount = 0, failCount = 0;
        double totalAvg = 0.0;

        // Grade distribution using HashMap
        Map<String, Long> gradeDistMap = new LinkedHashMap<>();
        for (String g : Arrays.asList("O", "A+", "A", "B+", "B", "C", "F"))
            gradeDistMap.put(g, 0L);

        List<AnalyticsResponse.RankEntry> topPerformers = new ArrayList<>();
        int rank = 1;

        for (Object[] row : rankData) {
            Long studentId = ((Number) row[0]).longValue();
            Double avg = row[1] != null ? ((Number) row[1]).doubleValue() : 0.0;

            totalAvg += avg;
            String grade = gradeCalc.calculateGrade(avg);
            gradeDistMap.merge(grade, 1L, Long::sum);

            if (gradeCalc.isPassed(avg)) passCount++; else failCount++;

            if (rank <= 10) {
                int finalRank = rank;
                studentRepo.findById(studentId).ifPresent(s ->
                        topPerformers.add(AnalyticsResponse.RankEntry.builder()
                                .rank(finalRank)
                                .studentId(studentId)
                                .studentName(s.getName())
                                .rollNumber(s.getRollNumber())
                                .averagePercentage(Math.round(avg * 100.0) / 100.0)
                                .grade(grade)
                                .build()));
            }
            rank++;
        }

        double classAverage = rankData.isEmpty() ? 0.0 : totalAvg / rankData.size();
        double passRate = totalStudents == 0 ? 0.0 : (passCount * 100.0 / totalStudents);

        // Subject averages — TreeMap for alphabetical order
        Map<String, Double> subjectAverages = new TreeMap<>();
        // Compute per-subject averages from all marks of the given exam type
        List<Mark> allMarks = markRepo.findByClassNameAndExamType("", examType);
        // Fallback: compute across all students
        Map<String, List<Double>> subjectPcts = new HashMap<>();
        for (Mark m : markRepo.findAll()) {
            if (!m.getExamType().equals(examType)) continue;
            String subName = m.getSubject().getName();
            double pct = (m.getMarksObtained() / m.getMaxMarks()) * 100.0;
            subjectPcts.computeIfAbsent(subName, k -> new ArrayList<>()).add(pct);
        }
        subjectPcts.forEach((sub, pcts) ->
                subjectAverages.put(sub,
                        Math.round(pcts.stream().mapToDouble(d -> d).average().orElse(0) * 100.0) / 100.0));

        // Attendance summary
        List<Long> studentIds = studentRepo.findByActiveTrue()
                .stream().map(s -> s.getId()).collect(Collectors.toList());
        double totalAttPct = 0.0;
        long lowAttCount = 0;
        for (Long sid : studentIds) {
            Long present = attendanceRepo.countPresentByStudentId(sid);
            Long total = attendanceRepo.countTotalByStudentId(sid);
            double attPct = total == 0 ? 0.0 : (present * 100.0 / total);
            totalAttPct += attPct;
            if (attPct < 75) lowAttCount++;
        }
        double classAttAvg = studentIds.isEmpty() ? 0.0 : totalAttPct / studentIds.size();

        return AnalyticsResponse.builder()
                .totalStudents(totalStudents)
                .activeStudents(totalStudents)
                .classAverage(Math.round(classAverage * 100.0) / 100.0)
                .passCount(passCount)
                .failCount(failCount)
                .passRate(Math.round(passRate * 100.0) / 100.0)
                .subjectAverages(subjectAverages)
                .gradeDistribution(gradeDistMap)
                .topPerformers(topPerformers)
                .classAttendanceAverage(Math.round(classAttAvg * 100.0) / 100.0)
                .lowAttendanceCount(lowAttCount)
                .build();
    }
}