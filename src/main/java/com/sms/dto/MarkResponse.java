package com.sms.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MarkResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private Long subjectId;
    private String subjectName;
    private String subjectCode;
    private Double marksObtained;
    private Integer maxMarks;
    private Double percentage;
    private String grade;
    private String examType;
    private String academicYear;
    private boolean passed;
}