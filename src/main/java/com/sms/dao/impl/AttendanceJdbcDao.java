package com.sms.dao.impl;

import com.sms.dao.AttendanceDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * AttendanceJdbcDao — JDBC implementation of AttendanceDao.
 * ───────────────────────────────────────────────────────────────────
 * Runs attendance analytics directly in SQL via JdbcTemplate.
 * All percentage calculations happen in PostgreSQL — efficient and exact.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class AttendanceJdbcDao implements AttendanceDao {

    private final JdbcTemplate jdbc;

    @Override
    public Map<String, Object> getAttendanceSummary(Long studentId) {
        String sql = """
                SELECT
                    COUNT(*)                                         AS total_days,
                    COUNT(*) FILTER (WHERE present = true)          AS present_days,
                    COUNT(*) FILTER (WHERE present = false)         AS absent_days,
                    COALESCE(
                        ROUND(
                            COUNT(*) FILTER (WHERE present = true)
                            * 100.0 / NULLIF(COUNT(*), 0)
                        , 2), 0
                    )                                               AS percentage
                FROM attendance
                WHERE student_id = ?
                """;
        log.debug("[JDBC] getAttendanceSummary studentId={}", studentId);

        return jdbc.queryForObject(sql, (rs, rowNum) -> {
            double pct = rs.getDouble("percentage");
            String status = pct >= 75 ? "GOOD" : pct >= 60 ? "WARNING" : "CRITICAL";

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("totalDays",   rs.getLong("total_days"));
            summary.put("presentDays", rs.getLong("present_days"));
            summary.put("absentDays",  rs.getLong("absent_days"));
            summary.put("percentage",  pct);
            summary.put("status",      status);
            return summary;
        }, studentId);
    }

    @Override
    public double getClassAttendanceAverage() {
        String sql = """
                SELECT COALESCE(
                    ROUND(AVG(student_pct)::numeric, 2), 0
                ) AS class_avg
                FROM (
                    SELECT student_id,
                           COUNT(*) FILTER (WHERE present = true) * 100.0
                           / NULLIF(COUNT(*), 0) AS student_pct
                    FROM attendance
                    GROUP BY student_id
                ) AS per_student
                """;
        log.debug("[JDBC] getClassAttendanceAverage");
        Double avg = jdbc.queryForObject(sql, Double.class);
        return avg != null ? avg : 0.0;
    }

    @Override
    public long countBelowThreshold(double thresholdPercent) {
        String sql = """
                SELECT COUNT(*) FROM (
                    SELECT student_id,
                           COUNT(*) FILTER (WHERE present = true) * 100.0
                           / NULLIF(COUNT(*), 0) AS student_pct
                    FROM attendance
                    GROUP BY student_id
                    HAVING COUNT(*) FILTER (WHERE present = true) * 100.0
                           / NULLIF(COUNT(*), 0) < ?
                ) AS below_threshold
                """;
        log.debug("[JDBC] countBelowThreshold threshold={}%", thresholdPercent);
        Long count = jdbc.queryForObject(sql, Long.class, thresholdPercent);
        return count != null ? count : 0L;
    }
}