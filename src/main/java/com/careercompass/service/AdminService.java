package com.careercompass.service;

import com.careercompass.dao.CareerPathDAO;
import com.careercompass.dao.CourseDAO;
import com.careercompass.dao.InternshipDAO;
import com.careercompass.dao.UserDAO;
import com.careercompass.engine.RecommendationEngine;
import com.careercompass.engine.RuleBasedEngine;
import com.careercompass.model.*;

import java.util.*;

/**
 * Service providing administrative functions, institutional career analytics,
 * student report summaries, and catalog curation.
 */
public class AdminService {

    private final UserDAO userDAO;
    private final CareerPathDAO careerPathDAO;
    private final CourseDAO courseDAO;
    private final InternshipDAO internshipDAO;
    private final RecommendationEngine recommendationEngine;

    public AdminService() {
        this.userDAO = new UserDAO();
        this.careerPathDAO = new CareerPathDAO();
        this.courseDAO = new CourseDAO();
        this.internshipDAO = new InternshipDAO();
        this.recommendationEngine = new RuleBasedEngine();
    }

    /**
     * Aggregates platform-wide metrics and trends.
     */
    public Map<String, Object> getSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        List<Student> students = userDAO.getAllStudents();
        List<CareerPath> paths = careerPathDAO.getAllCareerPaths();
        List<Course> courses = courseDAO.getAllCourses();
        List<Internship> internships = internshipDAO.getAllInternships();
        List<Application> applications = internshipDAO.getAllApplications();

        double totalCgpa = 0.0;
        int cgpaCount = 0;
        for (Student s : students) {
            if (s.getCgpa() > 0.0) {
                totalCgpa += s.getCgpa();
                cgpaCount++;
            }
        }
        double avgCgpa = (cgpaCount > 0) ? Math.round((totalCgpa / cgpaCount) * 100.0) / 100.0 : 0.0;

        metrics.put("totalStudents", students.size());
        metrics.put("totalCareerPaths", paths.size());
        metrics.put("totalCourses", courses.size());
        metrics.put("totalInternships", internships.size());
        metrics.put("totalApplications", applications.size());
        metrics.put("averageStudentCgpa", avgCgpa);

        return metrics;
    }

    /**
     * Generates a summary audit list of all students with their top career matches.
     */
    public List<Map<String, Object>> getStudentSummaryReports() {
        List<Map<String, Object>> reports = new ArrayList<>();
        List<Student> students = userDAO.getAllStudents();
        List<CareerPath> paths = careerPathDAO.getAllCareerPaths();

        for (Student s : students) {
            Map<String, Object> report = new HashMap<>();
            report.put("id", s.getId());
            report.put("fullName", s.getFullName());
            report.put("email", s.getEmail());
            report.put("major", s.getMajor());
            report.put("cgpa", s.getCgpa());
            report.put("targetDomain", s.getTargetDomain());
            report.put("skillsCount", s.getSkills().size());
            report.put("skillNames", s.getSkillNames());

            // Run recommendation for student
            List<RecommendationResult> recs = recommendationEngine.generateCareerRecommendations(s, paths);
            if (!recs.isEmpty()) {
                RecommendationResult top = recs.get(0);
                report.put("topMatchCareer", top.getCareerPath().getTitle());
                report.put("topMatchScore", top.getMatchScore());
                report.put("topMatchLevel", top.getMatchLevel());
            } else {
                report.put("topMatchCareer", "N/A");
                report.put("topMatchScore", 0);
                report.put("topMatchLevel", "N/A");
            }

            reports.add(report);
        }

        return reports;
    }

    public boolean addCareerPath(CareerPath path) {
        return careerPathDAO.createCareerPath(path);
    }

    public boolean deleteCareerPath(int id) {
        return careerPathDAO.deleteCareerPath(id);
    }

    public boolean addCourse(Course course) {
        return courseDAO.createCourse(course);
    }

    public boolean deleteCourse(int id) {
        return courseDAO.deleteCourse(id);
    }

    public boolean addInternship(Internship internship) {
        return internshipDAO.createInternship(internship);
    }

    public boolean deleteInternship(int id) {
        return internshipDAO.deleteInternship(id);
    }
}
