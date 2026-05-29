package com.sms.dao;

import com.sms.model.Student;
import java.util.List;
import java.util.Optional;

/**
 * StudentDao — JDBC Data Access Object interface for Student entity.
 *
 * This is the contract between the service layer and the database.
 * The implementation (StudentJdbcDao) uses JdbcTemplate + HikariCP
 * to execute raw SQL against PostgreSQL — no ORM involved here.
 */
public interface StudentDao {

    /** Fetch every active student row */
    List<Student> findAll();

    /** Lookup by primary key */
    Optional<Student> findById(Long id);

    /** Lookup by roll number (unique) */
    Optional<Student> findByRollNumber(String rollNumber);

    /** Search across name, roll number, email */
    List<Student> search(String query);

    /** Filter by class name */
    List<Student> findByClassName(String className);

    /** Count of active students */
    long countActive();

    /** All distinct class names — for dropdown */
    List<String> findDistinctClassNames();
}