package edu.univ.erp.data;

import edu.univ.erp.config.DatabaseConfig;
import edu.univ.erp.domain.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// erp db access
public class ErpDAO {

    // student ops
    public static Student getStudent(int userId) throws SQLException {
        String sql = "SELECT user_id, roll_no, program, year FROM students WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Student(rs.getInt("user_id"), rs.getString("roll_no"),
                    rs.getString("program"), rs.getInt("year"));
            }
            return null;
        }
    }

    public static void createStudent(int userId, String rollNo, String program, int year) throws SQLException {
        String sql = "INSERT INTO students (user_id, roll_no, program, year) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, rollNo);
            stmt.setString(3, program);
            stmt.setInt(4, year);
            stmt.executeUpdate();
        }
    }

    private static List<String> parseBranches(String raw) {
        if (raw == null || raw.isBlank() || raw.equalsIgnoreCase("ALL")) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(String::toUpperCase)
            .distinct()
            .collect(Collectors.toList());
    }

    private static String branchesToString(List<String> branches) {
        if (branches == null || branches.isEmpty()) {
            return "ALL";
        }
        List<String> cleaned = branches.stream()
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(String::toUpperCase)
            .distinct()
            .collect(Collectors.toList());
        if (cleaned.isEmpty() || cleaned.contains("ALL")) {
            return "ALL";
        }
        return String.join(",", cleaned);
    }

    public static Integer getLatestSectionYear() {
        String sql = "SELECT MAX(year) AS max_year FROM sections";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int year = rs.getInt("max_year");
                return rs.wasNull() ? null : year;
            }
        } catch (SQLException ignored) {
        }
        return null;
    }

    // instructor ops
    public static Instructor getInstructor(int userId) throws SQLException {
        String sql = "SELECT user_id, department FROM instructors WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Instructor(rs.getInt("user_id"), rs.getString("department"));
            }
            return null;
        }
    }

    public static void createInstructor(int userId, String department) throws SQLException {
        String sql = "INSERT INTO instructors (user_id, department) VALUES (?, ?)";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, department);
            stmt.executeUpdate();
        }
    }

    // update student
    public static void updateStudent(int userId, String rollNo, String program, int year) throws SQLException {
        String sql = "UPDATE students SET roll_no = ?, program = ?, year = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, rollNo);
            stmt.setString(2, program);
            stmt.setInt(3, year);
            stmt.setInt(4, userId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Student profile not found");
            }
        }
    }

    // update instructor
    public static void updateInstructor(int userId, String department) throws SQLException {
        String sql = "UPDATE instructors SET department = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, department);
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Instructor profile not found");
            }
        }
    }

    // get all instructors
    public static List<Object[]> getAllInstructorsWithUsernames() throws SQLException {
        List<Object[]> instructors = new ArrayList<>();
        String sql = "SELECT i.user_id, u.username, i.department " +
                     "FROM instructors i " +
                     "JOIN univ_auth.users_auth u ON i.user_id = u.user_id " +
                     "ORDER BY u.username";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                instructors.add(new Object[]{
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("department")
                });
            }
        }
        return instructors;
    }

    // course ops
    public static List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT code, title, credits, allowed_branches FROM courses ORDER BY code";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(new Course(
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getInt("credits"),
                    parseBranches(rs.getString("allowed_branches"))
                ));
            }
        }
        return courses;
    }

    public static Course getCourse(String code) throws SQLException {
        String sql = "SELECT code, title, credits, allowed_branches FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Course(
                    rs.getString("code"),
                    rs.getString("title"),
                    rs.getInt("credits"),
                    parseBranches(rs.getString("allowed_branches"))
                );
            }
            return null;
        }
    }

    public static void createCourse(String code, String title, int credits, List<String> allowedBranches, Map<String, Double> components) throws SQLException {
        Connection conn = DatabaseConfig.getErpConnection();
        try {
            conn.setAutoCommit(false);
            
            // Insert course
            String sql = "INSERT INTO courses (code, title, credits, allowed_branches) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, code);
                stmt.setString(2, title);
                stmt.setInt(3, credits);
                stmt.setString(4, branchesToString(allowedBranches));
                stmt.executeUpdate();
            }
            
            // insert components
            if (components != null && !components.isEmpty()) {
                String compSql = "INSERT INTO course_components (course_code, component_name, percentage) VALUES (?, ?, ?)";
                try (PreparedStatement compStmt = conn.prepareStatement(compSql)) {
                    for (Map.Entry<String, Double> entry : components.entrySet()) {
                        compStmt.setString(1, code);
                        compStmt.setString(2, entry.getKey());
                        compStmt.setDouble(3, entry.getValue());
                        compStmt.addBatch();
                    }
                    compStmt.executeBatch();
                }
            }
            
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
    
    public static Map<String, Double> getCourseComponents(String courseCode) throws SQLException {
        Map<String, Double> components = new LinkedHashMap<>();
        String sql = "SELECT component_name, percentage FROM course_components WHERE course_code = ? ORDER BY id";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, courseCode);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                components.put(rs.getString("component_name"), rs.getDouble("percentage"));
            }
        }
        return components;
    }
    
    public static String getCourseCodeFromEnrollment(int enrollmentId) throws SQLException {
        String sql = "SELECT s.course_code FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.id " +
                     "WHERE e.id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("course_code");
            }
        }
        return null;
    }

    public static void deleteCourse(String code) throws SQLException {
        String sql = "DELETE FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.executeUpdate();
        }
    }

    // section ops
    public static List<SectionInfo> getSectionsWithDetails(String semester, int year) throws SQLException {
        List<SectionInfo> sections = new ArrayList<>();
        String sql = "SELECT s.id, s.course_code, c.title, c.credits, c.allowed_branches, s.instructor_id, " +
                     "CONCAT(i.user_id, ' - ', i.department) as instructor_name, " +
                     "s.day_time, s.room, s.capacity, " +
                     "(s.capacity - COUNT(e.id)) as available_seats, " +
                     "s.semester, s.year " +
                     "FROM sections s " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "LEFT JOIN instructors i ON s.instructor_id = i.user_id " +
                     "LEFT JOIN enrollments e ON s.id = e.section_id AND e.status = 'ENROLLED' " +
                     "WHERE s.semester = ? AND s.year = ? " +
                     "GROUP BY s.id, s.course_code, c.title, c.credits, c.allowed_branches, s.instructor_id, " +
                     "instructor_name, s.day_time, s.room, s.capacity, s.semester, s.year";
        
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, semester);
            stmt.setInt(2, year);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                SectionInfo info = new SectionInfo();
                info.setSectionId(rs.getInt("id"));
                info.setCourseCode(rs.getString("course_code"));
                info.setCourseTitle(rs.getString("title"));
                info.setCredits(rs.getInt("credits"));
                info.setAllowedBranches(parseBranches(rs.getString("allowed_branches")));
                info.setInstructorId(rs.getObject("instructor_id") != null ? rs.getInt("instructor_id") : null);
                info.setInstructorName(rs.getString("instructor_name"));
                info.setDayTime(rs.getString("day_time"));
                info.setRoom(rs.getString("room"));
                info.setCapacity(rs.getInt("capacity"));
                info.setAvailableSeats(rs.getInt("available_seats"));
                info.setSemester(rs.getString("semester"));
                info.setYear(rs.getInt("year"));
                sections.add(info);
            }
        }
        return sections;
    }

    public static Section getSection(int sectionId) throws SQLException {
        String sql = "SELECT id, course_code, instructor_id, day_time, room, capacity, semester, year " +
                     "FROM sections WHERE id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Section(rs.getInt("id"), rs.getString("course_code"),
                    rs.getObject("instructor_id") != null ? rs.getInt("instructor_id") : null,
                    rs.getString("day_time"), rs.getString("room"), rs.getInt("capacity"),
                    rs.getString("semester"), rs.getInt("year"));
            }
            return null;
        }
    }

    public static List<Section> getInstructorSections(int instructorId, String semester, int year) throws SQLException {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT id, course_code, instructor_id, day_time, room, capacity, semester, year " +
                     "FROM sections WHERE instructor_id = ? AND semester = ? AND year = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            stmt.setString(2, semester);
            stmt.setInt(3, year);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                sections.add(new Section(rs.getInt("id"), rs.getString("course_code"),
                    rs.getObject("instructor_id") != null ? rs.getInt("instructor_id") : null,
                    rs.getString("day_time"), rs.getString("room"), rs.getInt("capacity"),
                    rs.getString("semester"), rs.getInt("year")));
            }
        }
        return sections;
    }

    public static int createSection(String courseCode, Integer instructorId, String dayTime,
                                    String room, int capacity, String semester, int year) throws SQLException {
        String sql = "INSERT INTO sections (course_code, instructor_id, day_time, room, capacity, semester, year) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, courseCode);
            if (instructorId != null) {
                stmt.setInt(2, instructorId);
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setString(3, dayTime);
            stmt.setString(4, room);
            stmt.setInt(5, capacity);
            stmt.setString(6, semester);
            stmt.setInt(7, year);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new SQLException("Failed to get section id");
        }
    }

    public static void assignInstructorToSection(int sectionId, Integer instructorId) throws SQLException {
        String sql = "UPDATE sections SET instructor_id = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (instructorId != null) {
                stmt.setInt(1, instructorId);
            } else {
                stmt.setNull(1, Types.INTEGER);
            }
            stmt.setInt(2, sectionId);
            stmt.executeUpdate();
        }
    }

    // enrollment ops
    public static int getEnrolledCount(int sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM enrollments WHERE section_id = ? AND status = 'ENROLLED'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
            return 0;
        }
    }

    public static boolean isEnrolled(int studentId, int sectionId) throws SQLException {
        String sql = "SELECT id FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'ENROLLED'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public static int enrollStudent(int studentId, int sectionId) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, section_id, status) VALUES (?, ?, 'ENROLLED')";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new SQLException("Failed to get enrollment id");
        }
    }

    public static void dropEnrollment(int studentId, int sectionId) throws SQLException {
        String sql = "UPDATE enrollments SET status = 'DROPPED' WHERE student_id = ? AND section_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            stmt.executeUpdate();
        }
    }

    public static boolean hasDroppedEnrollment(int studentId, int sectionId) throws SQLException {
        String sql = "SELECT id FROM enrollments WHERE student_id = ? AND section_id = ? AND status = 'DROPPED'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public static void reEnrollStudent(int studentId, int sectionId) throws SQLException {
        String sql = "UPDATE enrollments SET status = 'ENROLLED' WHERE student_id = ? AND section_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setInt(2, sectionId);
            stmt.executeUpdate();
        }
    }

    public static List<EnrollmentInfo> getStudentEnrollments(int studentId, String semester, int year) throws SQLException {
        List<EnrollmentInfo> enrollments = new ArrayList<>();
        String sql = "SELECT e.id, e.section_id, s.course_code, c.title, c.credits, " +
                     "s.day_time, s.room, e.status, s.semester, s.year " +
                     "FROM enrollments e " +
                     "JOIN sections s ON e.section_id = s.id " +
                     "JOIN courses c ON s.course_code = c.code " +
                     "WHERE e.student_id = ? AND s.semester = ? AND s.year = ? " +
                     "ORDER BY s.course_code";
        
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, semester);
            stmt.setInt(3, year);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                EnrollmentInfo info = new EnrollmentInfo();
                info.setEnrollmentId(rs.getInt("id"));
                info.setSectionId(rs.getInt("section_id"));
                info.setCourseCode(rs.getString("course_code"));
                info.setCourseTitle(rs.getString("title"));
                info.setCredits(rs.getInt("credits"));
                info.setDayTime(rs.getString("day_time"));
                info.setRoom(rs.getString("room"));
                info.setStatus(rs.getString("status"));
                enrollments.add(info);
            }
        }
        return enrollments;
    }

    public static List<EnrollmentInfo> getSectionEnrollments(int sectionId) throws SQLException {
        List<EnrollmentInfo> enrollments = new ArrayList<>();
        // get enrollments if valid
        String sql = "SELECT e.id, e.student_id, st.roll_no, st.program, st.year, " +
                     "s.course_code, c.title, e.status, s.day_time, s.room " +
                     "FROM enrollments e " +
                     "INNER JOIN sections s ON e.section_id = s.id " +
                     "INNER JOIN courses c ON s.course_code = c.code " +
                     "INNER JOIN students st ON e.student_id = st.user_id " +
                     "INNER JOIN univ_auth.users_auth ua ON st.user_id = ua.user_id " +
                     "WHERE e.section_id = ? AND e.status = 'ENROLLED' " +
                     "AND s.id IS NOT NULL AND c.code IS NOT NULL " +
                     "AND ua.status = 'ACTIVE' AND ua.role = 'STUDENT' " +
                     "ORDER BY st.roll_no";
        
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                EnrollmentInfo info = new EnrollmentInfo();
                info.setEnrollmentId(rs.getInt("id"));
                info.setStudentId(rs.getInt("student_id"));
                info.setRollNo(rs.getString("roll_no"));
                info.setProgram(rs.getString("program"));
                info.setStudentYear(rs.getInt("year"));
                info.setCourseCode(rs.getString("course_code"));
                info.setCourseTitle(rs.getString("title"));
                info.setStatus(rs.getString("status"));
                info.setDayTime(rs.getString("day_time"));
                info.setRoom(rs.getString("room"));
                enrollments.add(info);
            }
        }
        return enrollments;
    }
    
    // cleanup orphaned enrollments
    public static int cleanupOrphanedEnrollments() throws SQLException {
        String sql = "DELETE e FROM enrollments e " +
                     "LEFT JOIN students st ON e.student_id = st.user_id " +
                     "LEFT JOIN univ_auth.users_auth ua ON st.user_id = ua.user_id " +
                     "WHERE st.user_id IS NULL OR ua.user_id IS NULL OR ua.status != 'ACTIVE' OR ua.role != 'STUDENT'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement()) {
            return stmt.executeUpdate(sql);
        }
    }
    
    // check if section valid
    public static boolean sectionExists(int sectionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sections s " +
                     "INNER JOIN courses c ON s.course_code = c.code " +
                     "WHERE s.id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    // grade ops
    public static List<Grade> getEnrollmentGrades(int enrollmentId) throws SQLException {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT id, enrollment_id, component, score, final_grade FROM grades WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                grades.add(new Grade(rs.getInt("id"), rs.getInt("enrollment_id"),
                    rs.getString("component"), rs.getObject("score") != null ? rs.getDouble("score") : null,
                    rs.getObject("final_grade") != null ? rs.getDouble("final_grade") : null));
            }
        }
        return grades;
    }

    public static void saveGrade(int enrollmentId, String component, Double score) throws SQLException {
        String sql = "INSERT INTO grades (enrollment_id, component, score) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE score = ?";
        String checkSql = "SELECT id FROM grades WHERE enrollment_id = ? AND component = ?";
        
        try (Connection conn = DatabaseConfig.getErpConnection()) {
            // check if exists
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, enrollmentId);
            checkStmt.setString(2, component);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                // update
                String updateSql = "UPDATE grades SET score = ? WHERE enrollment_id = ? AND component = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setDouble(1, score);
                updateStmt.setInt(2, enrollmentId);
                updateStmt.setString(3, component);
                updateStmt.executeUpdate();
            } else {
                // insert
                PreparedStatement insertStmt = conn.prepareStatement(sql);
                insertStmt.setInt(1, enrollmentId);
                insertStmt.setString(2, component);
                insertStmt.setDouble(3, score);
                insertStmt.setDouble(4, score);
                insertStmt.executeUpdate();
            }
        }
    }

    public static void updateFinalGrade(int enrollmentId, Double finalGrade) throws SQLException {
        String sql = "UPDATE grades SET final_grade = ? WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, finalGrade);
            stmt.setInt(2, enrollmentId);
            stmt.executeUpdate();
        }
    }

    public static List<GradeInfo> getStudentGrades(int studentId) throws SQLException {
        List<GradeInfo> grades = new ArrayList<>();
        String sql = "SELECT g.id, e.id as enrollment_id, sec.course_code, c.title, c.credits, " +
                     "g.component, g.score, g.final_grade, sec.semester, sec.year " +
                     "FROM grades g " +
                     "JOIN enrollments e ON g.enrollment_id = e.id " +
                     "JOIN sections sec ON e.section_id = sec.id " +
                     "JOIN courses c ON sec.course_code = c.code " +
                     "WHERE e.student_id = ? AND e.status = 'ENROLLED' " +
                     "ORDER BY sec.year DESC, sec.semester, sec.course_code";
        
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                GradeInfo info = new GradeInfo();
                info.setEnrollmentId(rs.getInt("enrollment_id"));
                info.setCourseCode(rs.getString("course_code"));
                info.setCourseTitle(rs.getString("title"));
                info.setCredits(rs.getInt("credits"));
                info.setComponent(rs.getString("component"));
                info.setScore(rs.getObject("score") != null ? rs.getDouble("score") : null);
                info.setFinalGrade(rs.getObject("final_grade") != null ? rs.getDouble("final_grade") : null);
                info.setSemester(rs.getString("semester"));
                info.setYear(rs.getInt("year"));
                grades.add(info);
            }
        }
        return grades;
    }

    // settings ops
    public static boolean isMaintenanceMode() throws SQLException {
        String sql = "SELECT value FROM settings WHERE key_name = 'maintenance_mode'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return "true".equalsIgnoreCase(rs.getString("value"));
            }
            return false;
        }
    }

    public static void setMaintenanceMode(boolean enabled) throws SQLException {
        String sql = "INSERT INTO settings (key_name, value) VALUES ('maintenance_mode', ?) " +
                     "ON DUPLICATE KEY UPDATE value = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            String value = enabled ? "true" : "false";
            stmt.setString(1, value);
            stmt.setString(2, value);
            stmt.executeUpdate();
        }
    }

    public static String getDropDeadline() throws SQLException {
        String sql = "SELECT value FROM settings WHERE key_name = 'drop_deadline'";
        try (Connection conn = DatabaseConfig.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getString("value");
            }
            return null;
        }
    }

    public static void setDropDeadline(String deadline) throws SQLException {
        String sql = "INSERT INTO settings (key_name, value) VALUES ('drop_deadline', ?) " +
                     "ON DUPLICATE KEY UPDATE value = ?";
        try (Connection conn = DatabaseConfig.getErpConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, deadline);
            stmt.setString(2, deadline);
            stmt.executeUpdate();
        }
    }

    // helper classes
    public static class SectionInfo {
        private int sectionId;
        private String courseCode;
        private String courseTitle;
        private int credits;
        private List<String> allowedBranches = new ArrayList<>();
        private Integer instructorId;
        private String instructorName;
        private String dayTime;
        private String room;
        private int capacity;
        private int availableSeats;
        private String semester;
        private int year;

        // getters/setters
        public int getSectionId() { return sectionId; }
        public void setSectionId(int sectionId) { this.sectionId = sectionId; }
        public String getCourseCode() { return courseCode; }
        public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
        public int getCredits() { return credits; }
        public void setCredits(int credits) { this.credits = credits; }
        public List<String> getAllowedBranches() { return Collections.unmodifiableList(allowedBranches); }
        public void setAllowedBranches(List<String> branches) {
            this.allowedBranches = new ArrayList<>();
            if (branches != null) {
                this.allowedBranches.addAll(branches);
            }
        }
        public Integer getInstructorId() { return instructorId; }
        public void setInstructorId(Integer instructorId) { this.instructorId = instructorId; }
        public String getInstructorName() { return instructorName; }
        public void setInstructorName(String instructorName) { this.instructorName = instructorName; }
        public String getDayTime() { return dayTime; }
        public void setDayTime(String dayTime) { this.dayTime = dayTime; }
        public String getRoom() { return room; }
        public void setRoom(String room) { this.room = room; }
        public int getCapacity() { return capacity; }
        public void setCapacity(int capacity) { this.capacity = capacity; }
        public int getAvailableSeats() { return availableSeats; }
        public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
        public String getSemester() { return semester; }
        public void setSemester(String semester) { this.semester = semester; }
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }

        public boolean isProgramAllowed(String program) {
            if (allowedBranches.isEmpty()) {
                return true;
            }
            if (program == null || program.isBlank()) {
                return false;
            }
            return allowedBranches.stream()
                .anyMatch(branch -> branch.equalsIgnoreCase(program));
        }

        public String allowedBranchesLabel() {
            if (allowedBranches.isEmpty()) {
                return "ALL";
            }
            return String.join(", ", allowedBranches);
        }
    }

    public static class EnrollmentInfo {
        private int enrollmentId;
        private int sectionId;
        private int studentId;
        private String rollNo;
        private String program;
        private int studentYear;
        private String courseCode;
        private String courseTitle;
        private int credits;
        private String dayTime;
        private String room;
        private String status;

        // getters/setters
        public int getEnrollmentId() { return enrollmentId; }
        public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }
        public int getSectionId() { return sectionId; }
        public void setSectionId(int sectionId) { this.sectionId = sectionId; }
        public int getStudentId() { return studentId; }
        public void setStudentId(int studentId) { this.studentId = studentId; }
        public String getRollNo() { return rollNo; }
        public void setRollNo(String rollNo) { this.rollNo = rollNo; }
        public String getProgram() { return program; }
        public void setProgram(String program) { this.program = program; }
        public int getStudentYear() { return studentYear; }
        public void setStudentYear(int studentYear) { this.studentYear = studentYear; }
        public String getCourseCode() { return courseCode; }
        public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
        public int getCredits() { return credits; }
        public void setCredits(int credits) { this.credits = credits; }
        public String getDayTime() { return dayTime; }
        public void setDayTime(String dayTime) { this.dayTime = dayTime; }
        public String getRoom() { return room; }
        public void setRoom(String room) { this.room = room; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }

    public static class GradeInfo {
        private int enrollmentId;
        private String courseCode;
        private String courseTitle;
        private int credits;
        private String component;
        private Double score;
        private Double finalGrade;
        private String semester;
        private int year;

        // getters/setters
        public int getEnrollmentId() { return enrollmentId; }
        public void setEnrollmentId(int enrollmentId) { this.enrollmentId = enrollmentId; }
        public String getCourseCode() { return courseCode; }
        public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
        public int getCredits() { return credits; }
        public void setCredits(int credits) { this.credits = credits; }
        public String getComponent() { return component; }
        public void setComponent(String component) { this.component = component; }
        public Double getScore() { return score; }
        public void setScore(Double score) { this.score = score; }
        public Double getFinalGrade() { return finalGrade; }
        public void setFinalGrade(Double finalGrade) { this.finalGrade = finalGrade; }
        public String getSemester() { return semester; }
        public void setSemester(String semester) { this.semester = semester; }
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
    }
}

