package com.sms.service;

import org.springframework.stereotype.Component;

/**
 * Grade calculation engine.
 * Uses standard academic grading scale (O / A+ / A / B+ / B / C / F).
 */
@Component
public class GradeCalculator {

    /**
     * Calculates letter grade from percentage.
     * Scale: O(90+), A+(80-89), A(70-79), B+(60-69), B(50-59), C(40-49), F(<40)
     */
    public String calculateGrade(double percentage) {
        if (percentage >= 90) return "O";
        if (percentage >= 80) return "A+";
        if (percentage >= 70) return "A";
        if (percentage >= 60) return "B+";
        if (percentage >= 50) return "B";
        if (percentage >= 40) return "C";
        return "F";
    }

    /** Returns true if percentage meets pass threshold (40%) */
    public boolean isPassed(double percentage) {
        return percentage >= 40.0;
    }

    /** Returns grade point (10-scale) from letter grade */
    public double gradeToPoints(String grade) {
        return switch (grade) {
            case "O"  -> 10.0;
            case "A+" -> 9.0;
            case "A"  -> 8.0;
            case "B+" -> 7.0;
            case "B"  -> 6.0;
            case "C"  -> 5.0;
            default   -> 0.0;
        };
    }

    /** Returns hex color for grade badge in UI */
    public String gradeColor(String grade) {
        return switch (grade) {
            case "O"  -> "#7C3AED";  // violet
            case "A+" -> "#059669";  // emerald
            case "A"  -> "#2563EB";  // blue
            case "B+" -> "#0891B2";  // cyan
            case "B"  -> "#D97706";  // amber
            case "C"  -> "#EA580C";  // orange
            default   -> "#DC2626";  // red
        };
    }
}