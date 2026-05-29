package com.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Attendance - Daily attendance record per student.
 * Tracks present/absent status and calculates attendance percentage.
 */
@Entity
@Table(name = "attendance",
       uniqueConstraints = @UniqueConstraint(
           columnNames = {"student_id", "attendance_date", "subject_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Student student;

    @Column(name = "attendance_date", nullable = false)
    @Builder.Default
    private LocalDate date = LocalDate.now();

    @Column(nullable = false)
    @Builder.Default
    private Boolean present = false;

    /** Optional: subject-wise attendance tracking */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    /** PRESENT, ABSENT, LATE, EXCUSED */
    @Column(name = "status")
    @Builder.Default
    private String status = "ABSENT";

    /** Remarks from teacher */
    private String remarks;

    /** Academic year for filtering */
    @Column(name = "academic_year")
    private String academicYear;
}