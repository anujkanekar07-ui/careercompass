package com.careercompass.engine;

import com.careercompass.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * =========================================================================
 * OOP PILLAR 2: POLYMORPHISM (INTERFACE IMPLEMENTATION)
 * =========================================================================
 * RuleBasedEngine implements RecommendationEngine using a deterministic,
 * weighted rule evaluation algorithm.
 *
 * Scoring Formula:
 * - Skill Match Weight:    50% (Overlap between student skills and career required skills,
 *                               factoring in proficiency levels)
 * - CGPA Threshold Weight: 25% (Academic eligibility vs career minimum CGPA)
 * - Interest Alignment:    25% (Domain interests & target dream career match)
 *
 * Total Score = (SkillScore * 0.50) + (CgpaScore * 0.25) + (InterestScore * 0.25)
 */
public class RuleBasedEngine implements RecommendationEngine {

    // Configurable algorithmic weights
    private static final double SKILL_WEIGHT = 0.50;
    private static final double CGPA_WEIGHT = 0.25;
    private static final double INTEREST_WEIGHT = 0.25;

    // Proficiency multiplier weights
    private static final double PROFICIENCY_ADVANCED = 1.00;
    private static final double PROFICIENCY_INTERMEDIATE = 0.85;
    private static final double PROFICIENCY_BEGINNER = 0.65;

    @Override
    public List<RecommendationResult> generateCareerRecommendations(Student student, List<CareerPath> allPaths) {
        List<RecommendationResult> results = new ArrayList<>();
        if (student == null || allPaths == null || allPaths.isEmpty()) {
            return results;
        }

        // Extract student skills and proficiency map
        Map<String, String> studentSkillProficiency = new HashMap<>();
        Set<String> studentSkillNamesLower = new HashSet<>();
        if (student.getSkills() != null) {
            for (Skill s : student.getSkills()) {
                if (s.getName() != null) {
                    String lower = s.getName().trim().toLowerCase();
                    studentSkillNamesLower.add(lower);
                    studentSkillProficiency.put(lower, s.getProficiencyLevel());
                }
            }
        }

        // Extract student interests
        Set<String> studentInterestsLower = new HashSet<>();
        if (student.getInterests() != null) {
            for (String interest : student.getInterests()) {
                if (interest != null) {
                    studentInterestsLower.add(interest.trim().toLowerCase());
                }
            }
        }
        String targetDomainLower = (student.getTargetDomain() != null) 
            ? student.getTargetDomain().trim().toLowerCase() 
            : "";

        // Evaluate each Career Path
        for (CareerPath path : allPaths) {
            List<String> matchedSkills = new ArrayList<>();
            List<String> gapSkills = new ArrayList<>();
            double weightedMatchedSkillPoints = 0.0;

            List<String> requiredSkills = path.getRequiredSkillNames();
            int totalRequired = requiredSkills.size();

            if (totalRequired > 0) {
                for (String reqSkill : requiredSkills) {
                    String reqLower = reqSkill.trim().toLowerCase();
                    if (studentSkillNamesLower.contains(reqLower)) {
                        matchedSkills.add(reqSkill);
                        String prof = studentSkillProficiency.getOrDefault(reqLower, "INTERMEDIATE");
                        if ("ADVANCED".equalsIgnoreCase(prof)) {
                            weightedMatchedSkillPoints += PROFICIENCY_ADVANCED;
                        } else if ("INTERMEDIATE".equalsIgnoreCase(prof)) {
                            weightedMatchedSkillPoints += PROFICIENCY_INTERMEDIATE;
                        } else {
                            weightedMatchedSkillPoints += PROFICIENCY_BEGINNER;
                        }
                    } else {
                        gapSkills.add(reqSkill);
                    }
                }
            }

            // 1. Calculate Skill Component (0 to 100)
            double rawSkillRatio = (totalRequired > 0) ? (weightedMatchedSkillPoints / totalRequired) * 100.0 : 50.0;
            double skillComponent = Math.min(100.0, rawSkillRatio);

            // 2. Calculate CGPA Component (0 to 100)
            double studentCgpa = student.getCgpa();
            double minCgpa = path.getMinCgpa();
            boolean isCgpaEligible = (studentCgpa >= minCgpa) || (studentCgpa == 0.0);
            double cgpaComponent;

            if (studentCgpa >= minCgpa) {
                // Meets cutoff
                cgpaComponent = 100.0;
                // Slight bonus if student significantly exceeds threshold
                if (studentCgpa >= 8.5 && minCgpa <= 7.0) {
                    cgpaComponent = 100.0;
                }
            } else if (studentCgpa > 0.0) {
                // Scaled penalty for being below cutoff
                cgpaComponent = Math.max(20.0, (studentCgpa / minCgpa) * 65.0);
            } else {
                // CGPA not filled yet
                cgpaComponent = 70.0;
            }

            // 3. Calculate Interest & Target Domain Component (0 to 100)
            double interestComponent = 30.0; // Base score
            String pathDomainLower = (path.getDomain() != null) ? path.getDomain().trim().toLowerCase() : "";
            String pathTitleLower = (path.getTitle() != null) ? path.getTitle().trim().toLowerCase() : "";

            if (!targetDomainLower.isEmpty() && (pathDomainLower.contains(targetDomainLower) || targetDomainLower.contains(pathDomainLower) || pathTitleLower.contains(targetDomainLower))) {
                interestComponent = 100.0;
            } else {
                for (String interest : studentInterestsLower) {
                    if (pathDomainLower.contains(interest) || interest.contains(pathDomainLower) || pathTitleLower.contains(interest)) {
                        interestComponent = Math.max(interestComponent, 90.0);
                    }
                }
            }

            // 4. Overall Weighted Score Calculation
            double overallScore = (skillComponent * SKILL_WEIGHT) +
                                  (cgpaComponent * CGPA_WEIGHT) +
                                  (interestComponent * INTEREST_WEIGHT);

            int finalMatchScore = (int) Math.round(overallScore);
            finalMatchScore = Math.max(10, Math.min(100, finalMatchScore));

            // Determine Match Fit Category
            String matchLevel;
            if (finalMatchScore >= 75) {
                matchLevel = "High Fit";
            } else if (finalMatchScore >= 48) {
                matchLevel = "Moderate Fit";
            } else {
                matchLevel = "Aspiring Track";
            }

            // Generate Human-Readable Reasoning
            double skillPct = (totalRequired > 0) ? Math.round((double) matchedSkills.size() / totalRequired * 100.0) : 0.0;
            StringBuilder reasoning = new StringBuilder();
            reasoning.append("Matched ").append(matchedSkills.size()).append(" of ").append(totalRequired)
                     .append(" core skills (").append((int) skillPct).append("%). ");

            if (studentCgpa > 0.0) {
                if (isCgpaEligible) {
                    reasoning.append("CGPA (").append(String.format("%.2f", studentCgpa))
                             .append(") satisfies the ").append(String.format("%.2f", minCgpa)).append(" minimum requirement. ");
                } else {
                    reasoning.append("Note: CGPA (").append(String.format("%.2f", studentCgpa))
                             .append(") is slightly below the ").append(String.format("%.2f", minCgpa)).append(" cutoff. ");
                }
            }

            if (interestComponent >= 80.0) {
                reasoning.append("Strongly aligns with your career interests and target domain.");
            } else {
                reasoning.append("Explore prerequisite bridging courses to strengthen your match.");
            }

            RecommendationResult res = new RecommendationResult(
                path,
                finalMatchScore,
                matchLevel,
                isCgpaEligible,
                matchedSkills,
                gapSkills,
                skillPct,
                reasoning.toString()
            );

            results.add(res);
        }

        // Sort descending by match score
        results.sort((a, b) -> Integer.compare(b.getMatchScore(), a.getMatchScore()));
        return results;
    }

    @Override
    public List<Course> recommendCoursesForGaps(Student student, List<String> skillGaps, List<Course> allCourses) {
        List<Course> recommendations = new ArrayList<>();
        if (allCourses == null || allCourses.isEmpty()) {
            return recommendations;
        }

        Set<String> gapLower = new HashSet<>();
        if (skillGaps != null) {
            for (String s : skillGaps) {
                if (s != null) gapLower.add(s.trim().toLowerCase());
            }
        }

        Set<Integer> addedIds = new HashSet<>();

        // Priority 1: Courses teaching missing gap skills
        for (Course course : allCourses) {
            boolean matchesGap = false;
            if (course.getPrimarySkill() != null && gapLower.contains(course.getPrimarySkill().toLowerCase())) {
                matchesGap = true;
            }
            for (String taughtSkill : course.getSkillTaughtNames()) {
                if (gapLower.contains(taughtSkill.toLowerCase())) {
                    matchesGap = true;
                    break;
                }
            }

            if (matchesGap && !addedIds.contains(course.getId())) {
                recommendations.add(course);
                addedIds.add(course.getId());
            }
        }

        // Priority 2: Fill remaining up to 6 courses matching student target domain
        if (recommendations.size() < 4 && student != null && student.getTargetDomain() != null) {
            String domain = student.getTargetDomain().toLowerCase();
            for (Course course : allCourses) {
                if (!addedIds.contains(course.getId()) &&
                    (course.getDomain().toLowerCase().contains(domain) || domain.contains(course.getDomain().toLowerCase()))) {
                    recommendations.add(course);
                    addedIds.add(course.getId());
                    if (recommendations.size() >= 6) break;
                }
            }
        }

        // Priority 3: Fallback top rated courses
        if (recommendations.isEmpty()) {
            for (Course course : allCourses) {
                if (!addedIds.contains(course.getId())) {
                    recommendations.add(course);
                    addedIds.add(course.getId());
                    if (recommendations.size() >= 4) break;
                }
            }
        }

        return recommendations;
    }

    @Override
    public List<Internship> recommendEligibleInternships(Student student, List<CareerPath> topPaths, List<Internship> allInternships) {
        List<Internship> recommendations = new ArrayList<>();
        if (allInternships == null || allInternships.isEmpty()) {
            return recommendations;
        }

        double studentCgpa = (student != null) ? student.getCgpa() : 0.0;
        Set<String> topDomains = new HashSet<>();
        Set<String> studentSkills = new HashSet<>();

        if (student != null && student.getSkills() != null) {
            for (Skill s : student.getSkills()) {
                if (s.getName() != null) studentSkills.add(s.getName().toLowerCase());
            }
        }

        if (topPaths != null) {
            for (CareerPath cp : topPaths) {
                if (cp.getDomain() != null) topDomains.add(cp.getDomain().toLowerCase());
            }
        }

        Set<Integer> addedIds = new HashSet<>();

        // Match internships where CGPA is eligible and skills or domain align
        for (Internship intern : allInternships) {
            boolean cgpaOk = (studentCgpa == 0.0) || (studentCgpa >= intern.getMinCgpa() - 0.2); // slight leeway for near cutoffs
            boolean domainMatch = topDomains.contains(intern.getDomain().toLowerCase()) ||
                                  (student != null && student.getTargetDomain() != null &&
                                   intern.getDomain().toLowerCase().contains(student.getTargetDomain().toLowerCase()));

            boolean skillMatch = false;
            for (String req : intern.getRequiredSkillNames()) {
                if (studentSkills.contains(req.toLowerCase())) {
                    skillMatch = true;
                    break;
                }
            }

            if (cgpaOk && (domainMatch || skillMatch) && !addedIds.contains(intern.getId())) {
                recommendations.add(intern);
                addedIds.add(intern.getId());
            }
        }

        // If few found, add other available internships
        if (recommendations.size() < 3) {
            for (Internship intern : allInternships) {
                if (!addedIds.contains(intern.getId())) {
                    recommendations.add(intern);
                    addedIds.add(intern.getId());
                    if (recommendations.size() >= 5) break;
                }
            }
        }

        return recommendations;
    }

    @Override
    public Map<String, Object> performComprehensiveAnalysis(Student student,
                                                           List<CareerPath> allPaths,
                                                           List<Course> allCourses,
                                                           List<Internship> allInternships) {
        Map<String, Object> analysis = new HashMap<>();

        // 1. Generate Career Recommendations
        List<RecommendationResult> careerRecs = generateCareerRecommendations(student, allPaths);
        analysis.put("careerRecommendations", careerRecs);

        // 2. Identify aggregate top gap skills from top 3 career paths
        Set<String> aggregateGapSkills = new LinkedHashSet<>();
        List<CareerPath> topPaths = new ArrayList<>();
        int count = 0;
        for (RecommendationResult rec : careerRecs) {
            topPaths.add(rec.getCareerPath());
            aggregateGapSkills.addAll(rec.getGapSkills());
            count++;
            if (count >= 3) break;
        }

        // Attach specific courses and internships into each top recommendation result
        for (RecommendationResult rec : careerRecs) {
            List<Course> pathCourses = recommendCoursesForGaps(student, rec.getGapSkills(), allCourses);
            List<CareerPath> singlePathList = Collections.singletonList(rec.getCareerPath());
            List<Internship> pathInternships = recommendEligibleInternships(student, singlePathList, allInternships);

            rec.setRecommendedCourses(pathCourses.stream().limit(3).collect(Collectors.toList()));
            rec.setRecommendedInternships(pathInternships.stream().limit(3).collect(Collectors.toList()));
        }

        // 3. Recommended Courses to bridge gaps overall
        List<Course> gapCourses = recommendCoursesForGaps(student, new ArrayList<>(aggregateGapSkills), allCourses);
        analysis.put("recommendedCourses", gapCourses);

        // 4. Recommended Internships
        List<Internship> eligibleInternships = recommendEligibleInternships(student, topPaths, allInternships);
        analysis.put("recommendedInternships", eligibleInternships);

        // 5. High-level Summary
        analysis.put("topCareerTitle", !careerRecs.isEmpty() ? careerRecs.get(0).getCareerPath().getTitle() : "Explore Careers");
        analysis.put("topMatchScore", !careerRecs.isEmpty() ? careerRecs.get(0).getMatchScore() : 0);
        analysis.put("totalGapSkillsCount", aggregateGapSkills.size());
        analysis.put("aggregateGapSkills", new ArrayList<>(aggregateGapSkills));

        return analysis;
    }
}
