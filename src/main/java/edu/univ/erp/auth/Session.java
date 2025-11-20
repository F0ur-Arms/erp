package edu.univ.erp.auth;

import edu.univ.erp.domain.UserRole;

/**
 * Current user session information
 */
public class Session {
    private static Session instance;
    private int userId;
    private String username;
    private UserRole role;
    private boolean isAuthenticated;

    private Session() {
        isAuthenticated = false;
    }

    public static synchronized Session getInstance() {
        if (instance == null) {
            instance = new Session();
        }
        return instance;
    }

    public void login(int userId, String username, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.isAuthenticated = true;
    }

    public void logout() {
        this.userId = 0;
        this.username = null;
        this.role = null;
        this.isAuthenticated = false;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public UserRole getRole() { return role; }
    public boolean isAuthenticated() { return isAuthenticated; }

    public boolean isStudent() {
        return isAuthenticated && role == UserRole.STUDENT;
    }

    public boolean isInstructor() {
        return isAuthenticated && role == UserRole.INSTRUCTOR;
    }

    public boolean isAdmin() {
        return isAuthenticated && role == UserRole.ADMIN;
    }
}

