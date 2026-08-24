package com.careercompass.factory;

import com.careercompass.model.*;

/**
 * =========================================================================
 * FACTORY DESIGN PATTERN & POLYMORPHISM
 * =========================================================================
 * UserFactory instantiates appropriate concrete polymorphic User subclasses
 * (Student, Mentor, Admin) based on role strings or database records.
 */
public class UserFactory {

    /**
     * Creates a polymorphic User instance from basic registration input.
     */
    public static User createUser(Role role, String username, String email, String passwordHash, String fullName) {
        if (role == null) role = Role.STUDENT;

        switch (role) {
            case STUDENT:
                Student student = new Student();
                student.setUsername(username);
                student.setEmail(email);
                student.setPasswordHash(passwordHash);
                student.setFullName(fullName);
                return student;

            case MENTOR:
                Mentor mentor = new Mentor();
                mentor.setUsername(username);
                mentor.setEmail(email);
                mentor.setPasswordHash(passwordHash);
                mentor.setFullName(fullName);
                return mentor;

            case ADMIN:
                Admin admin = new Admin();
                admin.setUsername(username);
                admin.setEmail(email);
                admin.setPasswordHash(passwordHash);
                admin.setFullName(fullName);
                return admin;

            default:
                throw new IllegalArgumentException("Unknown user role: " + role);
        }
    }

    /**
     * Creates a polymorphic User from role string with defaults.
     */
    public static User createUser(String roleStr, String username, String email, String passwordHash, String fullName) {
        Role role = Role.fromString(roleStr);
        return createUser(role, username, email, passwordHash, fullName);
    }
}
