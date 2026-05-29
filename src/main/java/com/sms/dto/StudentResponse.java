package com.sms.dto;

import lombok.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {
    private Long id;
    private String name;
    private String rollNumber;
    private String email;
    private String phone;
    private String className;
    private String section;
    private LocalDate dateOfBirth;
    private String address;
    private String guardianName;
    private String guardianPhone;
    private LocalDate admissionDate;
    private boolean active;

    // Computed analytics
    private Double averageMarks;
    private String grade;
    private Integer rank;
    private Double attendancePercentage;
    private Map<String, Double> subjectMarks;   // subject name → percentage
    private List<String> failedSubjects;
    private boolean passedOverall;
}