-- Reset Test Data Script
-- This script removes all existing students and instructors and creates fresh test data
-- Run this script to start with a clean slate for testing new features
-- Password for all accounts: password123

USE univ_auth;

-- Delete all students and instructors (keep admin)
DELETE FROM users_auth WHERE role IN ('STUDENT', 'INSTRUCTOR');

USE univ_erp;

-- Delete all related data first (due to foreign key constraints)
DELETE FROM grades;
DELETE FROM enrollments;
DELETE FROM sections;
DELETE FROM course_components;
DELETE FROM courses;
DELETE FROM students;
DELETE FROM instructors;

-- Reset auto-increment counters (optional, for cleaner IDs)
ALTER TABLE sections AUTO_INCREMENT = 1;
ALTER TABLE enrollments AUTO_INCREMENT = 1;
ALTER TABLE grades AUTO_INCREMENT = 1;
ALTER TABLE course_components AUTO_INCREMENT = 1;

USE univ_auth;

-- Insert new users with bcrypt hashed passwords
-- Password for all accounts: password123
INSERT INTO users_auth (username, role, password_hash, status) VALUES
-- Admin (keep existing or create new)
('admin1', 'ADMIN', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
-- 5 Students
('student1', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('student2', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('student3', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('student4', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('student5', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
-- 2 Instructors
('instructor1', 'INSTRUCTOR', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('instructor2', 'INSTRUCTOR', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE')
ON DUPLICATE KEY UPDATE username=username;

USE univ_erp;

-- Insert 5 student profiles with different programs
INSERT INTO students (user_id, roll_no, program, year) VALUES
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1'), '2025CSE001', 'CSE', 2025),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student2'), '2025CSD001', 'CSD', 2025),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student3'), '2025ECE001', 'ECE', 2025),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student4'), '2025CSAM001', 'CSAM', 2025),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student5'), '2025CSAI001', 'CSAI', 2025);

-- Insert 2 instructor profiles
INSERT INTO instructors (user_id, department) VALUES
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Computer Science'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor2'), 'Electrical Engineering');

-- Insert courses with different allowed branches for testing
INSERT INTO courses (code, title, credits, allowed_branches) VALUES
-- Courses open to all branches
('CS101', 'Introduction to Programming', 3, 'ALL'),
('MATH101', 'Calculus I', 4, 'ALL'),
('PHYS101', 'Physics I', 4, 'ALL'),
-- Courses restricted to specific branches
('CS201', 'Data Structures', 4, 'CSE,CSD,CSAM,CSB,CSAI'),
('CS301', 'Database Systems', 3, 'CSE,CSD,CSAM,CSB,CSAI'),
('EE101', 'Circuit Analysis', 3, 'ECE,EVE'),
('EE201', 'Digital Electronics', 4, 'ECE,EVE'),
-- More courses for variety
('CS401', 'Software Engineering', 4, 'CSE,CSD,CSAM,CSB,CSAI'),
('MATH201', 'Linear Algebra', 3, 'ALL'),
('CS302', 'Operating Systems', 3, 'CSE,CSD,CSAM,CSB,CSAI')
ON DUPLICATE KEY UPDATE code=code;

-- Insert course components for courses (testing dynamic components)
-- CS101: Standard components
INSERT INTO course_components (course_code, component_name, percentage) VALUES
('CS101', 'Quiz', 20.00),
('CS101', 'Midterm', 30.00),
('CS101', 'End-Sem', 50.00);

-- CS201: Custom components
INSERT INTO course_components (course_code, component_name, percentage) VALUES
('CS201', 'Assignment', 25.00),
('CS201', 'Quiz', 20.00),
('CS201', 'Midterm', 25.00),
('CS201', 'End-Sem', 30.00);

-- CS301: Another custom set
INSERT INTO course_components (course_code, component_name, percentage) VALUES
('CS301', 'Lab', 30.00),
('CS301', 'Midterm', 30.00),
('CS301', 'End-Sem', 40.00);

-- EE101: Standard components
INSERT INTO course_components (course_code, component_name, percentage) VALUES
('EE101', 'Quiz', 20.00),
('EE101', 'Midterm', 30.00),
('EE101', 'End-Sem', 50.00);

-- Insert sections for current year (2025) - Monsoon semester
INSERT INTO sections (course_code, instructor_id, day_time, room, capacity, semester, year) VALUES
-- CS101 sections (instructor1)
('CS101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Mon Wed 10:00-11:30', 'CS-101', 30, 'Monsoon', 2025),
('CS101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Tue Thu 14:00-15:30', 'CS-102', 30, 'Monsoon', 2025),
-- CS201 sections (instructor1)
('CS201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Tue Thu 10:00-11:30', 'CS-201', 25, 'Monsoon', 2025),
('CS201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Mon Wed Fri 09:00-10:00', 'CS-202', 25, 'Monsoon', 2025),
-- CS301 sections (instructor1)
('CS301', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Mon Wed 14:00-15:30', 'CS-301', 40, 'Monsoon', 2025),
-- EE101 sections (instructor2)
('EE101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor2'), 'Mon Wed 09:00-10:30', 'EE-101', 35, 'Monsoon', 2025),
('EE101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor2'), 'Tue Thu 13:00-14:30', 'EE-102', 35, 'Monsoon', 2025),
-- EE201 sections (instructor2)
('EE201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor2'), 'Tue Thu 15:00-16:30', 'EE-201', 30, 'Monsoon', 2025),
-- MATH101 sections (unassigned)
('MATH101', NULL, 'Mon Wed Fri 08:00-09:00', 'MATH-101', 50, 'Monsoon', 2025),
-- PHYS101 sections (unassigned)
('PHYS101', NULL, 'Mon Wed 13:00-14:30', 'PHYS-101', 45, 'Monsoon', 2025),
-- CS401 sections (instructor1)
('CS401', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Mon Wed 16:00-17:30', 'CS-401', 20, 'Monsoon', 2025),
-- CS302 sections (instructor1) - for clash testing
('CS302', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'instructor1'), 'Mon Wed 10:00-11:30', 'CS-302', 35, 'Monsoon', 2025)
ON DUPLICATE KEY UPDATE course_code=course_code;

-- Insert some initial enrollments for testing
-- student1 (CSE) enrolls in CS101, CS201, MATH101
INSERT INTO enrollments (student_id, section_id, status) VALUES
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1'), 
 (SELECT id FROM sections WHERE course_code = 'CS101' AND day_time = 'Mon Wed 10:00-11:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1'),
 (SELECT id FROM sections WHERE course_code = 'CS201' AND day_time = 'Tue Thu 10:00-11:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1'),
 (SELECT id FROM sections WHERE course_code = 'MATH101' AND day_time = 'Mon Wed Fri 08:00-09:00' LIMIT 1), 'ENROLLED'),
-- student2 (CSD) enrolls in CS101, CS201
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student2'),
 (SELECT id FROM sections WHERE course_code = 'CS101' AND day_time = 'Tue Thu 14:00-15:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student2'),
 (SELECT id FROM sections WHERE course_code = 'CS201' AND day_time = 'Mon Wed Fri 09:00-10:00' LIMIT 1), 'ENROLLED'),
-- student3 (ECE) enrolls in EE101, EE201
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student3'),
 (SELECT id FROM sections WHERE course_code = 'EE101' AND day_time = 'Mon Wed 09:00-10:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'student3'),
 (SELECT id FROM sections WHERE course_code = 'EE201' AND day_time = 'Tue Thu 15:00-16:30' LIMIT 1), 'ENROLLED');

-- Insert some sample grades for testing gradebook functionality
-- Grades for student1's CS101 enrollment
INSERT INTO grades (enrollment_id, component, score, final_grade) 
SELECT e.id, 'Quiz', 85.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'Midterm', 78.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'End-Sem', 82.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

-- Grades for student1's CS201 enrollment (with custom components)
INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'Assignment', 90.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'Quiz', 88.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'Midterm', 85.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'End-Sem', 87.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'student1')
LIMIT 1;

-- Ensure settings exist
INSERT INTO settings (key_name, value) VALUES
('maintenance_mode', 'false'),
('drop_deadline', '2025-12-15')
ON DUPLICATE KEY UPDATE value=value;

-- Display summary
SELECT 'Test data reset complete!' AS Status;
SELECT COUNT(*) AS 'Total Users' FROM univ_auth.users_auth;
SELECT COUNT(*) AS 'Total Students' FROM univ_erp.students;
SELECT COUNT(*) AS 'Total Instructors' FROM univ_erp.instructors;
SELECT COUNT(*) AS 'Total Courses' FROM univ_erp.courses;
SELECT COUNT(*) AS 'Total Sections' FROM univ_erp.sections;
SELECT COUNT(*) AS 'Total Enrollments' FROM univ_erp.enrollments;

