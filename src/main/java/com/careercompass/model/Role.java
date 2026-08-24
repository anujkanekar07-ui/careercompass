package com.careercompass.model;

/**
 * Enumeration of available user roles in the CareerCompass system.
 */
public enum Role {
    STUDENT,
    MENTOR,
    ADMIN;

    public static Role fromString(String roleStr) {
        if (roleStr == null) return STUDENT;
        try {
            return Role.valueOf(roleStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return STUDENT;
        }
    }
}
