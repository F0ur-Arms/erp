## University ERP Project: Test Plan & Strategy

This document outlines my complete testing approach for the new ERP system. I'm focusing on making sure every piece of core functionality is robust, secure, and user-friendly before we go live.

### ** My Environment Setup**


Before starting, I'll make sure the environment is ready.

  * **Prerequisites:** I'll confirm I have **Java 21+**, **MySQL 8.0+**, and **Maven 3.6+** installed and running smoothly.
  * **Test Accounts:** I'll be relying on the following specific roles for testing access and permissions:
      * **Admin:** `admin1 / password`
      * **Instructor:** `inst1 / password`
      * **Students:** `stu1 / password` and `stu2 / password` (Crucial for isolation tests\!)
  * **Database Setup:** The first step is running the necessary scripts to set up the dual database system—one for authentication and one for ERP data—and populate it with initial data and hashed passwords.

> ```bash
> mysql -u root -p < database/create_auth_db.sql
> mysql -u root -p < database/create_erp_db.sql
> mysql -u root -p < database/seed_with_passwords.sql
> ```

-----

### **Test Case Execution Roadmap**

I've broken the tests down into seven major categories, covering 42 specific scenarios. The goal for every single one is a **PASS** status.

## 1\. Login & Role Authentication (L1 - L4)

This is the foundation—ensuring only authorized users get in and that they land in the right place.

  * **L1 (Negative Test):** I'll check that using a wrong password gets a clean, professional error and keeps me on the login screen.
  * **L2 - L4 (Positive Tests):** I'll confirm that **Student**, **Instructor**, and **Admin** users are all successfully authenticated and immediately directed to their correct dashboards with all the expected navigation tabs available.

-----

## 2\. Student Features (S1 - S10)

This is the largest block, covering the core student experience from registration to grades.

  * **Registration Flow:** I'll verify the **Course Catalog (S1)** loads correctly and that registration works (**S2**). I'll then hit the guardrails: preventing **Duplicate Registration (S3)** and blocking enrollment in a **Full Section (S4)**.
  * **Enrollment Management:** I need to make sure students can **Drop sections (S5)** before the deadline, and that the system correctly **Blocks drops after the deadline (S6)** with a proper error message.
  * **Data Views & Exports:** I'll confirm the **Timetable (S7)** and **Grades (S8)** tabs show accurate data, making sure a student can *only* see their own information (**E2** is key here). Finally, I'll test the **Export CSV (S9)** and **Export PDF (S10)** functions to ensure the transcripts are correctly formatted and saved.

-----

## 3\. Instructor Features (I1 - I6)

The focus here is on accurate grade management and strict access control.

  * **Gradebook:** **I2** ensures I can successfully **Enter Scores** and save them. **I3** is critical: verifying the **Final Grade calculation** uses the correct weighting formula. I'll also check the negative case, **I4**, to make sure it throws an error if scores are missing when I try to compute the final grade.
  * **Access Control:** I'll verify **I1** that the instructor only sees *their* assigned sections. I'll then specifically attempt **I5**: trying to access another instructor's section to ensure I get the "Not your section" access error.
  * **Statistics:** Finally, I'll confirm **I6** that class statistics are calculated and displayed correctly for the assigned section.

-----

## 4\. Admin Features (A1 - A8)

Testing the system's management and maintenance capabilities.

  * **User & Course Management:** I'll run through creating a **Student User (A1)**, a **Course (A2)**, and a **Section (A3)**, making sure the changes propagate correctly (e.g., the section is visible to students and instructors). I'll also ensure I can correctly **Assign an Instructor (A4)** to a new section.
  * **Maintenance Mode:** This is a crucial workflow. I'll **Enable Maintenance Mode (A5)**, confirming the system-wide banner appears. Then, I'll verify that it correctly **Blocks Student Writes (A6)** (like registration) and **Blocks Instructor Writes (A7)** (like grade entry). Finally, I'll confirm **Disabling Maintenance Mode (A8)** restores normal operation instantly.

-----

## 5\. Password & Security (P1 - P5)

This section ensures we adhere to security best practices.

  * **Database Structure:** I'll query the databases to confirm **P1** that passwords are stored as **BCrypt hashes** (starting with `$2a$` or `$2b$`) in the Auth DB. Critically, **P2** confirms the ERP DB contains **no password-related columns**.
  * **Auth Flow:** **P3** verifies that login is correctly using the Auth DB for credentials before fetching the user profile from the ERP DB.
  * **Password Management:** I'll test the user-facing **Change Password (P4)** functionality and ensure **P5** that a user cannot bypass the process by entering an incorrect current password.

-----

## 6\. Edge Cases & Negative Tests (E1 - E5)

Intentionally trying to break the system to ensure robust error handling and validation.

  * **Input Validation:** **E1** and **E5** check for things like preventing **Negative Capacity** and rejecting out-of-range **Scores (0-100)**.
  * **Access/Data Isolation:** This is vital. I'll check **E2** that **Student Data Isolation** is enforced (stu1 can't see stu2's schedule). I'll also re-verify **E3** and **E4** to make sure **Instructor Access Control** and **Duplicate Enrollment Prevention** are enforced at the database level, not just in the UI.

-----

## 7\. UI/UX and Performance (U1 - U3, Perf1 - Perf2)

Focusing on the user experience and overall system speed.

  * **User Experience:** I'll check that all **Error Messages (U1)** are clear, actionable, and not just cryptic codes. I'll also confirm that **Table Sorting (U2)** works across all major data grids (Catalog, My Sections, etc.).
  * **Performance:** I'll test the real-world feel: making sure the heavily-loaded **Catalog loads within 3 seconds (Perf1)** and that the **Application Startup (Perf2)** is fast, with the login window appearing in under 2 seconds.