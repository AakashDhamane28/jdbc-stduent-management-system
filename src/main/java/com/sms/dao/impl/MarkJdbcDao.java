package com.sms.dao.impl;

import com.sms.dao.MarkDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

/**
 * MarkJdbcDao — JDBC implementation of MarkDao.
 * ────────────────────────────────────────────────────────────────────
 * All queries execute via JdbcTemplate → HikariCP pool → PostgreSQL.
 *
 * These analytics queries are written in plain SQL rather than JPQL
 * because:
 *  - AVG / GROUP BY aggregations are clearer and faster in SQL
 *  - No N+1 query risk (everything in one round-trip to the DB)
 *  - Directly satisfies the "use JDBC" requirement
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class MarkJdbcDao implements MarkDao {

    private final JdbcTemplate jdbc;

    @Override
    public Map<String, Double> findSubjectAverages(String examType) {
        String sql = """
                SELECT s.name AS subject_name,
                       ROUND(AVG(m.marks_obtained * 100.0 / m.max_marks)::numeric, 2) AS avg_pct
                FROM marks m
                JOIN subjects s ON s.id = m.subject_id
                WHERE m.exam_type = ?
                GROUP BY s.name
                ORDER BY s.name
                """;
        log.debug("[JDBC] findSubjectAverages examType={}", examType);

        // Collect into a LinkedHashMap to preserve alphabetical order
        Map<String, Double> result = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            result.put(rs.getString("subject_name"), rs.getDouble("avg_pct"));
        }, examType);
        return result;
    }

    @Override
    public List<Object[]> findStudentRankingData(String examType) {
        String sql = """
                SELECT m.student_id,
                       ROUND(AVG(m.marks_obtained * 100.0 / m.max_marks)::numeric, 2) AS avg_pct
                FROM marks m
                WHERE m.exam_type = ?
                GROUP BY m.student_id
                ORDER BY avg_pct DESC
                """;
        log.debug("[JDBC] findStudentRankingData examType={}", examType);
        return jdbc.query(sql,
                (rs, rowNum) -> new Object[]{
                        rs.getLong("student_id"),
                        rs.getDouble("avg_pct")
                },
                examType);
    }

    @Override
    public long countPassed(String examType) {
        String sql = """
                SELECT COUNT(*) FROM (
                    SELECT m.student_id
                    FROM marks m
                    WHERE m.exam_type = ?
                    GROUP BY m.student_id
                    HAVING AVG(m.marks_obtained * 100.0 / m.max_marks) >= 40
                ) AS passed_students
                """;
        log.debug("[JDBC] countPassed examType={}", examType);
        Long count = jdbc.queryForObject(sql, Long.class, examType);
        return count != null ? count : 0L;
    }

    @Override
    public long countFailed(String examType) {
        String sql = """
                SELECT COUNT(*) FROM (
                    SELECT m.student_id
                    FROM marks m
                    WHERE m.exam_type = ?
                    GROUP BY m.student_id
                    HAVING AVG(m.marks_obtained * 100.0 / m.max_marks) < 40
                ) AS failed_students
                """;
        log.debug("[JDBC] countFailed examType={}", examType);
        Long count = jdbc.queryForObject(sql, Long.class, examType);
        return count != null ? count : 0L;
    }

    @Override
    public double findClassAverage(String examType) {
        String sql = """
                SELECT COALESCE(
                    ROUND(AVG(student_avg)::numeric, 2), 0
                ) AS class_avg
                FROM (
                    SELECT AVG(marks_obtained * 100.0 / max_marks) AS student_avg
                    FROM marks
                    WHERE exam_type = ?
                    GROUP BY student_id
                ) AS per_student
                """;
        log.debug("[JDBC] findClassAverage examType={}", examType);
        Double avg = jdbc.queryForObject(sql, Double.class, examType);
        return avg != null ? avg : 0.0;
    }
}