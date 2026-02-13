package utils;

/**
 * Singleton class to manage the current user's role throughout the application
 * session
 * Provides role-based access control for UI elements and operations
 */
public class UserSession {

    /**
     * Enum representing the different user roles in the system
     */
    public enum UserRole {
        ADMIN,
        NORMAL_USER
    }

    private static UserSession instance;
    private UserRole currentRole;

    /**
     * Private constructor to enforce singleton pattern
     */
    private UserSession() {
        this.currentRole = null;
    }

    /**
     * Gets the singleton instance of UserSession
     * 
     * @return The UserSession instance
     */
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    /**
     * Sets the current user role
     * 
     * @param role The role to set (ADMIN or NORMAL_USER)
     */
    public void setRole(UserRole role) {
        this.currentRole = role;
        System.out.println("✅ User role set to: " + role);
    }

    /**
     * Gets the current user role
     * 
     * @return The current UserRole, or null if not set
     */
    public UserRole getCurrentRole() {
        return currentRole;
    }

    /**
     * Checks if the current user is an admin
     * 
     * @return true if the user is an admin, false otherwise
     */
    public boolean isAdmin() {
        return currentRole == UserRole.ADMIN;
    }

    /**
     * Checks if the current user is a normal user
     * 
     * @return true if the user is a normal user, false otherwise
     */
    public boolean isNormalUser() {
        return currentRole == UserRole.NORMAL_USER;
    }

    /**
     * Checks if a role has been set
     * 
     * @return true if a role is set, false otherwise
     */
    public boolean hasRole() {
        return currentRole != null;
    }
}
