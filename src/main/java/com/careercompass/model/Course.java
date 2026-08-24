package com.careercompass.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * Course domain model representing educational courses and certifications.
 */
public class Course {
    private int id;
    private String title;
    private String provider;
    private String domain;
    private String primarySkill;
    private String difficulty; // 'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
    private int durationHours;
    private double rating;
    private String url;
    private String description;
    private String imageUrl;
    private List<Skill> skillsTaught;

    public Course() {
        this.skillsTaught = new ArrayList<>();
        this.difficulty = "BEGINNER";
        this.rating = 4.5;
        this.durationHours = 10;
    }

    public Course(int id, String title, String provider, String domain, String primarySkill,
                  String difficulty, int durationHours, double rating, String url, String description, String imageUrl) {
        this.id = id;
        this.title = title;
        this.provider = provider;
        this.domain = domain;
        this.primarySkill = primarySkill;
        this.difficulty = (difficulty != null) ? difficulty.toUpperCase() : "BEGINNER";
        setDurationHours(durationHours);
        setRating(rating);
        this.url = url;
        this.description = description;
        this.imageUrl = imageUrl;
        this.skillsTaught = new ArrayList<>();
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
            throw new IllegalArgumentException("Course title cannot be empty");
        }
        this.title = title.trim();
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getPrimarySkill() {
        return primarySkill;
    }

    public void setPrimarySkill(String primarySkill) {
        this.primarySkill = primarySkill;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public void setDurationHours(int durationHours) {
        if (durationHours <= 0) {
            throw new IllegalArgumentException("Course duration must be a positive number of hours");
        }
        this.durationHours = durationHours;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        if (rating < 0.0 || rating > 5.0) {
            throw new IllegalArgumentException("Course rating must be between 0.0 and 5.0");
        }
        this.rating = Math.round(rating * 10.0) / 10.0;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public List<Skill> getSkillsTaught() {
        return Collections.unmodifiableList(skillsTaught);
    }

    public void setSkillsTaught(List<Skill> skillsTaught) {
        this.skillsTaught = (skillsTaught != null) ? new ArrayList<>(skillsTaught) : new ArrayList<>();
    }

    public void addSkillTaught(Skill skill) {
        if (skill != null && !this.skillsTaught.contains(skill)) {
            this.skillsTaught.add(skill);
        }
    }

    public List<String> getSkillTaughtNames() {
        List<String> names = new ArrayList<>();
        if (skillsTaught != null) {
            for (Skill s : skillsTaught) {
                names.add(s.getName());
            }
        }
        if (primarySkill != null && !names.contains(primarySkill)) {
            names.add(primarySkill);
        }
        return names;
    }

    @Override
    public String toString() {
        return title + " (" + provider + ")";
    }
}
