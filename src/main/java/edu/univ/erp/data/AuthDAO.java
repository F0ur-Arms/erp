package edu.univ.erp.data;

import edu.univ.erp.config.DatabaseConfig;
import edu.univ.erp.domain.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// auth db access
public class AuthDAO {
    private static final Logger logger = LoggerFactory.getLogger(AuthDAO.class);

    // authenticate user
    public static AuthResult authenticate(String username, String password) {
        String sql = "SELECT user_id, username, role, password_hash, status, failed_login_attempts " +
                     "FROM users_auth WHERE LOWER(username) = ?";
        
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username.trim().toLowerCase());
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                String status = rs.getString("status");
                int failedAttempts = rs.getInt("failed_login_attempts");
                UserRole role = UserRole.valueOf(rs.getString("role"));
                int userId = rs.getInt("user_id");
                
                // skip lockout for admins
                if (role != UserRole.ADMIN && failedAttempts >= 5) {
                    return new AuthResult(false, "Account locked due to too many failed login attempts");
                }
                
                if (!"ACTIVE".equals(status)) {
                    return new AuthResult(false, "Account is not active");
                }
                
                // verify password
                if (edu.univ.erp.auth.PasswordHash.verifyPassword(password, storedHash)) {
                    // reset failed attempts
                    resetFailedAttempts(userId);
                    updateLastLogin(userId);
                    
                    return new AuthResult(true, userId, rs.getString("username"), role);
                } else {
                    // increment failed attempts (non-admin only)
                    if (role != UserRole.ADMIN) {
                        incrementFailedAttempts(userId);
                    }
                    return new AuthResult(false, "Incorrect username or password");
                }
            } else {
                return new AuthResult(false, "Incorrect username or password");
            }
            
        } catch (SQLException e) {
            logger.error("Error during authentication", e);
            return new AuthResult(false, "Database error during authentication");
        }
    }

    private static void resetFailedAttempts(int userId) {
        String sql = "UPDATE users_auth SET failed_login_attempts = 0 WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error resetting failed attempts", e);
        }
    }

    private static void incrementFailedAttempts(int userId) {
        String sql = "UPDATE users_auth SET failed_login_attempts = failed_login_attempts + 1 WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error incrementing failed attempts", e);
        }
    }

    private static void updateLastLogin(int userId) {
        String sql = "UPDATE users_auth SET last_login = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error updating last login", e);
        }
    }

    // create user
    public static int createUser(String username, String password, UserRole role) throws SQLException {
        String sql = "INSERT INTO users_auth (username, role, password_hash, status) VALUES (?, ?, ?, 'ACTIVE')";
        String hash = edu.univ.erp.auth.PasswordHash.hashPassword(password);
        
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, username);
            stmt.setString(2, role.name());
            stmt.setString(3, hash);
            stmt.executeUpdate();
            
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            throw new SQLException("Failed to get user_id");
        }
    }

    // change password
    public static boolean changePassword(int userId, String oldPassword, String newPassword) throws SQLException {
        // verify old password
        String sql = "SELECT password_hash FROM users_auth WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (!edu.univ.erp.auth.PasswordHash.verifyPassword(oldPassword, storedHash)) {
                    return false;
                }
                
                // update password
                String updateSql = "UPDATE users_auth SET password_hash = ? WHERE user_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    String newHash = edu.univ.erp.auth.PasswordHash.hashPassword(newPassword);
                    updateStmt.setString(1, newHash);
                    updateStmt.setInt(2, userId);
                    updateStmt.executeUpdate();
                    return true;
                }
            }
            return false;
        }
    }

    // get all users
    public static List<UserInfo> getAllUsers() throws SQLException {
        List<UserInfo> users = new ArrayList<>();
        String sql = "SELECT user_id, username, role, status FROM users_auth ORDER BY username";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(new UserInfo(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    UserRole.valueOf(rs.getString("role")),
                    rs.getString("status")
                ));
            }
        }
        return users;
    }

    // delete user (cascades to erp db)
    public static void deleteUser(int userId) throws SQLException {
        String sql = "DELETE FROM users_auth WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("User not found");
            }
        }
    }

    // get user by id
    public static UserInfo getUserInfo(int userId) throws SQLException {
        String sql = "SELECT user_id, username, role, status FROM users_auth WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new UserInfo(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    UserRole.valueOf(rs.getString("role")),
                    rs.getString("status")
                );
            }
        }
        return null;
    }

    // update username
    public static void updateUsername(int userId, String newUsername) throws SQLException {
        String sql = "UPDATE users_auth SET username = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newUsername);
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("User not found");
            }
        }
    }

    // update role
    public static void updateRole(int userId, UserRole newRole) throws SQLException {
        String sql = "UPDATE users_auth SET role = ? WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newRole.name());
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("User not found");
            }
        }
    }

    // unlock user
    public static void unlockUser(int userId) throws SQLException {
        resetFailedAttempts(userId);
    }

    // check if user is locked
    public static boolean isUserLocked(int userId) throws SQLException {
        String sql = "SELECT role, failed_login_attempts FROM users_auth WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getAuthConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                UserRole role = UserRole.valueOf(rs.getString("role"));
                int failedAttempts = rs.getInt("failed_login_attempts");
                // admins can't be locked
                return role != UserRole.ADMIN && failedAttempts >= 5;
            }
        }
        return false;
    }

    // user info class
    public static class UserInfo {
        private final int userId;
        private final String username;
        private final UserRole role;
        private final String status;

        public UserInfo(int userId, String username, UserRole role, String status) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.status = status;
        }

        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public UserRole getRole() { return role; }
        public String getStatus() { return status; }
    }

    // auth result class
    public static class AuthResult {
        private final boolean success;
        private final String message;
        private final int userId;
        private final String username;
        private final UserRole role;

        public AuthResult(boolean success, String message) {
            this.success = success;
            this.message = message;
            this.userId = 0;
            this.username = null;
            this.role = null;
        }

        public AuthResult(boolean success, int userId, String username, UserRole role) {
            this.success = success;
            this.message = "Login successful";
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public int getUserId() { return userId; }
        public String getUsername() { return username; }
        public UserRole getRole() { return role; }
    }
}

