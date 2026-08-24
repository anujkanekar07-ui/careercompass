package com.careercompass.model;

import java.util.*;

/**
 * =========================================================================
 * OOP PILLAR 2: INHERITANCE & POLYMORPHISM
 * =========================================================================
 * Student extends User, inheriting base identity attributes while adding
 * academic metrics, skillsets, domain interests, and career goals.
 *
 * Implements abstract methods of User polymorphically.
 */
public class Student extends User {
    // Encapsulated student-specific attributes
    private double cgpa;
    private String major;
    private String yearOfStudy;
    private String targetDomain;
    private String bio;
    private List<Skill> skills;
    private List<String> interests;
    private List<Map<String, Object>> certifications;
    private int applicationsCount;
    private int enrollmentsCount;

    public Student() {
        super();
        setRole(Role.STUDENT);
        this.skills = new ArrayList<>();
        this.interests = new ArrayList<>();
        this.certifications = new ArrayList<>();
        this.cgpa = 0.0;
        this.major = "Computer Science";
        this.yearOfStudy = "1st Year";
        this.targetDomain = "Software Engineering";
    }

    public Student(int id, String username, String email, String passwordHash, String fullName, String avatarUrl,
                   double cgpa, String major, String yearOfStudy, String targetDomain, String bio) {
        super(id, username, email, passwordHash, Role.STUDENT, fullName, avatarUrl);
        setCgpa(cgpa);
        this.major = (major != null) ? major : "Computer Science";
        this.yearOfStudy = (yearOfStudy != null) ? yearOfStudy : "1st Year";
        this.targetDomain = (targetDomain != null) ? targetDomain : "Software Engineering";
        this.bio = bio;
        this.skills = new ArrayList<>();
        this.interests = new ArrayList<>();
        this.certifications = new ArrayList<>();
    }

    // =========================================================================
    // POLYMORPHIC METHOD IMPLEMENTATIONS (Overriding User methods)
    // =========================================================================

    @Override
    public String getDashboardRoute() {
        return "student-dashboard";
    }

    @Override
    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("role", "STUDENT");
        summary.put("fullName", getFullName());
        summary.put("cgpa", cgpa);
        summary.put("major", major);
        summary.put("yearOfStudy", yearOfStudy);
        summary.put("targetDomain", targetDomain);
        summary.put("skillsCount", (skills != null) ? skills.size() : 0);
        summary.put("interestsCount", (interests != null) ? interests.size() : 0);
        summary.put("certificationsCount", (certifications != null) ? certifications.size() : 0);
        summary.put("applicationsCount", applicationsCount);
        summary.put("enrollmentsCount", enrollmentsCount);
        summary.put("profileCompletionScore", calculateProfileCompletionScore());
        return summary;
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
            "VIEW_CAREERS",
            "VIEW_RECOMMENDATIONS",
            "EDIT_PROFILE",
            "MANAGE_SKILLS",
            "APPLY_INTERNSHIP",
            "ENROLL_COURSE",
            "VIEW_ROADMAP"
        );
    }

    @Override
    public boolean canPerformAction(String action) {
        if (action == null) return false;
        return getPermissions().contains(action.toUpperCase());
    }

    /**
     * Calculates profile completion percentage (0 - 100%).
     */
    public int calculateProfileCompletionScore() {
        int score = 20; // Base account creation
        if (cgpa > 0.0) score += 20;
        if (skills != null && !skills.isEmpty()) {
            score += Math.min(25, skills.size() * 5);
        }
        if (interests != null && !interests.isEmpty()) {
            score += 15;
        }
        if (targetDomain != null && !targetDomain.trim().isEmpty()) {
            score += 10;
        }
        if (certifications != null && !certifications.isEmpty()) {
            score += 10;
        }
        return Math.min(100, score);
    }

    // =========================================================================
    // GETTERS & SETTERS (ENCAPSULATION WITH VALIDATION)
    // =========================================================================

    public double getCgpa() {
        return cgpa;
    }

    /**
     * Enforces valid academic CGPA boundaries (0.0 to 10.0).
     */
    public void setCgpa(double cgpa) {
        if (cgpa < 0.0 || cgpa > 10.0) {
            throw new IllegalArgumentException("CGPA must be between 0.00 and 10.00. Provided: " + cgpa);
        }
        this.cgpa = Math.round(cgpa * 100.0) / 100.0;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = (major != null) ? major.trim() : "Undeclared";
    }

    public String getYearOfStudy() {
        return yearOfStudy;
    }

    public void setYearOfStudy(String yearOfStudy) {
        this.yearOfStudy = (yearOfStudy != null) ? yearOfStudy.trim() : "1st Year";
    }

    public String getTargetDomain() {
        return targetDomain;
    }

    public void setTargetDomain(String targetDomain) {
        this.targetDomain = (targetDomain != null) ? targetDomain.trim() : "Software Engineering";
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public List<Skill> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public void setSkills(List<Skill> skills) {
        this.skills = (skills != null) ? new ArrayList<>(skills) : new ArrayList<>();
    }

    public void addSkill(Skill skill) {
        if (skill != null && !this.skills.contains(skill)) {
            this.skills.add(skill);
        }
    }

    public List<String> getSkillNames() {
        List<String> names = new ArrayList<>();
        if (skills != null) {
            for (Skill s : skills) {
                names.add(s.getName());
            }
        }
        return names;
    }

    public List<String> getInterests() {
        return Collections.unmodifiableList(interests);
    }

    public void setInterests(List<String> interests) {
        this.interests = (interests != null) ? new ArrayList<>(interests) : new ArrayList<>();
    }

    public void addInterest(String interest) {
        if (interest != null && !interest.trim().isEmpty() && !this.interests.contains(interest.trim())) {
            this.interests.add(interest.trim());
        }
    }

    public List<Map<String, Object>> getCertifications() {
        return certifications;
    }

    public void setCertifications(List<Map<String, Object>> certifications) {
        this.certifications = (certifications != null) ? new ArrayList<>(certifications) : new ArrayList<>();
    }

    public int getApplicationsCount() {
        return applicationsCount;
    }

    public void setApplicationsCount(int applicationsCount) {
        this.applicationsCount = applicationsCount;
    }

    public int getEnrollmentsCount() {
        return enrollmentsCount;
    }

    public void setEnrollmentsCount(int enrollmentsCount) {
        this.enrollmentsCount = enrollmentsCount;
    }
}
