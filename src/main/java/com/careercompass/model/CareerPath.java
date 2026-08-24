package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * CareerPath domain model representing an industry career track, required skills,
 * academic criteria, and market outlook.
 */
public class CareerPath {
    private int id;
    private String title;
    private String domain;
    private String description;
    private double minCgpa;
    private String avgSalary;
    private String growthOutlook;
    private String difficultyLevel; // 'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
    private String icon;
    private List<Skill> requiredSkills;

    public CareerPath() {
        this.requiredSkills = new ArrayList<>();
        this.minCgpa = 6.0;
        this.difficultyLevel = "INTERMEDIATE";
        this.icon = "briefcase";
    }

    public CareerPath(int id, String title, String domain, String description, double minCgpa,
                      String avgSalary, String growthOutlook, String difficultyLevel, String icon) {
        this.id = id;
        this.title = title;
        this.domain = domain;
        this.description = description;
        setMinCgpa(minCgpa);
        this.avgSalary = avgSalary;
        this.growthOutlook = growthOutlook;
        this.difficultyLevel = (difficultyLevel != null) ? difficultyLevel.toUpperCase() : "INTERMEDIATE";
        this.icon = (icon != null) ? icon : "briefcase";
        this.requiredSkills = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Career path title cannot be empty");
        }
        this.title = title.trim();
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(double minCgpa) {
        if (minCgpa < 0.0 || minCgpa > 10.0) {
            throw new IllegalArgumentException("Minimum CGPA must be between 0.00 and 10.00");
        }
        this.minCgpa = Math.round(minCgpa * 100.0) / 100.0;
    }

    public String getAvgSalary() {
        return avgSalary;
    }

    public void setAvgSalary(String avgSalary) {
        this.avgSalary = avgSalary;
    }

    public String getGrowthOutlook() {
        return growthOutlook;
    }

    public void setGrowthOutlook(String growthOutlook) {
        this.growthOutlook = growthOutlook;
    }

    public String getDifficultyLevel() {
        return difficultyLevel;
    }

    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public List<Skill> getRequiredSkills() {
        return Collections.unmodifiableList(requiredSkills);
    }

    public void setRequiredSkills(List<Skill> requiredSkills) {
        this.requiredSkills = (requiredSkills != null) ? new ArrayList<>(requiredSkills) : new ArrayList<>();
    }

    public void addRequiredSkill(Skill skill) {
        if (skill != null && !this.requiredSkills.contains(skill)) {
            this.requiredSkills.add(skill);
        }
    }

    public List<String> getRequiredSkillNames() {
        List<String> names = new ArrayList<>();
        if (requiredSkills != null) {
            for (Skill s : requiredSkills) {
                names.add(s.getName());
            }
        }
        return names;
    }

    @Override
    public String toString() {
        return title + " (" + domain + ")";
    }
}
