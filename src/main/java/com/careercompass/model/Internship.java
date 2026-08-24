package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * Internship domain model representing industry training opportunities.
 */
public class Internship {
    private int id;
    private String company;
    private String roleTitle;
    private String domain;
    private String location;
    private String stipendMonthly;
    private double minCgpa;
    private int durationWeeks;
    private String deadline;
    private String description;
    private String applyUrl;
    private List<Skill> requiredSkills;

    public Internship() {
        this.requiredSkills = new ArrayList<>();
        this.minCgpa = 6.0;
        this.durationWeeks = 12;
        this.location = "Remote / Hybrid";
    }

    public Internship(int id, String company, String roleTitle, String domain, String location,
                      String stipendMonthly, double minCgpa, int durationWeeks, String deadline,
                      String description, String applyUrl) {
        this.id = id;
        this.company = company;
        this.roleTitle = roleTitle;
        this.domain = domain;
        this.location = (location != null) ? location : "Remote / Hybrid";
        this.stipendMonthly = stipendMonthly;
        setMinCgpa(minCgpa);
        this.durationWeeks = durationWeeks;
        this.deadline = deadline;
        this.description = description;
        this.applyUrl = applyUrl;
        this.requiredSkills = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getRoleTitle() {
        return roleTitle;
    }

    public void setRoleTitle(String roleTitle) {
        if (roleTitle == null || roleTitle.trim().isEmpty()) {
            throw new IllegalArgumentException("Internship role title cannot be empty");
        }
        this.roleTitle = roleTitle.trim();
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStipendMonthly() {
        return stipendMonthly;
    }

    public void setStipendMonthly(String stipendMonthly) {
        this.stipendMonthly = stipendMonthly;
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

    public int getDurationWeeks() {
        return durationWeeks;
    }

    public void setDurationWeeks(int durationWeeks) {
        this.durationWeeks = durationWeeks;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getApplyUrl() {
        return applyUrl;
    }

    public void setApplyUrl(String applyUrl) {
        this.applyUrl = applyUrl;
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
        return roleTitle + " @ " + company;
    }
}
