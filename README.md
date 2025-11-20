# University ERP System

A desktop application for managing university courses, enrollments, and grades, built with Java Swing and MySQL.

## Features

- **Three User Roles:**
  - **Student**: Browse catalog, register/drop sections, view timetable and grades, download transcript
  - **Instructor**: Manage assigned sections, enter scores, compute final grades, view statistics
  - **Admin**: Manage users, courses, sections, assign instructors, toggle maintenance mode

- **Security:**
  - Separate authentication database (Auth DB) with password hashing (BCrypt)
  - Role-based access control
  - Maintenance mode (view-only for students/instructors)

- **Data Management:**
  - Duplicate enrollment prevention
  - Capacity validation
  - Drop deadline enforcement
  - Final grade computation with customizable weights

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- MySQL 8.0+ or MariaDB 10.3+
- MySQL Connector/J (included via Maven)

## Setup Instructions

### 1. Database Setup

Create two databases in MySQL:

```bash
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
```

### 2. Configure Database Connection

Edit `src/main/resources/db.properties` and update the connection settings:

```properties
# Auth Database
auth.db.url=jdbc:mysql://localhost:3306/univ_auth?useSSL=false&serverTimezone=UTC
auth.db.user=root
auth.db.password=your_password

# ERP Database
erp.db.url=jdbc:mysql://localhost:3306/univ_erp?useSSL=false&serverTimezone=UTC
erp.db.user=root
erp.db.password=your_password
```

### 3. Seed Sample Data

Run the seed script to create sample users and data:

```bash
mysql -u root -p < database/seed_with_passwords.sql
```

**Note:** If login fails, generate a proper hash using VS Code (Run → "Generate Password Hash") or see password reset instructions in `HOW_TO_RUN.md`.

### 4. Build the Project

```bash
mvn clean compile
```

### 5. Run the Application

```bash
mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
```

Or compile and run:

```bash
mvn clean package
java -cp target/classes:target/dependency/* edu.univ.erp.Main
```

## Default Accounts

After running the seed script, use these accounts to login:

| Username | Role | Password | Description |
|----------|------|----------|-------------|
| admin1 | Admin | password123 | Administrator account |
| inst1 | Instructor | password123 | Instructor account |
| stu1 | Student | password123 | Student account 1 |
| stu2 | Student | password123 | Student account 2 |

**Note:** The passwords are stored as BCrypt hashes in the database. The actual password for all accounts is `password123`.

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

## Key Components

### Authentication
- Uses BCrypt for password hashing
- Separate Auth DB for credentials
- Session management for current user

### Access Control
- Role-based permissions
- Maintenance mode toggle
- Automatic validation of all operations

### Grade Computation
Default weights:
- Quiz: 20%
- Midterm: 30%
- End-Semester: 50%

Final Grade = (Quiz × 0.20) + (Midterm × 0.30) + (End-Sem × 0.50)

### Maintenance Mode
When enabled:
- Students and instructors can view data but cannot make changes
- All write operations are blocked with clear messages
- Admin can still perform all operations
- Banner displays at top of dashboards

## Database Schema

### Auth DB (`univ_auth`)
- `users_auth`: username, role, password_hash, status, last_login

### ERP DB (`univ_erp`)
- `students`: user_id (FK), roll_no, program, year
- `instructors`: user_id (FK), department
- `courses`: code, title, credits
- `sections`: course_code, instructor_id, day_time, room, capacity, semester, year
- `enrollments`: student_id, section_id, status (prevent duplicates)
- `grades`: enrollment_id, component, score, final_grade
- `settings`: key_name, value (maintenance_mode, drop_deadline)

## Testing

The application includes comprehensive access control and validation:

- ✅ Wrong password rejection
- ✅ Role-based dashboard routing
- ✅ Section capacity checks
- ✅ Duplicate enrollment prevention
- ✅ Maintenance mode enforcement
- ✅ Access rule validation
- ✅ Password hashing (no plaintext storage)

## Troubleshooting

### Connection Issues
- Verify MySQL is running: `mysqladmin -u root -p status`
- Check `db.properties` settings
- Ensure databases exist and are accessible

### Build Issues
- Run `mvn clean install` to download dependencies
- Check Java version: `java -version` (should be 11+)
- Verify Maven: `mvn -version`

### Login Issues
- Ensure seed script ran successfully
- Check that password hashes are stored correctly
- Verify user exists in `univ_auth.users_auth` table

## Development

### Adding New Features
1. Add domain model in `domain/` package
2. Create DAO methods in `data/ErpDAO.java` or `data/AuthDAO.java`
3. Implement business logic in `service/` package
4. Add UI components in `ui/` package
5. Ensure access control in `access/AccessControl.java`

## License

This project is for educational purposes. See academic integrity guidelines.

## Author

University ERP System - Academic Project

