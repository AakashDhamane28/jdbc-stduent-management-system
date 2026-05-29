package com.sms.dao.impl;

import com.sms.dao.StudentDao;
import com.sms.model.Student;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * StudentJdbcDao — JDBC implementation of StudentDao.
 * ──────────────────────────────────────────────────────────────────────
 * Uses Spring's JdbcTemplate backed by the HikariCP PostgreSQL pool.
 *
 * Every query uses PreparedStatement internally (JdbcTemplate ensures
 * this automatically — no SQL injection possible).
 *
 * Connection lifecycle:
 *   1. JdbcTemplate borrows a Connection from HikariCP pool.
 *   2. Executes the PreparedStatement.
 *   3. Maps the ResultSet via StudentRowMapper.
 *   4. Returns the Connection to the pool automatically.
 *   No manual open/close needed — HikariCP handles it all.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class StudentJdbcDao implements StudentDao {

    private final JdbcTemplate jdbc;

    // ─────────────────────────────────────────────────────────────────────
    //  ROW MAPPER — maps a JDBC ResultSet row → Student object
    //  This is the explicit JDBC mapping your project leader wants to see.
    // ─────────────────────────────────────────────────────────────────────
    private static final RowMapper<Student> STUDENT_ROW_MAPPER = new RowMapper<>() {
        @Override
        public Student mapRow(ResultSet rs, int rowNum) throws SQLException {
            return Student.builder()
                    .id(rs.getLong("id"))
                    .name(rs.getString("name"))
                    .rollNumber(rs.getString("roll_number"))
                    .email(rs.getString("email"))
                    .phone(rs.getString("phone"))
                    .className(rs.getString("class_name"))
                    .section(rs.getString("section"))
                    .dateOfBirth(rs.getObject("date_of_birth", LocalDate.class))
                    .address(rs.getString("address"))
                    .guardianName(rs.getString("guardian_name"))
                    .guardianPhone(rs.getString("guardian_phone"))
                    .admissionDate(rs.getObject("admission_date", LocalDate.class))
                    .active(rs.getBoolean("active"))
                    .build();
        }
    };

    // ─────────────────────────────────────────────────────────────────────
    //  QUERIES
    // ─────────────────────────────────────────────────────────────────────

    @Override
    public List<Student> findAll() {
        String sql = """
                SELECT id, name, roll_number, email, phone,
                       class_name, section, date_of_birth, address,
                       guardian_name, guardian_phone, admission_date, active
                FROM students
                WHERE active = true
                ORDER BY name ASC
                """;
        log.debug("[JDBC] findAll students");
        return jdbc.query(sql, STUDENT_ROW_MAPPER);
    }

    @Override
    public Optional<Student> findById(Long id) {
        String sql = """
                SELECT id, name, roll_number, email, phone,
                       class_name, section, date_of_birth, address,
                       guardian_name, guardian_phone, admission_date, active
                FROM students
                WHERE id = ?
                """;
        log.debug("[JDBC] findById id={}", id);
        // Uses PreparedStatement with ? placeholder — safe from SQL injection
        List<Student> results = jdbc.query(sql, STUDENT_ROW_MAPPER, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Optional<Student> findByRollNumber(String rollNumber) {
        String sql = """
                SELECT id, name, roll_number, email, phone,
                       class_name, section, date_of_birth, address,
                       guardian_name, guardian_phone, admission_date, active
                FROM students
                WHERE roll_number = ?
                """;
        log.debug("[JDBC] findByRollNumber roll={}", rollNumber);
        List<Student> results = jdbc.query(sql, STUDENT_ROW_MAPPER, rollNumber);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<Student> search(String query) {
        String sql = """
                SELECT id, name, roll_number, email, phone,
                       class_name, section, date_of_birth, address,
                       guardian_name, guardian_phone, admission_date, active
                FROM students
                WHERE active = true
                  AND (
                      LOWER(name)        LIKE LOWER(?)
                   OR LOWER(roll_number) LIKE LOWER(?)
                   OR LOWER(email)       LIKE LOWER(?)
                  )
                ORDER BY name
                """;
        String pattern = "%" + query + "%";
        log.debug("[JDBC] search query='{}'", query);
        // Same pattern passed 3 times — one per ? placeholder
        return jdbc.query(sql, STUDENT_ROW_MAPPER, pattern, pattern, pattern);
    }

    @Override
    public List<Student> findByClassName(String className) {
        String sql = """
                SELECT id, name, roll_number, email, phone,
                       class_name, section, date_of_birth, address,
                       guardian_name, guardian_phone, admission_date, active
                FROM students
                WHERE LOWER(class_name) = LOWER(?)
                  AND active = true
                ORDER BY name
                """;
        log.debug("[JDBC] findByClassName class={}", className);
        return jdbc.query(sql, STUDENT_ROW_MAPPER, className);
    }

    @Override
    public long countActive() {
        String sql = "SELECT COUNT(*) FROM students WHERE active = true";
        log.debug("[JDBC] countActive");
        Long count = jdbc.queryForObject(sql, Long.class);
        return count != null ? count : 0L;
    }

    @Override
    public List<String> findDistinctClassNames() {
        String sql = """
                SELECT DISTINCT class_name
                FROM students
                WHERE active = true
                ORDER BY class_name
                """;
        log.debug("[JDBC] findDistinctClassNames");
        return jdbc.queryForList(sql, String.class);
    }
}