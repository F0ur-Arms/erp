package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.AuthDAO;
import edu.univ.erp.data.ErpDAO;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Service layer for Admin operations
 */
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

            // Create profile in ERP DB based on role
            if (role == UserRole.STUDENT) {
                ErpDAO.createStudent(userId, additionalInfo1, additionalInfo2, additionalInfo3);
            } else if (role == UserRole.INSTRUCTOR) {
                ErpDAO.createInstructor(userId, additionalInfo1);
            }
            // ADMIN role doesn't need ERP profile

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

        // Validate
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
        
        // Validate components if provided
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
            // Verify course exists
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

        // Prevent deleting the current logged-in user
        if (userId == session.getUserId()) {
            return ServiceResult.error("Cannot delete your own account");
        }

        try {
            // Get user info to check role
            AuthDAO.UserInfo userInfo = AuthDAO.getUserInfo(userId);
            if (userInfo == null) {
                return ServiceResult.error("User not found");
            }

            // Warn if trying to delete an admin (but allow it)
            if (userInfo.getRole() == UserRole.ADMIN) {
                // This is handled in the UI with confirmation dialog
            }

            // Delete user (cascade will handle related records)
            AuthDAO.deleteUser(userId);
            return ServiceResult.success("User deleted successfully");
        } catch (SQLException e) {
            logger.error("Error deleting user", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }
}

