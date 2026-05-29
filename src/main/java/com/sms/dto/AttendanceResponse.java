package com.sms.dto;

import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private LocalDate date;
    private Boolean present;
    private String status;
    private String subjectName;
    private String remarks;
    private String academicYear;
}