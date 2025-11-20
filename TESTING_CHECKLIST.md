# ERP System - Comprehensive Testing Checklist

## Pre-Testing Setup
- [ ] MySQL server is running
- [ ] Databases (`univ_auth` and `univ_erp`) are created
- [ ] All migration scripts have been run
- [ ] Test data has been seeded (5 students, 2 instructors)
- [ ] Application compiles without errors

---

## 1. Authentication & Login
- [ ] Login screen displays correctly (large card, no logo, visible text fields)
- [ ] Can login as admin (username: `admin1`, password: `password123`)
- [ ] Can login as student (username: `student1` through `student5`, password: `password123`)
- [ ] Can login as instructor (username: `instructor1` or `instructor2`, password: `password123`)
- [ ] Wrong password is rejected
- [ ] Wrong username is rejected
- [ ] Year input displays correctly (format: 2025, not 2,025)
- [ ] Username and password text is clearly visible

---

## 2. Admin Dashboard - UI Elements
- [ ] Header displays correctly (profile picture, title, logout button)
- [ ] "Signed in as 'X'" text is NOT displayed
- [ ] Logout button is red
- [ ] Profile picture appears in top leftmost position
- [ ] Blue accent color is used appropriately throughout
- [ ] All buttons have smooth, rounded corners
- [ ] Maintenance banner appears when maintenance mode is enabled
- [ ] Dashboard fits properly on screen (not cramped)

---

## 3. Admin Dashboard - Users Tab
- [ ] Users table displays all users (students, instructors, admin)
- [ ] Search field filters users correctly
- [ ] Can add a new student:
  - [ ] Dialog shows "Roll Number" and "Program" labels
  - [ ] Program dropdown shows only: CSE, CSD, CSSS, CSAM, CSB, CSAI, ECE, EVE
  - [ ] Default year is set to current year (2025)
  - [ ] "Extra" and "Dept" fields are NOT present
  - [ ] Student is created successfully
- [ ] Can add a new instructor:
  - [ ] Dialog shows appropriate fields
  - [ ] Instructor is created successfully
- [ ] Can delete users:
  - [ ] "Delete User" button is visible and styled (red/danger button)
  - [ ] Must select a user before deleting
  - [ ] Cannot delete own account (error message shown)
  - [ ] Confirmation dialog appears before deletion
  - [ ] Warning message shown when deleting ADMIN users
  - [ ] User is deleted successfully
  - [ ] Related data (enrollments, grades) are cascade deleted
  - [ ] Table updates immediately after deletion
- [ ] Table updates immediately after adding/deleting

---

## 4. Admin Dashboard - Courses Tab
- [ ] Courses table displays all courses
- [ ] Search field filters courses correctly
- [ ] Can add a new course:
  - [ ] Dialog includes course code, title, credits
  - [ ] Can specify allowed branches (comma-separated or dropdown)
  - [ ] Can add course components with percentages:
    - [ ] Can add multiple components (e.g., Quiz, Midterm, End-Sem)
    - [ ] Can specify percentage for each component
    - [ ] Validation ensures percentages sum to 100%
    - [ ] Error message if percentages don't sum to 100%
  - [ ] Course is created successfully
- [ ] Can delete a course
- [ ] Table shows allowed branches column
- [ ] Table updates immediately after adding/deleting

---

## 5. Admin Dashboard - Sections Tab
- [ ] Sections table displays all sections
- [ ] Search field filters sections correctly
- [ ] Semester filter shows only "Monsoon" and "Winter" options
- [ ] Year filter defaults to current year (2025)
- [ ] Can add a new section:
  - [ ] Dialog shows "Course" dropdown (not text field)
  - [ ] Dropdown lists all available courses in "CODE - Title" format
  - [ ] Must select a course before submitting
  - [ ] Can select instructor, day/time, room, capacity, semester, year
  - [ ] Validation for required fields (course, day/time, room)
  - [ ] Section is created successfully
- [ ] Table updates immediately after adding
- [ ] Filters work correctly (semester/year)

---

## 6. Admin Dashboard - Maintenance Tab
- [ ] Can toggle maintenance mode ON
- [ ] Can toggle maintenance mode OFF
- [ ] Maintenance banner appears/disappears accordingly
- [ ] When ON, students/instructors see banner and cannot perform write operations
- [ ] When ON, admin can still perform all operations

---

## 7. Student Dashboard - UI Elements
- [ ] Header displays correctly (profile picture, title, logout button)
- [ ] "Signed in as 'X'" text is NOT displayed
- [ ] Logout button is red
- [ ] Dashboard is large and usable (not cramped when not fullscreen)
- [ ] Blue accent color is used appropriately
- [ ] All buttons have smooth, rounded corners
- [ ] Maintenance banner appears when maintenance mode is enabled

---

## 8. Student Dashboard - Course Catalog Tab
- [ ] Catalog table displays available courses
- [ ] Search field filters courses correctly
- [ ] Semester filter shows only "Monsoon" and "Winter"
- [ ] Year filter defaults to current year (2025)
- [ ] Only courses with allowed branches matching student's program are shown
- [ ] Can view course details (code, title, credits, allowed branches)

---

## 9. Student Dashboard - Registrations Tab
- [ ] Shows enrolled sections for the student
- [ ] Search field filters enrollments correctly
- [ ] Semester/year filters work correctly
- [ ] Can register for a new section:
  - [ ] Only sections for courses matching student's program are available
  - [ ] Timetable clash detection works:
    - [ ] If new section conflicts with existing enrollment, registration is blocked
    - [ ] Clear error message is shown
  - [ ] If no clash, registration succeeds
  - [ ] Section appears in registrations table immediately
- [ ] Can drop a section (if functionality exists)
- [ ] Table updates immediately after registration/drop

---

## 10. Student Dashboard - Timetable Tab
- [ ] Displays all enrolled sections in a timetable format
- [ ] Shows course code, day/time, room, instructor
- [ ] Semester/year filters work correctly
- [ ] No overlapping time slots (if clash detection worked)

---

## 11. Student Dashboard - Grades Tab
- [ ] Displays grades for all enrolled courses
- [ ] Shows component-wise scores (Quiz, Midterm, End-Sem, etc.)
- [ ] Shows final grade for each course
- [ ] Shows CGPA calculation (if implemented)
- [ ] Semester/year filters work correctly
- [ ] Search field filters grades correctly

---

## 12. Instructor Dashboard - UI Elements
- [ ] Header displays correctly (profile picture, title, logout button)
- [ ] "Signed in as 'X'" text is NOT displayed
- [ ] Logout button is red
- [ ] Blue accent color is used appropriately
- [ ] All buttons have smooth, rounded corners
- [ ] Maintenance banner appears when maintenance mode is enabled

---

## 13. Instructor Dashboard - Sections Tab
- [ ] Shows sections assigned to the instructor
- [ ] Can select a section to view students
- [ ] Search field filters sections correctly

---

## 14. Instructor Dashboard - Gradebook Tab
- [ ] After selecting a section, students table appears
- [ ] Table columns are dynamic based on course components:
  - [ ] If course has custom components (e.g., Quiz 20%, Midterm 30%, End-Sem 50%), columns match
  - [ ] If course has no custom components, default columns are shown
- [ ] Can enter scores for each component
- [ ] Can save scores (scores persist after saving)
- [ ] Can compute final grades:
  - [ ] Scores are saved automatically before computation
  - [ ] Final grades are calculated using component percentages
  - [ ] Final grades appear in "Final Grade" column
  - [ ] No data disappears after computation
- [ ] Table updates correctly after saving/computing

---

## 15. Branch Eligibility Testing
- [ ] Create a course with `allowed_branches = "CSE,CSD"`
- [ ] Create a section for that course
- [ ] Login as student with program "CSE" - can see and register for section
- [ ] Login as student with program "ECE" - cannot see or register for section
- [ ] Create a course with `allowed_branches = "ALL"`
- [ ] All students can see and register for sections of that course

---

## 16. Timetable Clash Detection
- [ ] Student enrolls in Section A (Mon Wed 10:00-11:30)
- [ ] Student tries to enroll in Section B (Mon Wed 10:00-11:30) - should be blocked
- [ ] Student tries to enroll in Section C (Mon Wed 11:00-12:30) - should be blocked (overlap)
- [ ] Student tries to enroll in Section D (Tue Thu 10:00-11:30) - should succeed (no clash)
- [ ] Clear error message is shown when clash is detected

---

## 17. Course Components Testing
- [ ] Create a course with custom components (e.g., Quiz 25%, Assignment 25%, Midterm 25%, End-Sem 25%)
- [ ] Create a section for that course
- [ ] Instructor can see component columns in gradebook
- [ ] Instructor enters scores for all components
- [ ] Instructor computes final grades
- [ ] Final grade is calculated correctly: (Quiz×0.25) + (Assignment×0.25) + (Midterm×0.25) + (End-Sem×0.25)
- [ ] Student can see component-wise scores and final grade

---

## 18. Maintenance Mode Testing
- [ ] Admin enables maintenance mode
- [ ] Student logs in - sees maintenance banner
- [ ] Student tries to register for a section - operation is blocked with message
- [ ] Student can still view catalog, timetable, grades
- [ ] Instructor logs in - sees maintenance banner
- [ ] Instructor tries to save scores - operation is blocked with message
- [ ] Instructor can still view sections and gradebook
- [ ] Admin can still perform all operations
- [ ] Admin disables maintenance mode
- [ ] Students and instructors can perform operations again

---

## 19. Data Integrity
- [ ] Cannot create duplicate enrollments (same student, same section)
- [ ] Cannot create section with non-existent course code
- [ ] Cannot create student with duplicate roll number
- [ ] Deleting a course deletes associated sections (cascade)
- [ ] Deleting a section removes enrollments (cascade)
- [ ] Deleting a student removes enrollments and grades (cascade)

---

## 20. UI/UX Polish
- [ ] All text is clearly visible (no white-on-white or light-on-light)
- [ ] All buttons are properly sized and clickable
- [ ] Tables are properly formatted with alternating row colors
- [ ] Search fields work smoothly (no lag)
- [ ] Dropdowns are properly populated
- [ ] Error messages are clear and helpful
- [ ] Success messages appear when operations complete
- [ ] Dialogs are properly sized and centered
- [ ] No console errors or warnings

---

## 21. Edge Cases
- [ ] Try to register for section at full capacity - appropriate message
- [ ] Try to compute final grades with missing component scores - handles gracefully
- [ ] Try to add course components that sum to >100% - validation works
- [ ] Try to add course components that sum to <100% - validation works
- [ ] Filter by semester/year with no results - table shows empty state
- [ ] Search with no matches - table shows empty state

---

## Notes
- Default password for all test accounts: `password123`
- Current year for testing: 2025
- Allowed student programs: CSE, CSD, CSSS, CSAM, CSB, CSAI, ECE, EVE
- Semesters: Monsoon, Winter

---

## Test Results Summary
**Date:** _______________
**Tester:** _______________
**Overall Status:** ☐ Pass  ☐ Fail  ☐ Partial

**Critical Issues Found:**
1. 
2. 
3. 

**Minor Issues Found:**
1. 
2. 
3. 

**Additional Notes:**

