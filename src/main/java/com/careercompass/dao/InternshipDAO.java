package com.careercompass.dao;

import com.careercompass.config.DatabaseConfig;
import com.careercompass.model.Application;
import com.careercompass.model.Internship;
import com.careercompass.model.Skill;

import java.sql.*;
import java.util.*;
import java.util.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Data Access Object for Internships and Student Applications.
 */
public class InternshipDAO {

    private static final Map<Integer, Internship> internshipStore = new ConcurrentHashMap<>();
    private static final Map<Integer, List<Application>> applicationStore = new ConcurrentHashMap<>();
    private static final AtomicInteger idSeq = new AtomicInteger(25);
    private static final AtomicInteger appSeq = new AtomicInteger(10);

    static {
        seedInternships();
    }

    private static void seedInternships() {
        addInternship(1, "Google", "Software Engineering Intern (Enterprise & Cloud)", "Software Engineering", "Mountain View, CA / Hybrid", "$8,500 / mo", 7.50, 12, "2026-11-30", "Join Google engineering teams building world-scale backend infrastructure, cloud computing engines, and developer tooling in Java and Go.", "https://careers.google.com/jobs/results/", Arrays.asList("Java", "Go", "SQL", "Git"));
        addInternship(2, "Microsoft", "Cloud Infrastructure & DevOps Intern", "Cloud & Infrastructure", "Redmond, WA / Remote", "$7,800 / mo", 7.20, 12, "2026-12-15", "Work with Azure core teams to automate cloud deployments, container orchestration with Kubernetes, and observability tooling.", "https://careers.microsoft.com/", Arrays.asList("AWS", "Azure", "Docker", "Kubernetes", "Linux"));
        addInternship(3, "Amazon", "Data Science & Machine Learning Intern", "Data & AI", "Seattle, WA / Hybrid", "$8,000 / mo", 7.80, 14, "2026-11-20", "Develop machine learning forecasting algorithms, recommendation engines, and customer behavioral models using Python and PyTorch.", "https://www.amazon.jobs/", Arrays.asList("Python", "PyTorch", "Data Analysis", "SQL"));
        addInternship(4, "Netflix", "UI & Frontend Platform Engineering Intern", "Software Engineering", "Los Gatos, CA / Remote", "$8,200 / mo", 7.00, 12, "2026-12-01", "Build high-performance web experiences with React, TypeScript, and state-of-the-art UI animation libraries seen by 250M+ global users.", "https://jobs.netflix.com/", Arrays.asList("React", "JavaScript", "TypeScript", "HTML/CSS"));
        addInternship(5, "Uber", "Systems & High-Concurrency Backend Intern", "Software Engineering", "San Francisco, CA / Hybrid", "$8,400 / mo", 7.60, 12, "2026-12-10", "Architect real-time trip dispatch services, distributed caching, and microservices in Go and Java processing millions of requests per second.", "https://www.uber.com/us/en/careers/", Arrays.asList("Go", "Java", "Docker", "PostgreSQL"));
        addInternship(6, "Adobe", "Creative Cloud UI/UX Design Intern", "Design & Product", "San Jose, CA / Hybrid", "$6,500 / mo", 6.50, 10, "2026-12-25", "Conduct user research studies, design interactive design system components in Figma, and prototype innovative design software interfaces.", "https://www.adobe.com/careers.html", Arrays.asList("UI/UX Design", "Figma", "HTML/CSS"));
        addInternship(7, "CrowdStrike", "Cybersecurity Threat Detection & Defense Intern", "Security", "Austin, TX / Remote", "$7,200 / mo", 7.00, 12, "2026-12-05", "Analyze endpoint telemetry, investigate emerging security vulnerabilities, and build automated threat detection playbooks in Python and Linux.", "https://www.crowdstrike.com/careers/", Arrays.asList("Cybersecurity Basics", "Linux", "Python"));
        addInternship(8, "Salesforce", "Full Stack Cloud Applications Intern", "Software Engineering", "San Francisco, CA / Hybrid", "$7,500 / mo", 6.80, 12, "2026-12-18", "Develop enterprise CRM features with Java, Spring Boot microservices, modern JavaScript web components, and relational data stores.", "https://www.salesforce.com/company/careers/", Arrays.asList("Java", "Spring Boot", "SQL", "JavaScript"));
        addInternship(9, "Spotify", "Mobile Client & Recommendations Intern", "Software Engineering", "New York, NY / Hybrid", "$7,600 / mo", 7.00, 12, "2026-11-25", "Enhance music streaming client applications, audio caching mechanisms, and personalized playlist discovery interfaces.", "https://www.lifeatspotify.com/", Arrays.asList("JavaScript", "TypeScript", "React", "Java"));
        addInternship(10, "Goldman Sachs", "Quantitative Data & Analytics Intern", "Data & AI", "New York, NY / On-site", "$8,600 / mo", 8.20, 10, "2026-11-15", "Build mathematical statistical models, risk analytics pipelines, and quantitative trading tools using SQL, Python, and C++.", "https://www.goldmansachs.com/careers/", Arrays.asList("SQL", "Python", "C++", "Data Analysis"));

        // Seed Alex's applications (Student ID: 1)
        List<Application> alexApps = new ArrayList<>();
        Application a1 = new Application(1, 1, 1, "APPLIED", new Date(), "Submitted resume and portfolio linking GitHub project CP2.");
        a1.setInternship(internshipStore.get(1));
        alexApps.add(a1);
        Application a2 = new Application(2, 1, 8, "UNDER_REVIEW", new Date(), "Completed initial technical screening round.");
        a2.setInternship(internshipStore.get(8));
        alexApps.add(a2);
        applicationStore.put(1, alexApps);
    }

    private static void addInternship(int id, String company, String role, String domain, String loc,
                                      String stipend, double minCgpa, int duration, String deadline, String desc, String url, List<String> skills) {
        Internship intern = new Internship(id, company, role, domain, loc, stipend, minCgpa, duration, deadline, desc, url);
        for (String s : skills) {
            intern.addRequiredSkill(new Skill(0, s, domain));
        }
        internshipStore.put(id, intern);
    }

    public List<Internship> getAllInternships() {
        if (DatabaseConfig.isMySqlConnected()) {
            List<Internship> dbList = loadFromDatabase();
            if (!dbList.isEmpty()) return dbList;
        }
        return new ArrayList<>(internshipStore.values());
    }

    public Internship getInternshipById(int id) {
        return internshipStore.get(id);
    }

    public synchronized boolean createInternship(Internship internship) {
        if (internship == null) return false;
        int newId = idSeq.incrementAndGet();
        internship.setId(newId);
        internshipStore.put(newId, internship);
        return true;
    }

    public synchronized boolean deleteInternship(int id) {
        return internshipStore.remove(id) != null;
    }

    public synchronized boolean applyInternship(int studentId, int internshipId, String notes) {
        List<Application> list = applicationStore.computeIfAbsent(studentId, k -> new ArrayList<>());
        for (Application a : list) {
            if (a.getInternshipId() == internshipId) {
                return false; // Already applied
            }
        }
        int newAppId = appSeq.incrementAndGet();
        Application app = new Application(newAppId, studentId, internshipId, "APPLIED", new Date(), notes);
        app.setInternship(getInternshipById(internshipId));
        list.add(app);
        return true;
    }

    public List<Application> getStudentApplications(int studentId) {
        List<Application> list = applicationStore.getOrDefault(studentId, new ArrayList<>());
        for (Application a : list) {
            if (a.getInternship() == null) {
                a.setInternship(getInternshipById(a.getInternshipId()));
            }
        }
        return list;
    }

    public List<Application> getAllApplications() {
        List<Application> all = new ArrayList<>();
        for (List<Application> list : applicationStore.values()) {
            for (Application a : list) {
                if (a.getInternship() == null) {
                    a.setInternship(getInternshipById(a.getInternshipId()));
                }
                all.add(a);
            }
        }
        return all;
    }

    private List<Internship> loadFromDatabase() {
        List<Internship> list = new ArrayList<>();
        String sql = "SELECT * FROM internships ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Internship i = new Internship(
                    rs.getInt("id"),
                    rs.getString("company"),
                    rs.getString("role_title"),
                    rs.getString("domain"),
                    rs.getString("location"),
                    rs.getString("stipend_monthly"),
                    rs.getDouble("min_cgpa"),
                    rs.getInt("duration_weeks"),
                    rs.getString("deadline"),
                    rs.getString("description"),
                    rs.getString("apply_url")
                );
                list.add(i);
            }
        } catch (SQLException e) {
            System.err.println("[InternshipDAO] loadFromDatabase error: " + e.getMessage());
        }
        return list;
    }
}
