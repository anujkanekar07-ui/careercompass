package com.careercompass.service;

import com.careercompass.dao.CareerPathDAO;
import com.careercompass.dao.CourseDAO;
import com.careercompass.dao.InternshipDAO;
import com.careercompass.dao.UserDAO;
import com.careercompass.engine.RecommendationEngine;
import com.careercompass.engine.RuleBasedEngine;
import com.careercompass.model.*;
import com.careercompass.util.ValidationUtil;

import java.util.*;

/**
 * Service managing student profile updates, skill configurations,
 * career path recommendation engine invocations, course enrollments,
 * and internship applications.
 */
public class StudentService {

    private final UserDAO userDAO;
    private final CareerPathDAO careerPathDAO;
    private final CourseDAO courseDAO;
    private final InternshipDAO internshipDAO;
    
    // POLYMORPHISM & ABSTRACTION: Decoupled interface reference
    private final RecommendationEngine recommendationEngine;

    public StudentService() {
        this.userDAO = new UserDAO();
        this.careerPathDAO = new CareerPathDAO();
        this.courseDAO = new CourseDAO();
        this.internshipDAO = new InternshipDAO();
        this.recommendationEngine = new RuleBasedEngine();
    }

    public StudentService(UserDAO userDAO, CareerPathDAO careerPathDAO, CourseDAO courseDAO,
                          InternshipDAO internshipDAO, RecommendationEngine engine) {
        this.userDAO = userDAO;
        this.careerPathDAO = careerPathDAO;
        this.courseDAO = courseDAO;
        this.internshipDAO = internshipDAO;
        this.recommendationEngine = engine;
    }

    /**
     * Updates student profile information (CGPA, major, year, target domain, bio, skills).
     */
    public Map<String, Object> updateProfile(Student student, double cgpa, String major, String yearOfStudy,
                                            String targetDomain, String bio, List<Map<String, String>> skillsData,
                                            List<String> interests) {
        Map<String, Object> result = new HashMap<>();

        if (student == null) {
            result.put("success", false);
            result.put("message", "Invalid student session.");
            return result;
        }

        if (!ValidationUtil.isValidCgpa(cgpa)) {
            result.put("success", false);
            result.put("message", "CGPA must be between 0.00 and 10.00.");
            return result;
        }

        // Apply encapsulated changes
        student.setCgpa(cgpa);
        student.setMajor(major);
        student.setYearOfStudy(yearOfStudy);
        student.setTargetDomain(targetDomain);
        student.setBio(bio);

        // Update skills
        if (skillsData != null) {
            List<Skill> newSkills = new ArrayList<>();
            for (Map<String, String> sMap : skillsData) {
                String name = sMap.get("name");
                String prof = sMap.getOrDefault("proficiency", "INTERMEDIATE");
                String cat = sMap.getOrDefault("category", "Language");
                if (name != null && !name.trim().isEmpty()) {
                    newSkills.add(new Skill(0, name.trim(), cat, prof));
                }
            }
            student.setSkills(newSkills);
        }

        // Update interests
        if (interests != null) {
            student.setInterests(interests);
        }

        boolean updated = userDAO.updateStudentProfile(student);
        if (updated) {
            result.put("success", true);
            result.put("message", "Profile updated successfully!");
            result.put("student", student);
            result.put("dashboardSummary", student.getDashboardSummary());
        } else {
            result.put("success", false);
            result.put("message", "Failed to update profile.");
        }

        return result;
    }

    /**
     * Generates comprehensive personalized career recommendation report,
     * skill gap analysis, and tailored course/internship roadmaps.
     */
    public Map<String, Object> getRecommendations(Student student) {
        List<CareerPath> allPaths = careerPathDAO.getAllCareerPaths();
        List<Course> allCourses = courseDAO.getAllCourses();
        List<Internship> allInternships = internshipDAO.getAllInternships();

        // Delegate to polymorphic recommendation engine
        return recommendationEngine.performComprehensiveAnalysis(student, allPaths, allCourses, allInternships);
    }

    /**
     * Enrolls the student in a recommended course.
     */
    public Map<String, Object> enrollCourse(int studentId, int courseId) {
        Map<String, Object> res = new HashMap<>();
        boolean success = courseDAO.enrollCourse(studentId, courseId);
        if (success) {
            res.put("success", true);
            res.put("message", "Successfully enrolled in course!");
        } else {
            res.put("success", false);
            res.put("message", "You are already enrolled in this course.");
        }
        return res;
    }

    /**
     * Applies for an internship opening.
     */
    public Map<String, Object> applyInternship(int studentId, int internshipId, String notes) {
        Map<String, Object> res = new HashMap<>();
        boolean success = internshipDAO.applyInternship(studentId, internshipId, notes);
        if (success) {
            res.put("success", true);
            res.put("message", "Application submitted successfully!");
        } else {
            res.put("success", false);
            res.put("message", "You have already applied for this opening.");
        }
        return res;
    }

    /**
     * Fetches current student's active enrollments and applications.
     */
    public Map<String, Object> getStudentActivities(int studentId) {
        Map<String, Object> data = new HashMap<>();
        data.put("enrollments", courseDAO.getStudentEnrollments(studentId));
        data.put("applications", internshipDAO.getStudentApplications(studentId));
        return data;
    }
}
