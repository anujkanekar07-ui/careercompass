package com.careercompass.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * =========================================================================
 * OOP PILLAR 3: ENCAPSULATION
 * =========================================================================
 * RecommendationResult holds the computed match metrics, skill gap breakdown,
 * eligibility verdict, and tailored courses and internships for a career track.
 */
public class RecommendationResult {
    private CareerPath careerPath;
    private int matchScore; // 0 - 100%
    private String matchLevel; // 'High Fit', 'Moderate Fit', 'Aspiring Fit'
    private boolean isCgpaEligible;
    private List<String> matchedSkills;
    private List<String> gapSkills;
    private double skillMatchPercentage;
    private String fitReasoning;
    private List<Course> recommendedCourses;
    private List<Internship> recommendedInternships;

    public RecommendationResult() {
        this.matchedSkills = new ArrayList<>();
        this.gapSkills = new ArrayList<>();
        this.recommendedCourses = new ArrayList<>();
        this.recommendedInternships = new ArrayList<>();
    }

    public RecommendationResult(CareerPath careerPath, int matchScore, String matchLevel, boolean isCgpaEligible,
                                List<String> matchedSkills, List<String> gapSkills, double skillMatchPercentage,
                                String fitReasoning) {
        this.careerPath = careerPath;
        setMatchScore(matchScore);
        this.matchLevel = matchLevel;
        this.isCgpaEligible = isCgpaEligible;
        this.matchedSkills = (matchedSkills != null) ? matchedSkills : new ArrayList<>();
        this.gapSkills = (gapSkills != null) ? gapSkills : new ArrayList<>();
        this.skillMatchPercentage = skillMatchPercentage;
        this.fitReasoning = fitReasoning;
        this.recommendedCourses = new ArrayList<>();
        this.recommendedInternships = new ArrayList<>();
    }

    public CareerPath getCareerPath() {
        return careerPath;
    }

    public void setCareerPath(CareerPath careerPath) {
        this.careerPath = careerPath;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        if (matchScore < 0) this.matchScore = 0;
        else if (matchScore > 100) this.matchScore = 100;
        else this.matchScore = matchScore;
    }

    public String getMatchLevel() {
        return matchLevel;
    }

    public void setMatchLevel(String matchLevel) {
        this.matchLevel = matchLevel;
    }

    public boolean isCgpaEligible() {
        return isCgpaEligible;
    }

    public void setCgpaEligible(boolean cgpaEligible) {
        isCgpaEligible = cgpaEligible;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = (matchedSkills != null) ? matchedSkills : new ArrayList<>();
    }

    public List<String> getGapSkills() {
        return gapSkills;
    }

    public void setGapSkills(List<String> gapSkills) {
        this.gapSkills = (gapSkills != null) ? gapSkills : new ArrayList<>();
    }

    public double getSkillMatchPercentage() {
        return skillMatchPercentage;
    }

    public void setSkillMatchPercentage(double skillMatchPercentage) {
        this.skillMatchPercentage = skillMatchPercentage;
    }

    public String getFitReasoning() {
        return fitReasoning;
    }

    public void setFitReasoning(String fitReasoning) {
        this.fitReasoning = fitReasoning;
    }

    public List<Course> getRecommendedCourses() {
        return recommendedCourses;
    }

    public void setRecommendedCourses(List<Course> recommendedCourses) {
        this.recommendedCourses = (recommendedCourses != null) ? recommendedCourses : new ArrayList<>();
    }

    public List<Internship> getRecommendedInternships() {
        return recommendedInternships;
    }

    public void setRecommendedInternships(List<Internship> recommendedInternships) {
        this.recommendedInternships = (recommendedInternships != null) ? recommendedInternships : new ArrayList<>();
    }
}
