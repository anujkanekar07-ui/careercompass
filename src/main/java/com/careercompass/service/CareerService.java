package com.careercompass.service;

import com.careercompass.dao.CareerPathDAO;
import com.careercompass.dao.CourseDAO;
import com.careercompass.dao.InternshipDAO;
import com.careercompass.dao.SkillDAO;
import com.careercompass.model.CareerPath;
import com.careercompass.model.Course;
import com.careercompass.model.Internship;
import com.careercompass.model.Skill;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service managing catalog browsing, searches, and filters for career tracks,
 * courses, and internship postings.
 */
public class CareerService {

    private final CareerPathDAO careerPathDAO;
    private final CourseDAO courseDAO;
    private final InternshipDAO internshipDAO;
    private final SkillDAO skillDAO;

    public CareerService() {
        this.careerPathDAO = new CareerPathDAO();
        this.courseDAO = new CourseDAO();
        this.internshipDAO = new InternshipDAO();
        this.skillDAO = new SkillDAO();
    }

    public List<CareerPath> getAllCareerPaths(String query, String domain) {
        List<CareerPath> paths = careerPathDAO.getAllCareerPaths();
        return paths.stream()
            .filter(p -> {
                boolean matchQuery = (query == null || query.trim().isEmpty()) ||
                    p.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    p.getDescription().toLowerCase().contains(query.toLowerCase());
                boolean matchDomain = (domain == null || domain.trim().isEmpty() || domain.equalsIgnoreCase("ALL")) ||
                    p.getDomain().equalsIgnoreCase(domain.trim());
                return matchQuery && matchDomain;
            })
            .collect(Collectors.toList());
    }

    public List<Course> getAllCourses(String query, String domain, String difficulty) {
        List<Course> courses = courseDAO.getAllCourses();
        return courses.stream()
            .filter(c -> {
                boolean matchQuery = (query == null || query.trim().isEmpty()) ||
                    c.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                    c.getProvider().toLowerCase().contains(query.toLowerCase()) ||
                    c.getPrimarySkill().toLowerCase().contains(query.toLowerCase());
                boolean matchDomain = (domain == null || domain.trim().isEmpty() || domain.equalsIgnoreCase("ALL")) ||
                    c.getDomain().equalsIgnoreCase(domain.trim());
                boolean matchDiff = (difficulty == null || difficulty.trim().isEmpty() || difficulty.equalsIgnoreCase("ALL")) ||
                    c.getDifficulty().equalsIgnoreCase(difficulty.trim());
                return matchQuery && matchDomain && matchDiff;
            })
            .collect(Collectors.toList());
    }

    public List<Internship> getAllInternships(String query, String domain, Double maxMinCgpa) {
        List<Internship> interns = internshipDAO.getAllInternships();
        return interns.stream()
            .filter(i -> {
                boolean matchQuery = (query == null || query.trim().isEmpty()) ||
                    i.getCompany().toLowerCase().contains(query.toLowerCase()) ||
                    i.getRoleTitle().toLowerCase().contains(query.toLowerCase()) ||
                    i.getLocation().toLowerCase().contains(query.toLowerCase());
                boolean matchDomain = (domain == null || domain.trim().isEmpty() || domain.equalsIgnoreCase("ALL")) ||
                    i.getDomain().equalsIgnoreCase(domain.trim());
                boolean matchCgpa = (maxMinCgpa == null || maxMinCgpa == 0.0) ||
                    (i.getMinCgpa() <= maxMinCgpa);
                return matchQuery && matchDomain && matchCgpa;
            })
            .collect(Collectors.toList());
    }

    public List<Skill> getAllSkills() {
        return skillDAO.getAllSkills();
    }
}
