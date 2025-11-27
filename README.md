# University ERP System

This is a desktop application for managing university courses, enrollments, and grades. It's built using Java Swing and MySQL. The system supports three types of users: students, instructors, and administrators.

## Features

The system has three user roles:

- Students can browse the course catalog, register or drop sections, view their timetable and grades, and download their transcript
- Instructors can manage their assigned sections, enter scores, compute final grades, and view class statistics
- Administrators can manage users, courses, and sections, assign instructors, and toggle maintenance mode

Security features include separate authentication database with BCrypt password hashing, role-based access control, and a maintenance mode that makes the system view-only for students and instructors.

The system also handles duplicate enrollment prevention, capacity validation, drop deadline enforcement, and final grade computation with customizable weights.

## Prerequisites

- Java 21 or higher
- Maven 3.6+
- MySQL 8.0+ or MariaDB 10.3+

## Quick Start

First, set up the databases by running these commands:

```bash
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
mysql -u root -p < database/seed_with_passwords.sql
```

Next, edit the file `src/main/resources/db.properties` and add your MySQL username and password.

Then build and run the application:

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
```

## Default Login Credentials

| Username | Role | Password |
|----------|------|----------|
| admin1 | Admin | password |
| inst1 | Instructor | password |
| stu1 | Student | password |
| stu2 | Student | password |

## Detailed Setup Instructions

For comprehensive setup instructions, troubleshooting, and additional information, see [HOW_TO_RUN.md](HOW_TO_RUN.md).

## Project Structure

```
src/main/java/edu/univ/erp/
├── Main.java                    # Application entry point
├── config/                      # Database configuration
├── domain/                      # Domain models (Student, Course, etc.)
├── auth/                        # Authentication & session management
├── data/                        # Database access layer (DAO)
├── access/                      # Access control utilities
├── service/                     # Business logic layer
├── util/                        # Utilities (CSV/PDF export)
└── ui/                          # User interface
    ├── LoginWindow.java
    ├── BaseDashboard.java
    ├── student/                 # Student dashboard
    ├── instructor/              # Instructor dashboard
    └── admin/                   # Admin dashboard
```

## Documentation

The project includes several documentation files:

- PROJECT_REPORT.md contains the full project documentation with screenshots
- TEST_PLAN.md lists all the test cases
- TEST_SUMMARY.md shows the test execution results
- HOW_TO_RUN.md has detailed setup instructions

## Technology Stack

The application uses Java 21 with Java Swing and FlatLaf for the user interface. It connects to MySQL 8.0 or higher, using two separate databases. Passwords are secured using BCrypt hashing through the jBCrypt library. The project is built with Maven 3.6 or higher, and uses OpenCSV and OpenPDF libraries for export functionality.

## License

This project is for educational purposes.

