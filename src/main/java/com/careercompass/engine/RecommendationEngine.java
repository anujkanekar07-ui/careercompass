package com.careercompass.engine;

import com.careercompass.model.CareerPath;
import com.careercompass.model.Course;
import com.careercompass.model.Internship;
import com.careercompass.model.RecommendationResult;
import com.careercompass.model.Student;

import java.util.List;
import java.util.Map;

/**
 * =========================================================================
 * OOP PILLAR 1: ABSTRACTION & INTERFACES
 * =========================================================================
 * RecommendationEngine defines the formal contract for generating career
 * advisory recommendations, gap analyses, and tailored educational roadmaps.
 *
 * Implementations can use rule-based logic, scoring weights, or future ML models.
 */
public interface RecommendationEngine {

    /**
     * Evaluates a student against all available career pathways and returns
     * ranked recommendation results with match percentages and gap skills.
     */
    List<RecommendationResult> generateCareerRecommendations(Student student, List<CareerPath> allPaths);

    /**
     * Identifies and returns recommended courses from the catalog that directly
     * bridge the student's missing prerequisite skills.
     */
    List<Course> recommendCoursesForGaps(Student student, List<String> skillGaps, List<Course> allCourses);

    /**
     * Finds internship openings for which the student is academically eligible
     * and whose requirements align with their top career tracks.
     */
    List<Internship> recommendEligibleInternships(Student student, List<CareerPath> topPaths, List<Internship> allInternships);

    /**
     * Performs an all-in-one comprehensive career analysis, generating
     * recommendations, roadmaps, course bridging, and internship matches.
     */
    Map<String, Object> performComprehensiveAnalysis(Student student,
                                                     List<CareerPath> allPaths,
                                                     List<Course> allCourses,
                                                     List<Internship> allInternships);
}
