package com.sms.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AttendanceRequest {
    @NotNull  private Long studentId;
    @NotNull  private LocalDate date;
    @NotNull  private Boolean present;
              private Long subjectId;
              private String status;   // PRESENT | ABSENT | LATE | EXCUSED
              private String remarks;
              private String academicYear;
}