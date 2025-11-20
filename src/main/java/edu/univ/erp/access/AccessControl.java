package edu.univ.erp.access;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.ErpDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

/**
 * Access control checker - validates if actions are allowed
 */
public class AccessControl {
    private static final Logger logger = LoggerFactory.getLogger(AccessControl.class);

    /**
     * Check if maintenance mode is ON
     */
    public static boolean isMaintenanceMode() {
        try {
            return ErpDAO.isMaintenanceMode();
        } catch (SQLException e) {
            logger.error("Error checking maintenance mode", e);
            return false;
        }
    }

    /**
     * Check if current user can perform write operations
     */
    public static boolean canWrite() {
        Session session = Session.getInstance();
        if (!session.isAuthenticated()) {
            return false;
        }
        // Admins can always write, even in maintenance mode
        if (session.isAdmin()) {
            return true;
        }
        // Students and instructors cannot write in maintenance mode
        return !isMaintenanceMode();
    }

    /**
     * Check if user can access a student's data
     */
    public static boolean canAccessStudent(int studentId) {
        Session session = Session.getInstance();
        if (!session.isAuthenticated()) {
            return false;
        }
        // Admins and the student themselves can access
        return session.isAdmin() || (session.isStudent() && session.getUserId() == studentId);
    }

    /**
     * Check if user can access an instructor's section
     */
    public static boolean canAccessSection(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isAuthenticated()) {
            return false;
        }
        // Admins can access all sections
        if (session.isAdmin()) {
            return true;
        }
        // Instructors can only access their own sections
        if (session.isInstructor()) {
            try {
                var section = ErpDAO.getSection(sectionId);
                if (section == null) return false;
                return section.getInstructorId() != null && section.getInstructorId() == session.getUserId();
            } catch (SQLException e) {
                logger.error("Error checking section access", e);
                return false;
            }
        }
        return false;
    }

    /**
     * Check if user can access a section for enrollment view (students can view their enrollments)
     */
    public static boolean canViewSection(int sectionId) {
        Session session = Session.getInstance();
        if (!session.isAuthenticated()) {
            return false;
        }
        // All authenticated users can view sections in catalog
        return true;
    }

    /**
     * Get readable maintenance message
     */
    public static String getMaintenanceMessage() {
        if (isMaintenanceMode()) {
            return "⚠️ SYSTEM IS IN MAINTENANCE MODE - View Only";
        }
        return null;
    }
}

