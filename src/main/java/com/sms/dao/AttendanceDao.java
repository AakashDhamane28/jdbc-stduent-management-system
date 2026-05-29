package com.sms.dao;

import java.util.Map;

/**
 * AttendanceDao — JDBC DAO interface for attendance analytics queries.
 * Direct SQL gives precise control over attendance percentage calculations.
 */
public interface AttendanceDao {

    /**
     * Returns attendance summary for a single student.
     * Map keys: totalDays, presentDays, absentDays, percentage, status
     */
    Map<String, Object> getAttendanceSummary(Long studentId);

    /**
     * Returns class-wide attendance average percentage.
     */
    double getClassAttendanceAverage();

    /**
     * Count of students whose attendance percentage is below the threshold.
     */
    long countBelowThreshold(double thresholdPercent);
}