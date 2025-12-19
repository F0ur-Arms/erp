## University ERP System: The Desktop Academic Manager

Hey there\! Welcome to the repository for the University ERP System. This project is a robust **desktop application** designed to handle all core university course management tasks—from student enrollment to final grade computation. It's built on a solid **Java Swing** foundation with a secure **MySQL** backend.

-----

##  What It Does

The system is built around three distinct user roles, each with specialized access (Role-Based Access Control, or **RBAC**).

### Key Features by Role:

  * **Students :**
      * Browse the **Course Catalog** and manage enrollments (register/drop sections).
      * View their personal **Timetable** and **Grades**.
      * Download their official **Transcript** (CSV or PDF).
  * **Instructors :**
      * Manage **assigned sections** only.
      * **Enter scores** and **compute final grades** using customizable weights.
      * View class **statistics** (averages, etc.).
  * **Administrators :**
      * Full control: Manage **users, courses, and sections**.
      * Assign instructors to sections.
      * Toggle **Maintenance Mode** (a critical security feature that makes the system view-only for everyone else).

### Under the Hood (Security & Integrity)

  * **Security:** We use a **separate Auth Database** and **BCrypt password hashing** for robust security.
  * **Data Integrity:** The system automatically handles **duplicate enrollment prevention**, capacity validation, and strict **drop deadline enforcement**.

-----

## 🛠️ Requirements & Quick Setup

You'll need a few things to get started:

### Prerequisites

  * **Java 21** or newer (Essential for modern features).
  * **Maven 3.6+** (To build the project).
  * **MySQL 8.0+** (Our database backbone).

### Get It Running\! 

1.  **Set Up the Databases:** Run these scripts to create our separate Auth and ERP databases and seed them with initial data:

    ```bash
    mysql -u root -p < database/create_auth_db.sql
    mysql -u root -p < database/create_erp_db.sql
    mysql -u root -p < database/seed_with_passwords.sql
    ```

2.  **Configure Credentials:** Open `src/main/resources/db.properties` and add your MySQL username and password so the app can connect.

3.  **Build & Launch:**

    ```bash
    mvn clean compile
    mvn exec:java -Dexec.mainClass="edu.univ.erp.Main"
    ```

### Ready-to-Go Login Accounts

You can dive right in using these default credentials (all passwords are 'password'):

| Username | Role |
| :--- | :--- |
| **admin1** | Admin |
| **inst1** | Instructor |
| **stu1** | Student |
| **stu2** | Student |

> **Need more detail?** Check out the full, step-by-step guide in [HOW\_TO\_RUN.md](https://www.google.com/search?q=HOW_TO_RUN.md).

-----

## Project Structure Overview

The code follows a clean, layered architecture:

```
src/main/java/edu/univ/erp/
├── Main.java                    # App entry point
├── config/                      # Database connection settings
├── domain/                      # Data models (Course, Student, etc.)
├── data/                        # Data Access Layer (DAO)
├── service/                     # **Business Logic Layer**
└── ui/                          # User Interface (Swing/FlatLaf)
    ├── student/
    ├── instructor/
    └── admin/
```

### Technology Snapshot

We've used a modern, stable stack: **Java 21**, **Java Swing** with the sleek **FlatLaf** theme, **MySQL 8.0+**, **BCrypt**, and **Maven**. Exports rely on **OpenCSV** and **OpenPDF**.

-----

## Find Out More

We've documented everything thoroughly:

  * **PROJECT\_REPORT.md:** The **full documentation** package with architectural deep-dives and screenshots.
  * **TEST\_PLAN.md:** The complete list of test cases executed.
  * **TEST\_SUMMARY.md:** The final results (hint: 100% pass rate\!).

This project is intended for educational use. Feel free to explore and build upon it\!