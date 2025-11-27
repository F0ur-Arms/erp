# Test Plan

## Test Environment

Prerequisites: Java 21+, MySQL 8.0+, Maven 3.6+

Test accounts:
- admin1 / password (Admin)
- inst1 / password (Instructor)
- stu1 / password (Student)
- stu2 / password (Student)

Setup databases:
```bash
mysql -u root -p < database/create_auth_db.sql
mysql -u root -p < database/create_erp_db.sql
mysql -u root -p < database/seed_with_passwords.sql
```

## Test Cases

### Login and Roles

L1: Wrong password rejection
- Steps: Login with stu1 / wrongpassword
- Expected: Error message, stays on login screen
- Status: Pass / Fail

L2: Student login
- Steps: Login with stu1 / password
- Expected: Student dashboard opens with all tabs
- Status: Pass / Fail

L3: Instructor login
- Steps: Login with inst1 / password
- Expected: Instructor dashboard opens with all tabs
- Status: Pass / Fail

L4: Admin login
- Steps: Login with admin1 / password
- Expected: Admin dashboard opens with all tabs
- Status: Pass / Fail

### Student Features

S1: View course catalog
- Steps: Login as stu1, go to Catalog tab
- Expected: Table shows all course info, sortable
- Status: Pass / Fail

S2: Register for section
- Steps: Select section with seats, click Register
- Expected: Success, appears in My Registrations and Timetable
- Status: Pass / Fail

S3: Duplicate registration prevention
- Steps: Try to register for already enrolled section
- Expected: Error message, no duplicate created
- Status: Pass / Fail

S4: Full section registration
- Steps: Try to register for full section
- Expected: Error "Section is full"
- Status: Pass / Fail

S5: Drop section before deadline
- Steps: Go to My Registrations, select section, click Drop
- Expected: Success, section removed
- Status: Pass / Fail

S6: Drop section after deadline
- Steps: Set date after deadline, try to drop
- Expected: Error "Drop deadline has passed"
- Status: Pass / Fail

S7: View timetable
- Steps: Register for sections, go to Timetable tab
- Expected: All enrolled sections shown with schedule
- Status: Pass / Fail

S8: View grades
- Steps: Go to Grades tab
- Expected: Shows all grades, only student's own data
- Status: Pass / Fail

S9: Export CSV
- Steps: Go to Grades, click Export CSV
- Expected: CSV file saved with correct data
- Status: Pass / Fail

S10: Export PDF
- Steps: Go to Grades, click Export PDF
- Expected: PDF file saved with formatted transcript
- Status: Pass / Fail

### Instructor Features

I1: View my sections
- Steps: Login as inst1, go to My Sections
- Expected: Only inst1's sections shown
- Status: Pass / Fail

I2: Enter scores
- Steps: Go to Gradebook, select section, enter score, save
- Expected: Score saved and displayed
- Status: Pass / Fail

I3: Compute final grade
- Steps: Enter all component scores, click Compute Final Grade
- Expected: Final grade calculated correctly using weights
- Status: Pass / Fail

I4: Missing components error
- Steps: Enter only 2 components, try to compute
- Expected: Error about missing scores
- Status: Pass / Fail

I5: Access control
- Steps: Try to access other instructor's section
- Expected: Error "Not your section"
- Status: Pass / Fail

I6: View statistics
- Steps: Go to Statistics tab, select section
- Expected: Statistics shown correctly
- Status: Pass / Fail

### Admin Features

A1: Create student user
- Steps: Go to Users tab, click Add User, fill form, create
- Expected: User created, can login, profile in ERP DB
- Status: Pass / Fail

A2: Create course
- Steps: Go to Courses tab, click Add Course, fill form, create
- Expected: Course created, appears in table
- Status: Pass / Fail

A3: Create section
- Steps: Go to Sections tab, click Add Section, fill form, create
- Expected: Section created, visible to instructor and students
- Status: Pass / Fail

A4: Assign instructor
- Steps: Select section, click Assign Instructor, select inst1
- Expected: Instructor assigned, appears in inst1's sections
- Status: Pass / Fail

A5: Enable maintenance mode
- Steps: Go to Maintenance tab, toggle ON, save
- Expected: Banner appears on all dashboards
- Status: Pass / Fail

A6: Maintenance blocks student writes
- Steps: With maintenance ON, login as stu1, try to register
- Expected: Error message, operation blocked
- Status: Pass / Fail

A7: Maintenance blocks instructor writes
- Steps: With maintenance ON, login as inst1, try to enter scores
- Expected: Error message, operation blocked
- Status: Pass / Fail

A8: Disable maintenance mode
- Steps: Login as admin1, go to Maintenance, toggle OFF
- Expected: Banner disappears, normal operation resumes
- Status: Pass / Fail

### Password and Authentication

P1: Password hash storage
- Steps: Query database for password_hash
- Expected: Hash is BCrypt format, not plaintext
- Status: Pass / Fail

P2: No passwords in ERP DB
- Steps: Check all tables in univ_erp
- Expected: No password columns exist
- Status: Pass / Fail

P3: Login uses Auth DB
- Steps: Create user in Auth DB, try to login
- Expected: Login works, profile loads from ERP DB
- Status: Pass / Fail

P4: Change password
- Steps: Login, go to File menu, Change Password, enter passwords
- Expected: Password changed, can login with new password
- Status: Pass / Fail

P5: Wrong current password
- Steps: Try to change password with wrong current password
- Expected: Error "Current password is incorrect"
- Status: Pass / Fail

### Edge Cases

E1: Negative capacity validation
- Steps: Try to create section with capacity = -10
- Expected: Error "Capacity must be positive"
- Status: Pass / Fail

E2: Student data isolation
- Steps: Login as stu1, view data, logout, login as stu2
- Expected: Each student only sees own data
- Status: Pass / Fail

E3: Instructor access control
- Steps: Login as inst1, try to access other instructor's section
- Expected: Error "Not your section"
- Status: Pass / Fail

E4: Duplicate enrollment prevention
- Steps: Register for section, try to register again
- Expected: Error, no duplicate created
- Status: Pass / Fail

E5: Score validation
- Steps: Try to enter score = 150
- Expected: Error "Score must be between 0 and 100"
- Status: Pass / Fail

### UI/UX Tests

U1: Clear error messages
- Steps: Perform invalid operations
- Expected: Error messages are clear and helpful
- Status: Pass / Fail

U2: Table sorting
- Steps: Click column headers in tables
- Expected: Tables sort correctly
- Status: Pass / Fail

U3: Maintenance banner visibility
- Steps: Enable maintenance mode, login as student
- Expected: Banner clearly visible at top
- Status: Pass / Fail

### Performance Tests

Perf1: Catalog load time
- Steps: Seed database with many courses, login, go to Catalog
- Expected: Loads within 3 seconds, no freezing
- Status: Pass / Fail

Perf2: Application startup
- Steps: Launch application
- Expected: Login window appears within 2 seconds
- Status: Pass / Fail

## Notes

Run tests in order. Document any failures. Take screenshots if needed. After code changes, re-run critical tests: L1-L4, S2-S4, I2-I3, A5-A8, P1-P3.

Record results in TEST_SUMMARY.md with total tests, passed/failed counts, and any issues found.
