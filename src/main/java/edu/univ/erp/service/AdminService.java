package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.AuthDAO;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Student;
import edu.univ.erp.domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

// admin service
public class AdminService {
    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    public static ServiceResult createUser(String username, String password, UserRole role,
                                           String additionalInfo1, String additionalInfo2, int additionalInfo3) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can create users");
        }

        try {
            int userId = AuthDAO.createUser(username, password, role);

            // create erp profile
            if (role == UserRole.STUDENT) {
                ErpDAO.createStudent(userId, additionalInfo1, additionalInfo2, additionalInfo3);
            } else if (role == UserRole.INSTRUCTOR) {
                ErpDAO.createInstructor(userId, additionalInfo1);
            }

            return ServiceResult.success("User created successfully");
        } catch (SQLException e) {
            logger.error("Error creating user", e);
            if (e.getMessage().contains("Duplicate entry") || e.getMessage().contains("username")) {
                return ServiceResult.error("Username already exists");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult createCourse(String code, String title, int credits, List<String> allowedBranches, Map<String, Double> components) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can create courses");
        }

        // validate
        if (code == null || code.trim().isEmpty()) {
            return ServiceResult.error("Course code cannot be empty");
        }
        if (title == null || title.trim().isEmpty()) {
            return ServiceResult.error("Course title cannot be empty");
        }
        if (credits <= 0) {
            return ServiceResult.error("Credits must be positive");
        }

        List<String> branches = allowedBranches != null ? allowedBranches : List.of();
        
        // validate components
        if (components != null && !components.isEmpty()) {
            double totalPercentage = components.values().stream().mapToDouble(Double::doubleValue).sum();
            if (Math.abs(totalPercentage - 100.0) > 0.01) {
                return ServiceResult.error("Component percentages must sum to 100% (current: " + String.format("%.2f", totalPercentage) + "%)");
            }
            for (Map.Entry<String, Double> entry : components.entrySet()) {
                if (entry.getKey() == null || entry.getKey().trim().isEmpty()) {
                    return ServiceResult.error("Component name cannot be empty");
                }
                if (entry.getValue() < 0 || entry.getValue() > 100) {
                    return ServiceResult.error("Component percentage must be between 0 and 100");
                }
            }
        }

        try {
            ErpDAO.createCourse(code, title, credits, branches, components);
            return ServiceResult.success("Course created successfully");
        } catch (SQLException e) {
            logger.error("Error creating course", e);
            if (e.getMessage().contains("Duplicate entry")) {
                return ServiceResult.error("Course code already exists");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult deleteCourse(String code) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can delete courses");
        }

        if (code == null || code.trim().isEmpty()) {
            return ServiceResult.error("Select a course to delete");
        }

        try {
            ErpDAO.deleteCourse(code);
            return ServiceResult.success("Course deleted successfully");
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("foreign key")) {
                return ServiceResult.error("Cannot delete course while sections exist. Remove sections first.");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult createSection(String courseCode, Integer instructorId, String dayTime,
                                             String room, int capacity, String semester, int year) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can create sections");
        }

        // Validate
        if (capacity <= 0) {
            return ServiceResult.error("Capacity must be positive");
        }

        try {
            // verify course exists
            Course course = ErpDAO.getCourse(courseCode);
            if (course == null) {
                return ServiceResult.error("Course not found");
            }

            int sectionId = ErpDAO.createSection(courseCode, instructorId, dayTime, room, capacity, semester, year);
            return ServiceResult.success("Section created successfully");
        } catch (SQLException e) {
            logger.error("Error creating section", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult assignInstructor(int sectionId, Integer instructorId) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can assign instructors");
        }

        try {
            ErpDAO.assignInstructorToSection(sectionId, instructorId);
            if (instructorId == null) {
                return ServiceResult.success("Instructor unassigned successfully");
            } else {
                return ServiceResult.success("Instructor assigned successfully");
            }
        } catch (SQLException e) {
            logger.error("Error assigning instructor", e);
            if (e.getMessage() != null && e.getMessage().contains("foreign key")) {
                return ServiceResult.error("Invalid instructor. The instructor does not exist in the database.");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult toggleMaintenanceMode(boolean enabled) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can toggle maintenance mode");
        }

        try {
            ErpDAO.setMaintenanceMode(enabled);
            return ServiceResult.success(enabled ? "Maintenance mode enabled" : "Maintenance mode disabled");
        } catch (SQLException e) {
            logger.error("Error toggling maintenance mode", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static List<Course> getAllCourses() {
        try {
            return ErpDAO.getAllCourses();
        } catch (SQLException e) {
            logger.error("Error getting courses", e);
            return List.of();
        }
    }

    public static List<ErpDAO.SectionInfo> getAllSections(String semester, int year) {
        try {
            return ErpDAO.getSectionsWithDetails(semester, year);
        } catch (SQLException e) {
            logger.error("Error getting sections", e);
            return List.of();
        }
    }

    public static ServiceResult deleteUser(int userId) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can delete users");
        }

        if (userId <= 0) {
            return ServiceResult.error("Invalid user ID");
        }

        // prevent self-deletion
        if (userId == session.getUserId()) {
            return ServiceResult.error("Cannot delete your own account");
        }

        try {
            // get user info
            AuthDAO.UserInfo userInfo = AuthDAO.getUserInfo(userId);
            if (userInfo == null) {
                return ServiceResult.error("User not found");
            }

            // delete user
            AuthDAO.deleteUser(userId);
            return ServiceResult.success("User deleted successfully");
        } catch (SQLException e) {
            logger.error("Error deleting user", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult updateUser(int userId, String username, UserRole role,
                                         String additionalInfo1, String additionalInfo2, int additionalInfo3) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can update users");
        }

        if (userId <= 0) {
            return ServiceResult.error("Invalid user ID");
        }

        try {
            // get current user info
            AuthDAO.UserInfo currentUserInfo = AuthDAO.getUserInfo(userId);
            if (currentUserInfo == null) {
                return ServiceResult.error("User not found");
            }

            UserRole currentRole = currentUserInfo.getRole();

            // update username if changed
            if (!username.equals(currentUserInfo.getUsername())) {
                AuthDAO.updateUsername(userId, username);
            }

            // update role if changed
            if (role != currentRole) {
                AuthDAO.updateRole(userId, role);
                
                // handle profile migration
                if (role == UserRole.STUDENT) {
                    Student student = ErpDAO.getStudent(userId);
                    if (student != null) {
                        ErpDAO.updateStudent(userId, additionalInfo1, additionalInfo2, additionalInfo3);
                    } else {
                        ErpDAO.createStudent(userId, additionalInfo1, additionalInfo2, additionalInfo3);
                    }
                } else if (role == UserRole.INSTRUCTOR) {
                    Instructor instructor = ErpDAO.getInstructor(userId);
                    if (instructor != null) {
                        ErpDAO.updateInstructor(userId, additionalInfo1);
                    } else {
                        ErpDAO.createInstructor(userId, additionalInfo1);
                    }
                }
            } else {
                // update profile
                if (role == UserRole.STUDENT) {
                    Student student = ErpDAO.getStudent(userId);
                    if (student != null) {
                        ErpDAO.updateStudent(userId, additionalInfo1, additionalInfo2, additionalInfo3);
                    } else {
                        return ServiceResult.error("Student profile not found");
                    }
                } else if (role == UserRole.INSTRUCTOR) {
                    Instructor instructor = ErpDAO.getInstructor(userId);
                    if (instructor != null) {
                        ErpDAO.updateInstructor(userId, additionalInfo1);
                    } else {
                        return ServiceResult.error("Instructor profile not found");
                    }
                }
            }

            return ServiceResult.success("User updated successfully");
        } catch (SQLException e) {
            logger.error("Error updating user", e);
            if (e.getMessage().contains("Duplicate entry") || e.getMessage().contains("username")) {
                return ServiceResult.error("Username already exists");
            }
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult unlockUser(int userId) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can unlock users");
        }

        if (userId <= 0) {
            return ServiceResult.error("Invalid user ID");
        }

        try {
            // check if user exists
            AuthDAO.UserInfo userInfo = AuthDAO.getUserInfo(userId);
            if (userInfo == null) {
                return ServiceResult.error("User not found");
            }

            // check if locked
            boolean isLocked = AuthDAO.isUserLocked(userId);
            if (!isLocked) {
                return ServiceResult.error("User account is not locked");
            }

            // unlock user
            AuthDAO.unlockUser(userId);
            return ServiceResult.success("User account unlocked successfully");
        } catch (SQLException e) {
            logger.error("Error unlocking user", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static ServiceResult setDropDeadline(String deadline) {
        Session session = Session.getInstance();
        if (!session.isAdmin()) {
            return ServiceResult.error("Only admins can set drop deadline");
        }

        if (deadline == null || deadline.trim().isEmpty()) {
            return ServiceResult.error("Deadline cannot be empty");
        }

        // validate date format (YYYY-MM-DD)
        try {
            java.time.LocalDate.parse(deadline);
        } catch (Exception e) {
            return ServiceResult.error("Invalid date format. Use YYYY-MM-DD (e.g., 2025-12-15)");
        }

        try {
            ErpDAO.setDropDeadline(deadline);
            return ServiceResult.success("Drop deadline updated to " + deadline);
        } catch (SQLException e) {
            logger.error("Error setting drop deadline", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }

    public static String getDropDeadline() {
        try {
            return ErpDAO.getDropDeadline();
        } catch (SQLException e) {
            logger.error("Error getting drop deadline", e);
            return null;
        }
    }
}

