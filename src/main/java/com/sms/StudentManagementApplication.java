package com.sms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Student Management System - Main Application Entry Point
 * =========================================================
 * Full-stack academic management platform built with Spring Boot.
 *
 * Features:
 *  - Student CRUD with subject-wise marks
 *  - Grade & ranking calculation
 *  - Attendance tracking
 *  - Analytics dashboard
 *  - Role-based access (Admin / Teacher)
 *  - JWT Authentication
 *
 * Access the app at: http://localhost:8080
 * H2 Console (dev):  http://localhost:8080/h2-console
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
