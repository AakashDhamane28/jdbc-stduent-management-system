package com.sms.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Mark - Stores subject-wise marks for a student.
 * Supports multiple exam types (Unit Test, Mid-Term, Final, etc.)
 * Implements the Map<Subject, Marks> concept via relational mapping.
 */
@Entity
@Table(name = "marks",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"student_id", "subject_id", "exam_type"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @NotNull(message = "Marks obtained is required")
    @Min(value = 0, message = "Marks cannot be negative")
    @Column(name = "marks_obtained", nullable = false)
    private Double marksObtained;

    @Column(name = "max_marks")
    @Builder.Default
    private Integer maxMarks = 100;

    /** UNIT_TEST, MID_TERM, FINAL, PRACTICAL, ASSIGNMENT */
    @Column(name = "exam_type", nullable = false)
    @Builder.Default
    private String examType = "FINAL";

    /** Academic year e.g. "2024-25" */
    @Column(name = "academic_year")
    private String academicYear;

    /** Computed grade stored for quick retrieval */
    @Column(name = "grade")
    private String grade;

    // ── Computed Helpers ────────────────────────────────────────────────────

    /** Returns percentage for this mark */
    @Transient
    public double getPercentage() {
        if (maxMarks == null || maxMarks == 0) return 0;
        return (marksObtained / maxMarks) * 100.0;
    }

    /** Returns true if marks meet passing threshold */
    @Transient
    public boolean isPassed() {
        return marksObtained >= (maxMarks * 0.4); // 40% pass criterion
    }
}