package com.sms.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

// ── Mark DTO ─────────────────────────────────────────────────

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MarkRequest {
    @NotNull private Long studentId;
    @NotNull private Long subjectId;
    @NotNull @Min(0) private Double marksObtained;
    @NotNull @Min(1) private Integer maxMarks;
    @NotBlank private String examType;
    private String academicYear;
}