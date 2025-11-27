# University ERP System - Project Report

## 1. Introduction

This report documents the development of a desktop Enterprise Resource Planning (ERP) system for university course management. The application is built using Java Swing and MySQL, providing a comprehensive solution for managing courses, class sections, enrollments, and grades across three distinct user roles: Students, Instructors, and Administrators.

### 1.1 System Overview

The ERP system is designed with a clear separation of concerns:
- **Authentication Database (Auth DB)**: Stores user credentials, roles, and password hashes
- **ERP Database**: Manages all academic data including courses, sections, enrollments, and grades
- **Three-Tier Architecture**: UI Layer → Service Layer → Data Access Layer

### 1.2 Technology Stack

- **Language**: Java 21
- **UI Framework**: Java Swing with FlatLaf for modern styling
- **Database**: MySQL 8.0+ with two separate databases
- **Password Security**: BCrypt hashing (jBCrypt library)
- **Build Tool**: Maven 3.6+
- **Export Libraries**: OpenCSV for CSV, OpenPDF for PDF
- **Logging**: SLF4J with Logback

---

## 2. Final Grade Weighting Rule

The system implements a flexible final grade computation mechanism that supports both course-specific and default weighting schemes.

### 2.1 Default Weighting Scheme

When a course does not have custom grade components defined, the system uses the following default weights:

- **Quiz**: 20% (0.20)
- **Midterm**: 30% (0.30)
- **End-Semester**: 50% (0.50)

**Formula:**
```
Final Grade = (Quiz Score × 0.20) + (Midterm Score × 0.30) + (End-Semester Score × 0.50)
```

### 2.2 Course-Specific Weighting

Administrators can define custom grade components when creating a course. Each component must:
- Have a unique name (e.g., "Assignment", "Project", "Lab")
- Have a percentage value between 0 and 100
- Sum to exactly 100% across all components

**Example:**
A course with components:
- Assignment: 30%
- Midterm: 30%
- Final: 40%

**Formula:**
```
Final Grade = (Assignment Score × 0.30) + (Midterm Score × 0.30) + (Final Score × 0.40)
```

### 2.3 Implementation Details

The final grade computation is implemented in `InstructorService.computeFinalGrade()`:
1. Retrieves course-specific components from the database
2. Falls back to default components (QUIZ, MIDTERM, END_SEM) if none are defined
3. Validates that all required components have scores entered
4. Computes weighted average using the formula above
5. Updates the `final_grade` field in the `grades` table

**Code Location**: `src/main/java/edu/univ/erp/service/InstructorService.java` (lines 76-147)

---

## 3. Role-Based Access Control & Maintenance Mode Enforcement

### 3.1 Access Control Architecture

The system implements role-based access control through the `AccessControl` class, which validates permissions before any data modification operation.

### 3.2 Role Permissions

#### **Admin**
- Full system access
- Create/edit/delete users (students, instructors, admins)
- Create/edit/delete courses and sections
- Assign instructors to sections
- Toggle maintenance mode
- View all data across the system

#### **Instructor**
- View only their assigned sections
- Enter scores for assessments in their sections
- Compute final grades for their students
- View class statistics (averages, etc.)
- Cannot modify sections they don't teach
- Cannot access other instructors' sections

#### **Student**
- Browse course catalog
- Register/drop sections (subject to capacity and deadlines)
- View their own timetable
- View their own grades
- Download their transcript (CSV/PDF)
- Cannot view or modify other students' data

### 3.3 Access Control Implementation

All service methods check permissions before executing:

**Example from `StudentService.registerForSection()`:**
```java
if (!session.isStudent()) {
    return ServiceResult.error("Only students can register for sections");
}
```

**Example from `InstructorService.enterScore()`:**
```java
if (!AccessControl.canAccessSection(sectionId)) {
    return ServiceResult.error("Not your section");
}
```

**Code Location**: `src/main/java/edu/univ/erp/access/AccessControl.java`

### 3.4 Maintenance Mode

Maintenance mode is a system-wide setting that restricts write operations for non-admin users.

#### **When Maintenance Mode is ON:**
- Students and instructors can log in and view data
- All write operations are blocked (register, drop, grade entry, etc.)
- A visible banner is displayed at the top of all dashboards
- Clear error messages inform users that the system is in maintenance mode
- Only admins can perform write operations

#### **When Maintenance Mode is OFF:**
- Normal operation resumes
- All users can perform their role-appropriate actions

#### **Implementation:**

The maintenance mode flag is stored in the `settings` table:
- Key: `maintenance_mode`
- Value: `true` or `false`

**Enforcement Points:**
1. `AccessControl.canWrite()` checks maintenance mode before allowing any write operation
2. All service methods call `AccessControl.canWrite()` before modifying data
3. UI components display a banner when maintenance mode is active

**Code Locations:**
- Maintenance check: `src/main/java/edu/univ/erp/access/AccessControl.java` (lines 19-42)
- Toggle functionality: `src/main/java/edu/univ/erp/service/AdminService.java` (lines 166-179)
- UI banner: `src/main/java/edu/univ/erp/ui/BaseDashboard.java`

---

## 4. Database Schema

### 4.1 Auth Database (`univ_auth`)

#### **Table: `users_auth`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| user_id | INT | PRIMARY KEY, AUTO_INCREMENT | Unique user identifier |
| username | VARCHAR(50) | UNIQUE, NOT NULL | Login username |
| role | ENUM | NOT NULL | 'STUDENT', 'INSTRUCTOR', or 'ADMIN' |
| password_hash | VARCHAR(255) | NOT NULL | BCrypt hashed password |
| status | VARCHAR(20) | DEFAULT 'ACTIVE' | User account status |
| last_login | DATETIME | NULL | Last login timestamp |
| failed_login_attempts | INT | DEFAULT 0 | Failed login counter |

**Indexes:**
- `idx_username` on `username`

### 4.2 ERP Database (`univ_erp`)

#### **Table: `students`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| user_id | INT | PRIMARY KEY, FK → users_auth.user_id | Links to auth DB |
| roll_no | VARCHAR(20) | UNIQUE, NOT NULL | Student roll number |
| program | VARCHAR(100) | NULL | Academic program |
| year | INT | NULL | Academic year |

#### **Table: `instructors`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| user_id | INT | PRIMARY KEY, FK → users_auth.user_id | Links to auth DB |
| department | VARCHAR(100) | NULL | Department name |

#### **Table: `courses`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| code | VARCHAR(20) | PRIMARY KEY | Course code (e.g., "CS101") |
| title | VARCHAR(200) | NOT NULL | Course title |
| credits | INT | NOT NULL | Credit hours |
| allowed_branches | VARCHAR(255) | DEFAULT 'ALL' | Comma-separated allowed programs |

#### **Table: `sections`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Section identifier |
| course_code | VARCHAR(20) | NOT NULL, FK → courses.code | Course reference |
| instructor_id | INT | NULL, FK → instructors.user_id | Assigned instructor |
| day_time | VARCHAR(100) | NULL | Schedule (e.g., "Mon/Wed 10:00-11:30") |
| room | VARCHAR(50) | NULL | Classroom location |
| capacity | INT | NOT NULL, DEFAULT 30 | Maximum enrollment |
| semester | VARCHAR(20) | NULL | Semester (e.g., "Fall", "Spring") |
| year | INT | NULL | Academic year |

**Indexes:**
- `idx_course` on `course_code`
- `idx_instructor` on `instructor_id`
- `idx_semester_year` on `(semester, year)`

#### **Table: `enrollments`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Enrollment identifier |
| student_id | INT | NOT NULL, FK → students.user_id | Enrolled student |
| section_id | INT | NOT NULL, FK → sections.id | Section enrolled in |
| status | VARCHAR(20) | DEFAULT 'ENROLLED' | Enrollment status |
| enrollment_date | DATETIME | DEFAULT CURRENT_TIMESTAMP | Registration timestamp |

**Constraints:**
- `UNIQUE KEY unique_enrollment (student_id, section_id)` - Prevents duplicate enrollments

**Indexes:**
- `idx_student` on `student_id`
- `idx_section` on `section_id`

#### **Table: `grades`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | INT | PRIMARY KEY, AUTO_INCREMENT | Grade record identifier |
| enrollment_id | INT | NOT NULL, FK → enrollments.id | Associated enrollment |
| component | VARCHAR(50) | NOT NULL | Assessment type (e.g., "QUIZ", "MIDTERM") |
| score | DECIMAL(5,2) | NULL | Component score (0-100) |
| final_grade | DECIMAL(5,2) | NULL | Computed final grade |

**Indexes:**
- `idx_enrollment` on `enrollment_id`
- `idx_component` on `component`

#### **Table: `settings`**
| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| key_name | VARCHAR(50) | PRIMARY KEY | Setting key |
| value | TEXT | NULL | Setting value |
| updated_at | DATETIME | DEFAULT CURRENT_TIMESTAMP ON UPDATE | Last update time |

**Common Settings:**
- `maintenance_mode`: `true` or `false`
- `drop_deadline`: Date string (e.g., "2024-12-15")

### 4.3 Database Relationships

- **Auth DB ↔ ERP DB**: Linked via `user_id` (students and instructors reference `users_auth.user_id`)
- **Cascade Deletes**: Deleting a user in Auth DB cascades to student/instructor records in ERP DB
- **Referential Integrity**: Foreign keys ensure data consistency across tables

---

## 5. Additional Features Implemented

### 5.1 Change Password Functionality

Users can change their password through the "File → Change Password" menu option:
- Validates current password against stored hash
- Requires new password to be at least 6 characters
- Prevents reusing the current password
- Updates password hash in Auth DB using BCrypt

**Implementation**: `AuthDAO.changePassword()`, `CommonService.changePassword()`

### 5.2 Schedule Conflict Detection

When registering for a section, the system checks for schedule conflicts:
- Compares day/time slots of existing enrollments
- Prevents registration if there's a time overlap
- Provides clear error message indicating the conflicting course

**Implementation**: `StudentService.findScheduleConflict()`

### 5.3 Program/Branch Restrictions

Courses can be restricted to specific academic programs:
- Admin can specify allowed branches when creating a course
- Students can only register for courses allowed for their program
- Catalog filters sections based on student's program

**Implementation**: `Course.allowedBranches`, `SectionInfo.isProgramAllowed()`

### 5.4 Drop Deadline Enforcement

Students cannot drop sections after a specified deadline:
- Deadline stored in `settings` table
- Validated before processing drop requests
- Clear error message if deadline has passed

**Implementation**: `StudentService.dropSection()`, `getDropDeadline()`

### 5.5 Export Functionality

**CSV Export:**
- Students can export transcript as CSV
- Includes course code, title, credits, final grade
- Uses OpenCSV library for formatting

**PDF Export:**
- Students can export transcript as PDF
- Formatted with university branding
- Includes all completed courses with grades
- Uses OpenPDF library

**Implementation**: `ExportUtil.exportTranscriptCSV()`, `ExportUtil.exportTranscriptPDF()`

### 5.6 Modern UI with FlatLaf

- Clean, modern interface using FlatLaf Look & Feel
- Consistent button styling across all dashboards
- Responsive tables with sorting capabilities
- Clear visual hierarchy with cards and shadows
- Maintenance mode banner for visibility

**Implementation**: `Ui` class centralizes all styling

### 5.7 Default Academic Year

System defaults to year 2025 when no sections exist, ensuring consistent behavior on first launch.

**Implementation**: `CommonService.getDefaultAcademicYear()`

---

## 6. Screenshots

This section provides visual documentation of the University ERP System's user interface and key features.

### 6.1 Login Window

![Login Window](screenshots/login.png)

The login interface provides secure access to the system with username and password authentication. The system uses BCrypt password hashing for security. Users must enter their credentials to access role-specific dashboards.

### 6.2 Student Dashboard

#### 6.2.1 Course Catalog

![Student Course Catalog](screenshots/student_catalog.png)

Students can browse available courses and sections, view capacity, instructors, and schedules. The catalog supports sorting and searching functionality. Students can select a section and register if seats are available.

#### 6.2.2 My Registrations

![Student Registrations](screenshots/student_registrations.png)

Students can view all their enrolled sections and drop courses before the deadline. The interface shows course details, schedule, and enrollment status. Students can manage their course registrations from this tab.

#### 6.2.3 Timetable

![Student Timetable](screenshots/student_timetable.png)

A weekly view of the student's schedule showing all enrolled sections with day, time, and room information. This helps students plan their weekly schedule and avoid conflicts.

#### 6.2.4 Grades

![Student Grades](screenshots/student_grades.png)

Students can view their academic transcript with all courses, assessment components (Quiz, Midterm, End-Semester), and final grades. Export options for CSV and PDF are available from this interface.

### 6.3 Instructor Dashboard

#### 6.3.1 My Sections

![Instructor Sections](screenshots/instructor_sections.png)

Instructors can view all sections assigned to them, including course information, schedule, room, and enrollment statistics. This tab provides an overview of all classes the instructor is teaching.

#### 6.3.2 Gradebook

![Instructor Gradebook](screenshots/instructor_gradebook.png)

Instructors can enter scores for assessment components and compute final grades using the configured weighting scheme (default: Quiz 20%, Midterm 30%, End-Semester 50%). The gradebook shows all enrolled students and their scores.

### 6.4 Admin Dashboard

#### 6.4.1 Users Management

![Admin Users](screenshots/admin_users.png)

Administrators can create, edit, unlock, and delete user accounts. The interface shows user ID, username, role, and account status (including locked accounts). Admins have full control over user management.

#### 6.4.2 Courses Management

![Admin Courses](screenshots/admin_courses.png)

Course creation and management interface allowing admins to define course codes, titles, credits, allowed branches, and custom grade components with specific weights. This is where the course catalog is maintained.

#### 6.4.3 Sections Management

![Admin Sections](screenshots/admin_sections.png)

Section creation and management with options to assign instructors, set schedules, capacity, and academic term information. Admins can create multiple sections for each course and manage class offerings.

#### 6.4.4 Maintenance Mode

![Maintenance Mode](screenshots/maintenance_mode.png)

Administrators can toggle maintenance mode, which makes the system read-only for students and instructors while allowing admins to continue all operations. This feature is essential for system updates and maintenance.

---

## 7. Conclusion

The University ERP System successfully implements all required features with a focus on security, usability, and maintainability. The separation of authentication and ERP data, combined with robust access control and maintenance mode, ensures data integrity and system stability. The flexible grade computation system supports both default and custom weighting schemes, making it adaptable to various course structures.

The system is ready for deployment and can be extended with additional features such as prerequisite checking, advanced reporting, and backup/restore functionality.

---
