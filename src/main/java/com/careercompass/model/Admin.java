package com.careercompass.model;

import java.util.*;

/**
 * =========================================================================
 * OOP PILLAR 2: INHERITANCE & POLYMORPHISM
 * =========================================================================
 * Admin extends User, representing platform administrators who manage
 * career pathways, courses, internship openings, and institutional analytics.
 */
public class Admin extends User {
    private String adminLevel;
    private String department;

    public Admin() {
        super();
        setRole(Role.ADMIN);
        this.adminLevel = "SUPER_ADMIN";
        this.department = "Academic Board";
    }

    public Admin(int id, String username, String email, String passwordHash, String fullName, String avatarUrl,
                 String adminLevel, String department) {
        super(id, username, email, passwordHash, Role.ADMIN, fullName, avatarUrl);
        this.adminLevel = (adminLevel != null) ? adminLevel : "SUPER_ADMIN";
        this.department = (department != null) ? department : "Academic Board";
    }

    @Override
    public String getDashboardRoute() {
        return "admin-dashboard";
    }

    @Override
    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("role", "ADMIN");
        summary.put("fullName", getFullName());
        summary.put("adminLevel", adminLevel);
        summary.put("department", department);
        summary.put("hasFullAccess", true);
        return summary;
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
            "ALL_ACCESS",
            "MANAGE_CAREER_PATHS",
            "MANAGE_COURSES",
            "MANAGE_INTERNSHIPS",
            "VIEW_STUDENT_ANALYTICS",
            "MANAGE_USERS",
            "VIEW_SYSTEM_METRICS"
        );
    }

    @Override
    public boolean canPerformAction(String action) {
        // Admins have universal permission
        return true;
    }

    // Encapsulation
    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
