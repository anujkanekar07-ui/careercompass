package com.careercompass.model;

import java.util.*;

/**
 * =========================================================================
 * OOP PILLAR 2: INHERITANCE & POLYMORPHISM
 * =========================================================================
 * Mentor extends User, representing industry experts, faculty, or alumni
 * who advise students, review progress, and contribute career paths.
 */
public class Mentor extends User {
    private String specializationDomain;
    private int yearsOfExperience;
    private String company;
    private String bio;
    private boolean isVerified;
    private int mentoredStudentsCount;

    public Mentor() {
        super();
        setRole(Role.MENTOR);
        this.specializationDomain = "Software Engineering";
        this.yearsOfExperience = 5;
        this.company = "Tech Industry";
        this.isVerified = true;
    }

    public Mentor(int id, String username, String email, String passwordHash, String fullName, String avatarUrl,
                  String specializationDomain, int yearsOfExperience, String company, String bio, boolean isVerified) {
        super(id, username, email, passwordHash, Role.MENTOR, fullName, avatarUrl);
        this.specializationDomain = (specializationDomain != null) ? specializationDomain : "Software Engineering";
        setYearsOfExperience(yearsOfExperience);
        this.company = (company != null) ? company : "Tech Industry";
        this.bio = bio;
        this.isVerified = isVerified;
    }

    @Override
    public String getDashboardRoute() {
        return "mentor-dashboard";
    }

    @Override
    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("role", "MENTOR");
        summary.put("fullName", getFullName());
        summary.put("specializationDomain", specializationDomain);
        summary.put("yearsOfExperience", yearsOfExperience);
        summary.put("company", company);
        summary.put("isVerified", isVerified);
        summary.put("mentoredStudentsCount", mentoredStudentsCount);
        return summary;
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
            "VIEW_STUDENTS",
            "VIEW_STUDENT_PROFILES",
            "VIEW_CAREERS",
            "ADD_CAREER_INSIGHTS",
            "REVIEW_APPLICATIONS",
            "VIEW_ANALYTICS"
        );
    }

    @Override
    public boolean canPerformAction(String action) {
        if (action == null) return false;
        return getPermissions().contains(action.toUpperCase());
    }

    // Encapsulation
    public String getSpecializationDomain() {
        return specializationDomain;
    }

    public void setSpecializationDomain(String specializationDomain) {
        this.specializationDomain = specializationDomain;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        if (yearsOfExperience < 0) {
            throw new IllegalArgumentException("Years of experience cannot be negative");
        }
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public void setVerified(boolean verified) {
        isVerified = verified;
    }

    public int getMentoredStudentsCount() {
        return mentoredStudentsCount;
    }

    public void setMentoredStudentsCount(int mentoredStudentsCount) {
        this.mentoredStudentsCount = mentoredStudentsCount;
    }
}
