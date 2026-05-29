package com.sms.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SubjectRequest {
    @NotBlank private String name;
    @NotBlank private String code;
    private Integer maxMarks;
    private Integer passingMarks;
    private String description;
}