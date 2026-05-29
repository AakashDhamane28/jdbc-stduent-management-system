-- ============================================================
--  EduManage — PostgreSQL Database Schema
--  Run this ONCE before starting the application.
--  The app (JPA + ddl-auto=update) will also keep it in sync.
-- ============================================================

-- Create database (run as superuser if it doesn't exist yet)
-- CREATE DATABASE sms_db;
-- \c sms_db

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id           BIGSERIAL    PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    role         VARCHAR(20)  NOT NULL CHECK (role IN ('ROLE_ADMIN','ROLE_TEACHER')),
    display_name VARCHAR(100),
    enabled      BOOLEAN      NOT NULL DEFAULT TRUE
);

-- ── Subjects ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS subjects (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    code          VARCHAR(20)  NOT NULL UNIQUE,
    max_marks     INTEGER      NOT NULL DEFAULT 100,
    passing_marks INTEGER      NOT NULL DEFAULT 40,
    description   TEXT
);

-- ── Students ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    id               BIGSERIAL    PRIMARY KEY,
    name             VARCHAR(100) NOT NULL,
    roll_number      VARCHAR(20)  NOT NULL UNIQUE,
    email            VARCHAR(150) UNIQUE,
    phone            VARCHAR(15),
    class_name       VARCHAR(20)  NOT NULL,
    section          VARCHAR(5),
    date_of_birth    DATE,
    address          TEXT,
    guardian_name    VARCHAR(100),
    guardian_phone   VARCHAR(15),
    admission_date   DATE         DEFAULT CURRENT_DATE,
    active           BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Index for fast search queries
CREATE INDEX IF NOT EXISTS idx_students_class   ON students(class_name);
CREATE INDEX IF NOT EXISTS idx_students_roll    ON students(roll_number);
CREATE INDEX IF NOT EXISTS idx_students_active  ON students(active);

-- ── Marks ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS marks (
    id              BIGSERIAL      PRIMARY KEY,
    student_id      BIGINT         NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    subject_id      BIGINT         NOT NULL REFERENCES subjects(id) ON DELETE CASCADE,
    marks_obtained  NUMERIC(6,2)   NOT NULL CHECK (marks_obtained >= 0),
    max_marks       INTEGER        NOT NULL DEFAULT 100,
    exam_type       VARCHAR(20)    NOT NULL DEFAULT 'FINAL',
    academic_year   VARCHAR(10),
    grade           VARCHAR(5),
    UNIQUE (student_id, subject_id, exam_type)
);

CREATE INDEX IF NOT EXISTS idx_marks_student  ON marks(student_id);
CREATE INDEX IF NOT EXISTS idx_marks_subject  ON marks(subject_id);
CREATE INDEX IF NOT EXISTS idx_marks_examtype ON marks(exam_type);

-- ── Attendance ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS attendance (
    id               BIGSERIAL  PRIMARY KEY,
    student_id       BIGINT     NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    attendance_date  DATE       NOT NULL DEFAULT CURRENT_DATE,
    present          BOOLEAN    NOT NULL DEFAULT FALSE,
    subject_id       BIGINT     REFERENCES subjects(id),
    status           VARCHAR(10) DEFAULT 'ABSENT'
                     CHECK (status IN ('PRESENT','ABSENT','LATE','EXCUSED')),
    remarks          TEXT,
    academic_year    VARCHAR(10),
    UNIQUE (student_id, attendance_date)
);

CREATE INDEX IF NOT EXISTS idx_att_student ON attendance(student_id);
CREATE INDEX IF NOT EXISTS idx_att_date    ON attendance(attendance_date);