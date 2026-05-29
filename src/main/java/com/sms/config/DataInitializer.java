package com.sms.config;

import com.sms.model.*;
import com.sms.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * DataInitializer — Seeds the database with demo data on first startup.
 * Creates 2 users (admin + teacher), 5 subjects, 10 students,
 * marks for each student, and 30 days of attendance.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final MarkRepository markRepo;
    private final AttendanceRepository attendanceRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) return; // Already seeded
        log.info("=== Seeding demo data ===");

        // ── Users ────────────────────────────────────────────────────────
        User admin = userRepo.save(User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ROLE_ADMIN)
                .displayName("Dr. Ramesh Kumar")
                .build());

        User teacher = userRepo.save(User.builder()
                .username("teacher")
                .password(passwordEncoder.encode("teacher123"))
                .role(Role.ROLE_TEACHER)
                .displayName("Prof. Priya Sharma")
                .build());

        // ── Subjects ─────────────────────────────────────────────────────
        Subject math    = subjectRepo.save(Subject.builder().name("Mathematics").code("MATH101").maxMarks(100).passingMarks(40).build());
        Subject science = subjectRepo.save(Subject.builder().name("Science").code("SCI101").maxMarks(100).passingMarks(40).build());
        Subject english = subjectRepo.save(Subject.builder().name("English").code("ENG101").maxMarks(100).passingMarks(40).build());
        Subject history = subjectRepo.save(Subject.builder().name("History").code("HIS101").maxMarks(100).passingMarks(40).build());
        Subject cs      = subjectRepo.save(Subject.builder().name("Computer Science").code("CS101").maxMarks(100).passingMarks(40).build());

        // ── Students ─────────────────────────────────────────────────────
        List<Student> students = List.of(
            mkStudent("Aarav Sharma",    "R001", "aarav@school.com",    "10A"),
            mkStudent("Priya Patel",     "R002", "priya@school.com",    "10A"),
            mkStudent("Ravi Kumar",      "R003", "ravi@school.com",     "10A"),
            mkStudent("Sneha Reddy",     "R004", "sneha@school.com",    "10A"),
            mkStudent("Arjun Nair",      "R005", "arjun@school.com",    "10B"),
            mkStudent("Divya Menon",     "R006", "divya@school.com",    "10B"),
            mkStudent("Kiran Joshi",     "R007", "kiran@school.com",    "10B"),
            mkStudent("Meera Singh",     "R008", "meera@school.com",    "10B"),
            mkStudent("Rohan Desai",     "R009", "rohan@school.com",    "10C"),
            mkStudent("Ananya Gupta",    "R010", "ananya@school.com",   "10C")
        );
        List<Student> savedStudents = studentRepo.saveAll(students);

        // ── Marks (FINAL exam) ───────────────────────────────────────────
        double[][] scoreGrid = {
            // MATH, SCI, ENG, HIS, CS
            {92, 88, 85, 90, 95},   // Aarav  – topper
            {78, 82, 90, 75, 88},   // Priya
            {55, 62, 58, 65, 70},   // Ravi
            {88, 91, 87, 82, 93},   // Sneha
            {45, 50, 55, 48, 52},   // Arjun  – average
            {96, 94, 92, 98, 97},   // Divya  – class topper
            {38, 42, 35, 40, 44},   // Kiran  – at risk
            {72, 68, 74, 70, 76},   // Meera
            {60, 55, 65, 58, 63},   // Rohan
            {83, 87, 80, 85, 89}    // Ananya
        };

        List<Subject> subjects = List.of(math, science, english, history, cs);
        for (int i = 0; i < savedStudents.size(); i++) {
            for (int j = 0; j < subjects.size(); j++) {
                double score = scoreGrid[i][j];
                double pct = score;
                String grade = pct >= 90 ? "O" : pct >= 80 ? "A+" : pct >= 70 ? "A"
                             : pct >= 60 ? "B+" : pct >= 50 ? "B" : pct >= 40 ? "C" : "F";
                markRepo.save(Mark.builder()
                        .student(savedStudents.get(i))
                        .subject(subjects.get(j))
                        .marksObtained(score)
                        .maxMarks(100)
                        .examType("FINAL")
                        .academicYear("2024-25")
                        .grade(grade)
                        .build());
            }
        }

        // ── Attendance (last 30 days) ─────────────────────────────────────
        double[] attRates = {0.97, 0.90, 0.83, 0.95, 0.70, 0.98, 0.63, 0.87, 0.93, 0.88};
        for (int i = 0; i < savedStudents.size(); i++) {
            for (int day = 29; day >= 0; day--) {
                LocalDate date = LocalDate.now().minusDays(day);
                boolean present = Math.random() < attRates[i];
                attendanceRepo.save(Attendance.builder()
                        .student(savedStudents.get(i))
                        .date(date)
                        .present(present)
                        .status(present ? "PRESENT" : "ABSENT")
                        .academicYear("2024-25")
                        .build());
            }
        }

        log.info("=== Demo data seeded: {} students, {} subjects ===",
                savedStudents.size(), subjects.size());
        log.info("=== Login: admin/admin123 or teacher/teacher123 ===");
    }

    private Student mkStudent(String name, String roll, String email, String cls) {
        return Student.builder()
                .name(name).rollNumber(roll).email(email)
                .className(cls).section("A")
                .phone("98" + (10000000 + Integer.parseInt(roll.substring(1))))
                .admissionDate(LocalDate.of(2023, 6, 1))
                .active(true).build();
    }
}