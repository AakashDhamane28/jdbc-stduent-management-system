package com.sms.dto;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AnalyticsResponse {

    // Class overview
    private long totalStudents;
    private long activeStudents;
    private double classAverage;
    private long passCount;
    private long failCount;
    private double passRate;

    // Per-subject averages: subjectName → avg %
    private Map<String, Double> subjectAverages;

    // Grade distribution: grade → count
    private Map<String, Long> gradeDistribution;

    // Top 5 performers
    private List<RankEntry> topPerformers;

    // Attendance overview
    private double classAttendanceAverage;
    private long lowAttendanceCount;   // < 75 %

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class RankEntry {
        private int rank;
        private Long studentId;
        private String studentName;
        private String rollNumber;
        private Double averagePercentage;
        private String grade;
    }
}