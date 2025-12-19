## University ERP System: Final Project Documentation

This report serves as the comprehensive documentation for the University ERP system, a robust desktop application developed using **Java Swing** and **MySQL**. We’ve successfully delivered a complete, role-based solution for managing all core academic operations, including courses, enrollments, and grades across Student, Instructor, and Administrator roles.

---

## 1. Introduction: Architecture & Technology Stack

The design prioritizes stability and security, adhering to a clear separation of concerns:

* **Security-First Database Design:** We use **two separate MySQL databases**—one strictly for user credentials and hashed passwords (**Auth DB**), and the other for all academic data (**ERP DB**). This separation ensures that even if the academic data layer is compromised, user credentials remain protected. 
* **Modern Stack:** The core logic is built on **Java 21**, featuring a modern UI layer powered by **Java Swing with FlatLaf**. **BCrypt hashing (jBCrypt)** secures all passwords.

| Component | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | Java 21 | Core development |
| **UI** | Java Swing + FlatLaf | Clean, modern interface |
| **Database** | MySQL 8.0+ (Dual DB) | Data persistence |
| **Security** | BCrypt (jBCrypt) | Password hashing |
| **Exports** | OpenCSV, OpenPDF | Transcript generation |

---

## 2. Final Grade Weighting Rule: Flexibility in Computation

We implemented a flexible system for final grade calculation, allowing it to adapt to different course structures. This logic is handled by `InstructorService.computeFinalGrade()`.

### 2.1 The Default Scheme

If an Admin doesn't define custom component weights for a course, the system automatically defaults to the standard university weighting:

| Component | Weight |
| :--- | :--- |
| **Quiz** | 20% (0.20) |
| **Midterm** | 30% (0.30) |
| **End-Semester** | 50% (0.50) |

$$\text{Final Grade} = (\text{Quiz} \times 0.20) + (\text{Midterm} \times 0.30) + (\text{End-Semester} \times 0.50)$$

### 2.2 Course-Specific Customization

Admins can easily override this default by defining unique components (e.g., 'Project', 'Lab') with custom weights. The system validates that all custom component weights sum up to exactly 100%.

---

## 3. Role-Based Access Control & Maintenance Mode

A cornerstone of the system is the robust access control implemented via the `AccessControl` class, ensuring users can only perform actions appropriate for their role.

### 3.1 Role Permissions Summary

| Role | Key Permissions | Access Control Implementation |
| :--- | :--- | :--- |
| **Admin** | Full system control, user/course/section management, **Maintenance Toggle** | Unrestricted access to `AccessControl.canWrite()` |
| **Instructor** | View *only* assigned sections, Enter/Compute Grades | `AccessControl.canAccessSection(sectionId)` check on all write operations |
| **Student** | Catalog browsing, Register/Drop (subject to rules), View *only* own data | `session.isStudent()` check on all service methods |

### 3.2 Maintenance Mode Enforcement

The system includes a critical feature to ensure data integrity during maintenance or updates. The `maintenance_mode` flag in the `settings` table is checked universally. 

* **When ON**: All Student and Instructor **write operations** (registration, grade entry, etc.) are blocked. Users are informed via a prominent **UI Banner** and clear error messages. Admins retain full control.
* **Enforcement**: Every service method that modifies data first calls `AccessControl.canWrite()`.

---

## 4. Database Schema Design

The two-database approach provides a clean, normalized structure for all university data.

### 4.1 Auth Database (`univ_auth`)

Focuses purely on security. The `users_auth` table stores usernames, roles, and the **BCrypt hashed passwords** (`password_hash`), deliberately keeping sensitive credentials out of the main ERP database.

### 4.2 ERP Database (`univ_erp`)

This is the academic core. Key tables include:

* **`students` / `instructors`**: Linked back to `users_auth` via the primary key `user_id`.
* **`courses` / `sections`**: Defines offerings, including capacity and schedules.
* **`enrollments`**: Contains the critical `unique_enrollment` constraint, preventing duplicate student registration attempts.
* **`grades`**: Stores individual component scores and the final computed grade.
* **`settings`**: Manages global variables like `maintenance_mode` and `drop_deadline`.

### 4.3 Key Relationships

Data integrity is maintained through foreign keys: the Auth DB links to the ERP DB via `user_id`, and tables like `enrollments` and `grades` maintain tight referential integrity with `sections` and `students`.

---

## 5. Additional Implemented Features

Beyond the core requirements, several key features enhance security and usability:

* **Change Password Functionality:** Users can securely update their password, validated against the current BCrypt hash and immediately updated in the Auth DB.
* **Schedule Conflict Detection:** The system prevents students from registering for sections that overlap with their existing timetable, providing a clear error message.
* **Program/Branch Restrictions:** Course creation allows Admins to specify `allowed_branches`, ensuring students can only register for courses relevant to their academic program.
* **Drop Deadline Enforcement:** The global `drop_deadline` (stored in `settings`) is checked by `StudentService.dropSection()`, blocking late drops.
* **Robust Export Functionality:** Utilizing **OpenCSV** and **OpenPDF**, the system generates clean, well-formatted transcripts, including university branding in the PDF version.
* **Modern UI (FlatLaf):** The user interface is clean, professional, and consistent, using the **FlatLaf** Look & Feel to provide a modern desktop application experience.

---

## 6. Visual Confirmation

The following screenshots confirm the successful implementation of the system's key interfaces and features.

### 6.1 Authentication and Login Interface
![Login Screen](screenshots/login.png)

### 6.2 Administrator Interfaces
![Admin Users Management](screenshots/admin_users.png)
![Admin Courses Management](screenshots/admin_courses.png)
![Admin Sections Management](screenshots/admin_sections.png)
![Maintenance Mode](screenshots/maintenance_mode.png)

### 6.3 Instructor Interfaces
![Instructor Sections View](screenshots/instructor_sections.png)
![Instructor Gradebook](screenshots/instructor_gradebook.png)

### 6.4 Student Interfaces
![Student Course Catalog](screenshots/student_catalog.png)
![Student Registrations](screenshots/student_registrations.png)
![Student Timetable](screenshots/student_timetable.png)
![Student Grades](screenshots/student_grades.png)

---

## 7. Conclusion

The University ERP System is complete, stable, and ready for deployment. We successfully implemented a secure, role-based architecture with separated databases and robust access control. The flexible final grade computation and key features like schedule conflict detection and maintenance mode ensure the system is highly usable and maintainable. This project fulfills all requirements and is a solid foundation for future enhancements.