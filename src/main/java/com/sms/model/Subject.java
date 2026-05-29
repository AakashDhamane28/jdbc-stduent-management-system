package com.sms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * Subject - Represents a course/subject in the curriculum.
 * Students receive marks per subject per exam type.
 */
@Entity
@Table(name = "subjects")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Subject name is required")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Subject code is required")
    @Column(nullable = false, unique = true)
    private String code;

    /** Maximum marks possible for this subject */
    @Column(name = "max_marks")
    @Builder.Default
    private Integer maxMarks = 100;

    /** Minimum passing marks */
    @Column(name = "passing_marks")
    @Builder.Default
    private Integer passingMarks = 40;

    private String description;
}