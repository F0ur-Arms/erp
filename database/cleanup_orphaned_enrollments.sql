-- Clean up orphaned enrollments
-- This removes enrollments for students that don't exist, are inactive, or are not students
USE univ_erp;

-- Delete enrollments for students that don't exist in students table or auth table
DELETE e FROM enrollments e
LEFT JOIN students st ON e.student_id = st.user_id
LEFT JOIN univ_auth.users_auth ua ON st.user_id = ua.user_id
WHERE st.user_id IS NULL 
   OR ua.user_id IS NULL 
   OR ua.status != 'ACTIVE' 
   OR ua.role != 'STUDENT';

-- Also delete grades for orphaned enrollments
DELETE g FROM grades g
LEFT JOIN enrollments e ON g.enrollment_id = e.id
WHERE e.id IS NULL;

-- Show summary
SELECT 'Cleanup complete!' AS Status;
SELECT COUNT(*) AS 'Remaining Enrollments' FROM enrollments;
SELECT COUNT(*) AS 'Remaining Grades' FROM grades;

