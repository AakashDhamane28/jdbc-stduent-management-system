package com.sms.dao;

import java.util.List;
import java.util.Map;

/**
 * MarkDao — JDBC DAO interface for subject-wise marks queries.
 * These are read-heavy analytics queries that run directly via JDBC
 * for maximum control over the SQL (no Hibernate-generated queries).
 */
public interface MarkDao {

    /**
     * Returns average percentage per subject for a given exam type.
     * Map key = subject name, value = average percentage (0–100).
     */
    Map<String, Double> findSubjectAverages(String examType);

    /**
     * Returns per-student average percentage for ranking.
     * List of Object[]: [studentId (Long), avgPercentage (Double)]
     * Ordered by avgPercentage DESC.
     */
    List<Object[]> findStudentRankingData(String examType);

    /** Count of students who passed (avg >= 40%) for a given exam type */
    long countPassed(String examType);

    /** Count of students who failed (avg < 40%) for a given exam type */
    long countFailed(String examType);

    /** Overall class average percentage across all subjects */
    double findClassAverage(String examType);
}