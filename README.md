# 🎓 EduManage — Student Management System

> A full-stack academic management platform built with **Spring Boot 3.2**, **Spring Security (JWT)**,
> **PostgreSQL via JDBC + HikariCP**, **JPA/Hibernate**, and a modern **Vanilla JS SPA** frontend.

---

## 📑 Table of Contents

1. [Tech Stack](#-tech-stack)
2. [Project Structure](#-project-structure)
3. [Architecture Overview](#-architecture-overview)
4. [JDBC + HikariCP Layer](#-jdbc--hikaricp-layer)
5. [PostgreSQL Setup](#-postgresql-setup)
6. [Running the Application](#-running-the-application)
7. [Default Login Credentials](#-default-login-credentials)
8. [REST API Reference](#-rest-api-reference)
9. [Role-Based Access Control](#-role-based-access-control)
10. [Grading Scale](#-grading-scale)
11. [Java Collections Used](#-java-collections-used)
12. [UI Features](#-ui-features)
13. [Troubleshooting](#-troubleshooting)
14. [Total File Summary](#-total-file-summary)

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Web Layer | Spring MVC (REST APIs) |
| Security | Spring Security 6 + JWT (JJWT 0.11) |
| **JDBC Layer** | **Spring JdbcTemplate + HikariCP Connection Pool** |
| ORM Layer | Spring Data JPA + Hibernate (hybrid alongside JDBC) |
| Database | **PostgreSQL** (primary) · H2 (fallback/testing) |
| Build Tool | Apache Maven 3.8+ |
| Frontend | Vanilla JS SPA · Chart.js 4 |
| Utilities | Lombok |

---

## 📁 Project Structure

```
student-management-system/
│
├── pom.xml                                          # Maven dependencies
├── README.md
│
└── src/main/
    ├── java/com/sms/
    │   │
    │   ├── StudentManagementApplication.java        # Entry point
    │   │
    │   ├── config/                                  # Cross-cutting configuration
    │   │   ├── DatabaseConfig.java                  # ★ HikariCP pool + JdbcTemplate beans
    │   │   ├── SecurityConfig.java                  # Spring Security filter chain
    │   │   ├── JwtUtil.java                         # JWT token generation & validation
    │   │   ├── JwtRequestFilter.java                # Per-request JWT auth filter
    │   │   └── DataInitializer.java                 # Demo seed data on startup
    │   │
    │   ├── model/                                   # JPA Entity classes (MVC — Model)
    │   │   ├── Student.java
    │   │   ├── Subject.java
    │   │   ├── Mark.java                            # Map<Subject, Marks> concept
    │   │   ├── Attendance.java
    │   │   ├── User.java
    │   │   └── Role.java                            # Enum: ROLE_ADMIN, ROLE_TEACHER
    │   │
    │   ├── dao/                                     # ★ JDBC DAO layer — interfaces
    │   │   ├── StudentDao.java                      # Contract for student JDBC queries
    │   │   ├── MarkDao.java                         # Contract for marks analytics
    │   │   └── AttendanceDao.java                   # Contract for attendance analytics
    │   │
    │   ├── dao/impl/                                # ★ JDBC DAO implementations
    │   │   ├── StudentJdbcDao.java                  # JdbcTemplate + RowMapper + PreparedStatement
    │   │   ├── MarkJdbcDao.java                     # Pure SQL aggregation queries
    │   │   └── AttendanceJdbcDao.java               # Attendance % calculated in SQL
    │   │
    │   ├── repository/                              # Spring Data JPA repositories
    │   │   ├── StudentRepository.java
    │   │   ├── SubjectRepository.java
    │   │   ├── MarkRepository.java
    │   │   ├── AttendanceRepository.java
    │   │   └── UserRepository.java
    │   │
    │   ├── service/                                 # Business logic layer (MVC — Service)
    │   │   ├── StudentService.java                  # CRUD + rankings + grade computation
    │   │   ├── MarkService.java                     # Subject-wise marks (upsert)
    │   │   ├── AttendanceService.java               # Tracking + % calc (uses Queue)
    │   │   ├── AnalyticsService.java                # Class-wide insights (TreeMap)
    │   │   ├── SubjectService.java
    │   │   ├── GradeCalculator.java                 # O / A+ / A / B+ / B / C / F scale
    │   │   └── CustomUserDetailsService.java        # Spring Security integration
    │   │
    │   ├── controller/                              # REST API layer (MVC — Controller)
    │   │   ├── AuthController.java                  # POST /api/auth/login
    │   │   ├── StudentController.java               # CRUD + search + rankings
    │   │   ├── MarkController.java                  # Marks management
    │   │   ├── AttendanceController.java            # Attendance tracking
    │   │   ├── SubjectAndAnalyticsController.java   # Subjects + analytics
    │   │   └── DatabaseHealthController.java        # ★ Live JDBC + pool stats endpoint
    │   │
    │   ├── dto/                                     # Request / Response DTOs
    │   │   ├── LoginRequest.java
    │   │   ├── AuthResponse.java
    │   │   ├── StudentRequest.java
    │   │   ├── StudentResponse.java
    │   │   ├── MarkRequest.java
    │   │   ├── MarkResponse.java
    │   │   ├── AttendanceRequest.java
    │   │   ├── AttendanceResponse.java
    │   │   ├── AnalyticsResponse.java
    │   │   ├── SubjectRequest.java
    │   │   └── ApiResponse.java                     # Generic wrapper ApiResponse<T>
    │   │
    │   └── exception/
    │       ├── ResourceNotFoundException.java
    │       ├── DuplicateResourceException.java
    │       └── GlobalExceptionHandler.java          # Unified error responses
    │
    └── resources/
        ├── application.properties                   # ★ HikariCP + PostgreSQL config
        ├── schema-postgresql.sql                    # ★ Ready-to-run PostgreSQL DDL
        └── static/
            ├── index.html                           # Full SPA dashboard (7 pages)
            └── login.html                           # Login page
```

---

## 🏗️ Architecture Overview

```
Browser (SPA)
     │  JWT Bearer Token on every request
     ▼
Spring Security Filter Chain
     │  JwtRequestFilter validates token
     ▼
REST Controllers
(AuthController, StudentController, MarkController, AttendanceController ...)
     │
     ▼
Service Layer
(StudentService, MarkService, AttendanceService, AnalyticsService ...)
     │                         │
     │ JPA for writes          │ JDBC for analytics / reads
     ▼                         ▼
JPA Repositories          DAO Interfaces
(StudentRepository ...)   (StudentDao, MarkDao, AttendanceDao)
     │                         │
     │                    JDBC Implementations
     │                    (StudentJdbcDao, MarkJdbcDao, AttendanceJdbcDao)
     │                         │
     └──────────┬──────────────┘
                ▼
       HikariCP Connection Pool
       (pool name: SMS-HikariPool)
                │
                ▼
         PostgreSQL — sms_db
```

The architecture uses a **hybrid approach**:
- **JPA / Hibernate** handles all entity persistence (Create, Update, Delete)
- **JDBC via JdbcTemplate** handles complex analytics and read-heavy queries — faster, full SQL control, no ORM overhead
- Both layers share the **same HikariCP connection pool** configured in `DatabaseConfig.java`

---

## ★ JDBC + HikariCP Layer

### How a JDBC Query Flows Through the App

```
Service calls dao.getAttendanceSummary(studentId)
        │
        ▼
AttendanceJdbcDao.getAttendanceSummary()
        │  Calls jdbcTemplate.queryForObject(sql, rowMapper, studentId)
        ▼
JdbcTemplate (Spring wrapper)
        │  Creates a PreparedStatement with ? placeholder — SQL-injection safe
        ▼
HikariCP Pool (SMS-HikariPool)
        │  Borrows one of the idle connections (no new TCP handshake needed)
        ▼
PostgreSQL JDBC Driver
        │  Executes the query on the DB server
        ▼
PostgreSQL sms_db
        │  Returns ResultSet
        ▼
RowMapper maps ResultSet → Java object
        │
        ▼
HikariCP returns the connection back to the pool automatically
        │
        ▼
Result returned to Service → Controller → Browser
```

### HikariCP Pool Parameters

| Parameter | Value | What It Means |
|---|---|---|
| `pool-name` | `SMS-HikariPool` | Visible in all log lines — easy to spot |
| `maximum-pool-size` | `10` | At most 10 simultaneous DB connections |
| `minimum-idle` | `3` | Always keep 3 warm connections ready |
| `connection-timeout` | `30,000 ms` | Max wait for a free connection before error |
| `idle-timeout` | `600,000 ms` | Drop idle connection after 10 minutes |
| `max-lifetime` | `1,800,000 ms` | Retire a connection after 30 minutes |
| `connection-test-query` | `SELECT 1` | Ping query to verify connection is alive |

### DAO Responsibilities

| Interface | JDBC Implementation | What It Does |
|---|---|---|
| `StudentDao` | `StudentJdbcDao` | `findAll`, `findById`, `search`, `findByClassName`, `countActive` |
| `MarkDao` | `MarkJdbcDao` | `findSubjectAverages`, `findStudentRankingData`, `countPassed`, `countFailed`, `findClassAverage` |
| `AttendanceDao` | `AttendanceJdbcDao` | `getAttendanceSummary`, `getClassAttendanceAverage`, `countBelowThreshold` |

### Live JDBC Health Check Endpoint

Login as Admin, then open:

```
GET http://localhost:8080/api/db/health
```

Sample JSON response:
```json
{
  "success": true,
  "data": {
    "status": "UP ✅",
    "database": "PostgreSQL",
    "jdbcDriver": "org.postgresql.Driver",
    "dbVersion": "PostgreSQL 16.2 on x86_64-pc-linux-gnu ...",
    "queryResponseMs": "4 ms",
    "pool": {
      "poolName": "SMS-HikariPool",
      "maximumPoolSize": 10,
      "minimumIdle": 3,
      "activeConnections": 1,
      "idleConnections": 2,
      "totalConnections": 3,
      "threadsAwaitingConnection": 0
    }
  }
}
```

```
GET http://localhost:8080/api/db/pool   ← Pool metrics only
```

---

## 🐘 PostgreSQL Setup

### Step 1 — Install PostgreSQL

**Windows:** Download the installer from https://www.postgresql.org/download/windows and run it. Remember the password you set for the `postgres` user.

**macOS:**
```bash
brew install postgresql@16
brew services start postgresql@16
```

**Linux (Ubuntu/Debian):**
```bash
sudo apt install postgresql postgresql-contrib -y
sudo systemctl start postgresql
```

---

### Step 2 — Create the Database

```bash
# Open the PostgreSQL shell
psql -U postgres

# Inside psql — create the database
CREATE DATABASE sms_db;

# Confirm it was created
\l

# Exit
\q
```

---

### Step 3 — Run the Schema Script

```bash
psql -U postgres -d sms_db -f src/main/resources/schema-postgresql.sql
```

This creates all tables (`students`, `subjects`, `marks`, `attendance`, `users`) with indexes and constraints. JPA (`ddl-auto=update`) will also maintain schema automatically on each startup.

---

### Step 4 — Set Your Password

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/sms_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_POSTGRES_PASSWORD_HERE
```

---

## ▶️ Running the Application

```bash
# Go to the project root (folder containing pom.xml)
cd student-management-system

# Start the app (first run downloads ~150MB of dependencies)
mvn spring-boot:run
```

✅ The app is ready when you see all three of these lines:
```
=== HikariCP pool 'SMS-HikariPool' initialised → jdbc:postgresql://localhost:5432/sms_db ===
=== Pool size: min-idle=3, max=10 ===
=== Demo data seeded: 10 students, 5 subjects ===
Started StudentManagementApplication in X.XXX seconds
```

Then open: **http://localhost:8080**

### Handy Commands

```bash
# Clean build — fixes most errors
mvn clean install

# Run on a different port
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=9090

# Skip tests
mvn clean install -DskipTests

# Stop the app
Ctrl + C
```

---

## 🔐 Default Login Credentials

| Role | Username | Password | What They Can Do |
|---|---|---|---|
| 👑 Admin | `admin` | `admin123` | Everything — full CRUD, DB health, user management |
| 👩‍🏫 Teacher | `teacher` | `teacher123` | View students, enter marks, mark attendance |

> Demo data is auto-seeded on every startup — 10 students, 5 subjects, marks for all, and 30 days of attendance history.

---

## 📡 REST API Reference

All endpoints except `/api/auth/login` require this header:
```
Authorization: Bearer <your_jwt_token>
```

### Authentication

| Method | Endpoint | Body |
|---|---|---|
| POST | `/api/auth/login` | `{ "username": "admin", "password": "admin123" }` |

### Students

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/students` | Auth |
| GET | `/api/students/{id}` | Auth |
| GET | `/api/students/roll/{rollNumber}` | Auth |
| GET | `/api/students/search?q=` | Auth |
| GET | `/api/students/class/{className}` | Auth |
| GET | `/api/students/classes` | Auth |
| GET | `/api/students/rankings?examType=FINAL` | Auth |
| POST | `/api/students` | Admin only |
| PUT | `/api/students/{id}` | Admin only |
| DELETE | `/api/students/{id}` | Admin only |

### Marks

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/marks/student/{id}` | Auth |
| GET | `/api/marks/student/{id}/{examType}` | Auth |
| POST | `/api/marks` | Auth |
| POST | `/api/marks/bulk` | Auth |
| DELETE | `/api/marks/{id}` | Admin only |

### Attendance

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/attendance/student/{id}` | Auth |
| GET | `/api/attendance/student/{id}/summary` | Auth |
| GET | `/api/attendance/date/{date}` | Auth |
| POST | `/api/attendance` | Auth |
| POST | `/api/attendance/bulk` | Auth |

### Subjects

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/subjects` | Auth |
| GET | `/api/subjects/{id}` | Auth |
| POST | `/api/subjects` | Admin only |
| PUT | `/api/subjects/{id}` | Admin only |
| DELETE | `/api/subjects/{id}` | Admin only |

### Analytics

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/analytics?examType=FINAL` | Auth |

### Database Health ★

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | `/api/db/health` | PostgreSQL ping + full pool stats | Admin only |
| GET | `/api/db/pool` | HikariCP pool metrics only | Admin only |

---

## 🔒 Role-Based Access Control

| Feature | Admin 👑 | Teacher 👩‍🏫 |
|---|:---:|:---:|
| View students | ✅ | ✅ |
| Add / Edit students | ✅ | ❌ |
| Delete students | ✅ | ❌ |
| View marks | ✅ | ✅ |
| Add / Edit marks | ✅ | ✅ |
| Delete marks | ✅ | ❌ |
| Mark attendance | ✅ | ✅ |
| View analytics | ✅ | ✅ |
| View rankings | ✅ | ✅ |
| Manage subjects | ✅ | ❌ |
| DB health / pool stats | ✅ | ❌ |

---

## 🎓 Grading Scale

| Grade | Percentage | Grade Points |
|---|---|---|
| O — Outstanding | ≥ 90% | 10.0 |
| A+ | ≥ 80% | 9.0 |
| A | ≥ 70% | 8.0 |
| B+ | ≥ 60% | 7.0 |
| B | ≥ 50% | 6.0 |
| C | ≥ 40% | 5.0 |
| F — Fail | < 40% | 0.0 |

---

## 🧺 Java Collections Used

| Collection | Where Used | Purpose |
|---|---|---|
| `ArrayList` | Student lists, mark lists, rankings, failed subjects | General ordered collection |
| `HashMap` | `subjectMarks: Map<String, Double>` per student | Subject name → percentage mapping |
| `LinkedHashMap` | Grade distribution map, subject averages in DAO | Preserves insertion order (O → F) |
| `TreeMap` | Subject averages in AnalyticsService | Alphabetical ordering of subjects |
| `ArrayDeque` | Bulk attendance in AttendanceService | Queue pattern for batch processing |
| `Set` (via JPA) | Unique roll numbers, unique subject codes | Enforced at both app and DB level |

---

## 🎨 UI Features

| Page | Features |
|---|---|
| **Login** | Glassmorphism design, animated orbs, quick-fill demo buttons |
| **Dashboard** | 5 stat cards, grade donut chart, subject bar chart, top performers table, at-risk students |
| **Students** | Searchable + filterable table, avatar initials, attendance progress bars, grade badges, student profile modal with full details |
| **Marks** | Per-student per-exam view, summary banner (total score / avg / grade / status), subject breakdown with progress bars |
| **Attendance** | 4 summary cards, date-ordered records table, status badges |
| **Subjects** | CRUD table, subject code badges, admin-only edit and delete |
| **Analytics** | Pass/Fail pie chart, subject averages bar chart, grade distribution grid |
| **Rankings** | 🥇🥈🥉 podium-styled leaderboard with gold/silver/bronze avatars and star icons |

---

## 🔧 Troubleshooting

| Problem | Fix |
|---|---|
| `Connection refused` on startup | PostgreSQL is not running. Windows: `net start postgresql-x64-16`. Linux: `sudo systemctl start postgresql` |
| `password authentication failed` | Update `spring.datasource.password` in `application.properties` |
| `database "sms_db" does not exist` | Run `CREATE DATABASE sms_db;` in psql before starting the app |
| Port 8080 already in use | Add `server.port=9090` to `application.properties`, then visit `http://localhost:9090` |
| `'mvn' is not recognized` | Maven not on PATH — open a new terminal after adding Maven to System Variables |
| `'java' is not recognized` | Java not installed or JAVA_HOME not set — reinstall JDK 17 with JAVA_HOME option ticked |
| Login gives `Invalid credentials` | Demo users are seeded on startup — always use `admin / admin123` |
| Build fails with compilation errors | Run `mvn clean install -U` to force-refresh all Maven dependencies |
| HikariCP pool exhausted in logs | Increase `spring.datasource.hikari.maximum-pool-size` in `application.properties` |

---

## 📊 Total File Summary

| Layer | Files |
|---|---|
| Config (Security, JWT, HikariCP, DataInitializer) | 5 |
| Models (JPA Entities) | 6 |
| DAO Interfaces ★ JDBC | 3 |
| DAO JDBC Implementations ★ | 3 |
| JPA Repositories | 5 |
| Services | 7 |
| Controllers (incl. DB Health ★) | 6 |
| DTOs | 11 |
| Exceptions | 3 |
| Resources (properties, SQL schema, HTML pages) | 4 |
| **Total** | **53** |

---

*Built with ❤️ using Spring Boot 3.2 · PostgreSQL · HikariCP · JWT · Chart.js*