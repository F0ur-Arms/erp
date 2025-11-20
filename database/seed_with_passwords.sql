-- Enhanced Seed Data with Comprehensive Test Data
-- Run this AFTER creating the databases
-- Password for all accounts: password123

USE univ_auth;

-- Insert users with bcrypt hashed passwords
-- Password for all accounts: password123
INSERT INTO users_auth (username, role, password_hash, status) VALUES
('admin1', 'ADMIN', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('inst1', 'INSTRUCTOR', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('inst2', 'INSTRUCTOR', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('inst3', 'INSTRUCTOR', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('stu1', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('stu2', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('stu3', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE'),
('stu4', 'STUDENT', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'ACTIVE')
ON DUPLICATE KEY UPDATE username=username;

USE univ_erp;

-- Insert student profiles
INSERT INTO students (user_id, roll_no, program, year) VALUES
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1'), 'STU001', 'Computer Science', 2),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2'), 'STU002', 'Electrical Engineering', 1),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu3'), 'STU003', 'Mechanical Engineering', 3),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu4'), 'STU004', 'Computer Science', 1)
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Insert instructor profiles
INSERT INTO instructors (user_id, department) VALUES
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Computer Science'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst2'), 'Electrical Engineering'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst3'), 'Mathematics')
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Insert comprehensive courses
INSERT INTO courses (code, title, credits, allowed_branches) VALUES
('CS101', 'Introduction to Programming', 3, 'ALL'),
('CS201', 'Data Structures', 4, 'ALL'),
('CS301', 'Database Systems', 3, 'ALL'),
('CS302', 'Operating Systems', 3, 'ALL'),
('CS401', 'Software Engineering', 4, 'ALL'),
('EE101', 'Circuit Analysis', 3, 'ECE,EVE'),
('EE201', 'Digital Electronics', 4, 'ECE,EVE'),
('MATH101', 'Calculus I', 4, 'ALL'),
('MATH201', 'Linear Algebra', 3, 'ALL'),
('PHYS101', 'Physics I', 4, 'ALL'),
('CHEM101', 'Chemistry I', 3, 'ALL')
ON DUPLICATE KEY UPDATE code=code;

-- Insert sections with varied schedules for timetable testing
INSERT INTO sections (course_code, instructor_id, day_time, room, capacity, semester, year) VALUES
-- Computer Science courses (inst1)
('CS101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Mon Wed 10:00-11:30', 'CS-101', 30, 'FALL', 2024),
('CS101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Tue Thu 14:00-15:30', 'CS-102', 30, 'FALL', 2024),
('CS201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Tue Thu 10:00-11:30', 'CS-201', 25, 'FALL', 2024),
('CS201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Mon Wed Fri 09:00-10:00', 'CS-202', 25, 'FALL', 2024),
('CS301', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Mon Wed 14:00-15:30', 'CS-301', 40, 'FALL', 2024),
('CS302', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Tue Thu 11:00-12:30', 'CS-302', 35, 'FALL', 2024),
('CS401', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst1'), 'Mon Wed 16:00-17:30', 'CS-401', 20, 'FALL', 2024),
-- Electrical Engineering courses (inst2)
('EE101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst2'), 'Mon Wed 09:00-10:30', 'EE-101', 35, 'FALL', 2024),
('EE101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst2'), 'Tue Thu 13:00-14:30', 'EE-102', 35, 'FALL', 2024),
('EE201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst2'), 'Tue Thu 15:00-16:30', 'EE-201', 30, 'FALL', 2024),
-- Mathematics courses (inst3)
('MATH101', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst3'), 'Mon Wed Fri 08:00-09:00', 'MATH-101', 50, 'FALL', 2024),
('MATH201', (SELECT user_id FROM univ_auth.users_auth WHERE username = 'inst3'), 'Tue Thu 10:00-11:30', 'MATH-201', 40, 'FALL', 2024),
-- Other courses (unassigned)
('PHYS101', NULL, 'Mon Wed 13:00-14:30', 'PHYS-101', 45, 'FALL', 2024),
('CHEM101', NULL, 'Tue Thu 09:00-10:30', 'CHEM-101', 40, 'FALL', 2024)
ON DUPLICATE KEY UPDATE course_code=course_code;

-- Insert enrollments for stu1 (Computer Science student with full timetable)
INSERT INTO enrollments (student_id, section_id, status) VALUES
-- stu1 enrollments
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1'), 
 (SELECT id FROM sections WHERE course_code = 'CS101' AND day_time = 'Mon Wed 10:00-11:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1'),
 (SELECT id FROM sections WHERE course_code = 'CS201' AND day_time = 'Tue Thu 10:00-11:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1'),
 (SELECT id FROM sections WHERE course_code = 'CS301' AND day_time = 'Mon Wed 14:00-15:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1'),
 (SELECT id FROM sections WHERE course_code = 'MATH101' AND day_time = 'Mon Wed Fri 08:00-09:00' LIMIT 1), 'ENROLLED'),
-- stu2 enrollments (Electrical Engineering student)
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2'),
 (SELECT id FROM sections WHERE course_code = 'EE101' AND day_time = 'Mon Wed 09:00-10:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2'),
 (SELECT id FROM sections WHERE course_code = 'EE201' AND day_time = 'Tue Thu 15:00-16:30' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2'),
 (SELECT id FROM sections WHERE course_code = 'MATH101' AND day_time = 'Mon Wed Fri 08:00-09:00' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2'),
 (SELECT id FROM sections WHERE course_code = 'PHYS101' AND day_time = 'Mon Wed 13:00-14:30' LIMIT 1), 'ENROLLED'),
-- stu3 enrollments
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu3'),
 (SELECT id FROM sections WHERE course_code = 'CS201' AND day_time = 'Mon Wed Fri 09:00-10:00' LIMIT 1), 'ENROLLED'),
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu3'),
 (SELECT id FROM sections WHERE course_code = 'CS302' AND day_time = 'Tue Thu 11:00-12:30' LIMIT 1), 'ENROLLED'),
-- stu4 enrollments
((SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu4'),
 (SELECT id FROM sections WHERE course_code = 'CS101' AND day_time = 'Tue Thu 14:00-15:30' LIMIT 1), 'ENROLLED')
ON DUPLICATE KEY UPDATE status=status;

-- Insert grades for stu1's enrollments (CS101, CS201, CS301, MATH101)
INSERT INTO grades (enrollment_id, component, score, final_grade) 
SELECT e.id, 'QUIZ', 85.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'MIDTERM', 78.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'END_SEM', 82.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

-- Update final grade for CS101 (85*0.2 + 78*0.3 + 82*0.5 = 80.4)
UPDATE grades SET final_grade = 80.4 
WHERE enrollment_id IN (
    SELECT e.id FROM enrollments e
    JOIN sections s ON e.section_id = s.id
    WHERE s.course_code = 'CS101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
) AND component = 'END_SEM';

-- Grades for CS201 (stu1)
INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'QUIZ', 88.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'MIDTERM', 90.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'END_SEM', 85.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

UPDATE grades SET final_grade = 87.1 
WHERE enrollment_id IN (
    SELECT e.id FROM enrollments e
    JOIN sections s ON e.section_id = s.id
    WHERE s.course_code = 'CS201' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
) AND component = 'END_SEM';

-- Grades for MATH101 (stu1)
INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'QUIZ', 75.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'MATH101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'MIDTERM', 80.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'MATH101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu1')
ON DUPLICATE KEY UPDATE score=VALUES(score);

-- Grades for stu2's enrollments
INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'QUIZ', 70.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'EE101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2')
ON DUPLICATE KEY UPDATE score=VALUES(score);

INSERT INTO grades (enrollment_id, component, score, final_grade)
SELECT e.id, 'MIDTERM', 75.0, NULL 
FROM enrollments e
JOIN sections s ON e.section_id = s.id
WHERE s.course_code = 'EE101' AND e.student_id = (SELECT user_id FROM univ_auth.users_auth WHERE username = 'stu2')
ON DUPLICATE KEY UPDATE score=VALUES(score);

-- Insert default settings
INSERT INTO settings (key_name, value) VALUES
('maintenance_mode', 'false'),
('drop_deadline', '2024-12-15')
ON DUPLICATE KEY UPDATE value=value;
