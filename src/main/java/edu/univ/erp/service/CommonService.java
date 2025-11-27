package edu.univ.erp.service;

import edu.univ.erp.auth.Session;
import edu.univ.erp.data.AuthDAO;
import edu.univ.erp.data.ErpDAO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;

// common service
public final class CommonService {
    private static final Logger logger = LoggerFactory.getLogger(CommonService.class);
    
    private CommonService() {
    }

    public static int getDefaultAcademicYear() {
        Integer latest = ErpDAO.getLatestSectionYear();
        if (latest != null) {
            return latest;
        }
        return 2025;
    }

    // change password
    public static ServiceResult changePassword(String oldPassword, String newPassword) {
        Session session = Session.getInstance();
        if (!session.isAuthenticated()) {
            return ServiceResult.error("You must be logged in to change your password");
        }

        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            return ServiceResult.error("Current password is required");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            return ServiceResult.error("New password is required");
        }

        if (newPassword.length() < 6) {
            return ServiceResult.error("New password must be at least 6 characters long");
        }

        if (oldPassword.equals(newPassword)) {
            return ServiceResult.error("New password must be different from current password");
        }

        try {
            boolean success = AuthDAO.changePassword(session.getUserId(), oldPassword, newPassword);
            if (success) {
                return ServiceResult.success("Password changed successfully");
            } else {
                return ServiceResult.error("Current password is incorrect");
            }
        } catch (SQLException e) {
            logger.error("Error changing password", e);
            return ServiceResult.error("Database error: " + e.getMessage());
        }
    }
}


