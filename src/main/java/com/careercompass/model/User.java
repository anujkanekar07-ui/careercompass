package com.careercompass.model;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * =========================================================================
 * OOP PILLAR 1: ABSTRACTION
 * =========================================================================
 * User is an abstract base class representing any authenticated identity in
 * the CareerCompass platform (Student, Mentor, Admin).
 *
 * It encapsulates shared identity attributes and enforces abstract methods
 * that derived subclasses must implement polymorphically.
 */
public abstract class User {
    // Encapsulated private attributes
    private int id;
    private String username;
    private String email;
    private String passwordHash;
    private Role role;
    private String fullName;
    private String avatarUrl;
    private Date createdAt;

    // Default constructor
    public User() {
        this.createdAt = new Date();
    }

    // Parameterized constructor
    public User(int id, String username, String email, String passwordHash, Role role, String fullName, String avatarUrl) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.fullName = fullName;
        this.avatarUrl = (avatarUrl != null && !avatarUrl.trim().isEmpty()) 
            ? avatarUrl 
            : "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80";
        this.createdAt = new Date();
    }

    // =========================================================================
    // ABSTRACT METHODS (Must be implemented polymorphically by subclasses)
    // =========================================================================

    /**
     * Returns the default client-side dashboard view route for this user.
     */
    public abstract String getDashboardRoute();

    /**
     * Polymorphically computes and returns a dashboard summary payload
     * tailored to the user's role.
     */
    public abstract Map<String, Object> getDashboardSummary();

    /**
     * Returns the list of permission capability keys granted to this user.
     */
    public abstract List<String> getPermissions();

    /**
     * Checks if this specific user instance has permission to perform an action.
     */
    public abstract boolean canPerformAction(String action);

    // =========================================================================
    // GETTERS & SETTERS (OOP PILLAR 3: ENCAPSULATION with validation)
    // =========================================================================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("User ID cannot be negative");
        }
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        this.username = username.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Valid email address is required");
        }
        this.email = email.trim().toLowerCase();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = (fullName != null) ? fullName.trim() : "Anonymous User";
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User[id=" + id + ", username=" + username + ", role=" + role + ", fullName=" + fullName + "]";
    }
}
