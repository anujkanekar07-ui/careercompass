package com.careercompass.model;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * Represents a technical or soft skill with category and proficiency level.
 */
public class Skill {
    private int id;
    private String name;
    private String category; // 'Language', 'Framework', 'Database', 'Cloud', 'AI/ML', 'Design', 'Core'
    private String proficiencyLevel; // 'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
    private String description;

    public Skill() {
        this.proficiencyLevel = "INTERMEDIATE";
    }

    public Skill(int id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.proficiencyLevel = "INTERMEDIATE";
    }

    public Skill(int id, String name, String category, String proficiencyLevel) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.proficiencyLevel = (proficiencyLevel != null) ? proficiencyLevel.toUpperCase() : "INTERMEDIATE";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Skill name cannot be empty");
        }
        this.name = name.trim();
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getProficiencyLevel() {
        return proficiencyLevel;
    }

    public void setProficiencyLevel(String proficiencyLevel) {
        if (proficiencyLevel != null) {
            String clean = proficiencyLevel.trim().toUpperCase();
            if (clean.equals("BEGINNER") || clean.equals("INTERMEDIATE") || clean.equals("ADVANCED")) {
                this.proficiencyLevel = clean;
                return;
            }
        }
        this.proficiencyLevel = "INTERMEDIATE";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Skill skill = (Skill) o;
        return name != null && name.equalsIgnoreCase(skill.name);
    }

    @Override
    public int hashCode() {
        return name != null ? name.toLowerCase().hashCode() : 0;
    }

    @Override
    public String toString() {
        return name + " (" + proficiencyLevel + ")";
    }
}
