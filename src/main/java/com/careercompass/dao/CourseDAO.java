package com.careercompass.dao;

import com.careercompass.config.DatabaseConfig;
import com.careercompass.model.Course;
import com.careercompass.model.Enrollment;
import com.careercompass.model.Skill;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Data Access Object for Courses and Student Enrollments.
 */
public class CourseDAO {

    private static final Map<Integer, Course> courseStore = new ConcurrentHashMap<>();
    private static final Map<Integer, List<Enrollment>> enrollmentStore = new ConcurrentHashMap<>();
    private static final AtomicInteger idSeq = new AtomicInteger(25);
    private static final AtomicInteger enrollSeq = new AtomicInteger(10);

    static {
        seedCourses();
    }

    private static void seedCourses() {
        addCourse(1, "Spring Boot 3 & Microservices Architecture", "Udemy / Chad Darby", "Software Engineering", "Spring Boot", "INTERMEDIATE", 32, 4.9, "https://www.udemy.com/course/spring-hibernate-tutorial/", "Build production enterprise applications with Spring Boot 3, Spring Data JPA, REST APIs, Security, and Microservice architectures.", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=300&auto=format&fit=crop&q=80", Arrays.asList("Spring Boot", "Java", "SQL"));
        addCourse(2, "Complete Python Data Science & ML Masterclass", "Coursera / DeepLearning.AI", "Data & AI", "Python", "BEGINNER", 45, 4.8, "https://www.coursera.org/learn/python-for-applied-data-science-ai", "Master Python from basics to advanced data manipulation, Pandas, NumPy, Scikit-Learn, and statistical model evaluation.", "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=300&auto=format&fit=crop&q=80", Arrays.asList("Python", "Data Analysis", "Scikit-Learn"));
        addCourse(3, "Modern React with Redux Toolkit & TypeScript", "Stephen Grider / Udemy", "Software Engineering", "React", "INTERMEDIATE", 38, 4.9, "https://www.udemy.com/course/react-redux/", "Master React 18, Hooks, Custom Hooks, Redux Toolkit query, TypeScript integrations, and enterprise frontend state management.", "https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=300&auto=format&fit=crop&q=80", Arrays.asList("React", "JavaScript", "TypeScript", "HTML/CSS"));
        addCourse(4, "Docker & Kubernetes: The Complete Practical Guide", "Academind / Maximilian", "Cloud & Infrastructure", "Docker", "INTERMEDIATE", 24, 4.9, "https://www.udemy.com/course/docker-kubernetes-the-practical-guide/", "Learn Docker from ground up, multi-container compose, Kubernetes cluster orchestration, deployments, and CI/CD pipelines.", "https://images.unsplash.com/photo-1605745341112-85968b19335b?w=300&auto=format&fit=crop&q=80", Arrays.asList("Docker", "Kubernetes", "Linux"));
        addCourse(5, "AWS Certified Solutions Architect Associate", "A Cloud Guru / Stephane Maarek", "Cloud & Infrastructure", "AWS", "INTERMEDIATE", 28, 4.9, "https://www.udemy.com/course/aws-certified-solutions-architect-associate-saa-c03/", "In-depth coverage of Amazon EC2, S3, RDS, Lambda, VPC, IAM, and high-availability architecture patterns.", "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=300&auto=format&fit=crop&q=80", Arrays.asList("AWS", "Cloud"));
        addCourse(6, "Complete SQL Database Design & Query Optimization", "edX / Stanford Online", "Database", "SQL", "BEGINNER", 18, 4.7, "https://www.edx.org/learn/relational-databases", "Understand relational database normal forms, complex joins, indexing, window functions, and transaction ACID properties.", "https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=300&auto=format&fit=crop&q=80", Arrays.asList("SQL", "PostgreSQL"));
        addCourse(7, "Deep Learning Specialization with PyTorch", "DeepLearning.AI / Andrew Ng", "Data & AI", "PyTorch", "ADVANCED", 50, 4.9, "https://www.coursera.org/specializations/deep-learning", "Learn Convolutional Neural Networks, Transformers, LLM foundations, and optimization strategies using PyTorch.", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=300&auto=format&fit=crop&q=80", Arrays.asList("PyTorch", "TensorFlow", "Data Analysis"));
        addCourse(8, "CompTIA Security+ Practical Cybersecurity Bootcamp", "Cybrary / Jason Dion", "Security", "Cybersecurity Basics", "BEGINNER", 30, 4.8, "https://www.cybrary.it/course/comptia-security-plus", "Master cybersecurity principles, network threat vector identification, cryptography, risk mitigation, and security compliance.", "https://images.unsplash.com/photo-1563986768609-322da13575f3?w=300&auto=format&fit=crop&q=80", Arrays.asList("Cybersecurity Basics", "Linux"));
        addCourse(9, "UI/UX Design Masterclass: Wireframe to Figma Prototype", "DesignCode / Meng To", "Design & Product", "Figma", "BEGINNER", 20, 4.8, "https://designcode.io/figma-handbook", "Design modern responsive UI components, interactive clickable prototypes, design systems, and auto-layout interfaces in Figma.", "https://images.unsplash.com/photo-1581291518655-9523c932edcf?w=300&auto=format&fit=crop&q=80", Arrays.asList("UI/UX Design", "Figma"));
        addCourse(10, "Go (Golang): The Complete Developer Guide", "Stephen Grider", "Software Engineering", "Go", "INTERMEDIATE", 22, 4.8, "https://www.udemy.com/course/go-the-complete-developers-guide/", "Master Go concurrency with Goroutines and Channels, structural typing, interfaces, and building high-speed network services.", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300&auto=format&fit=crop&q=80", Arrays.asList("Go", "Docker", "Linux"));
        addCourse(11, "Ethical Hacking & Penetration Testing Hands-On", "TCM Security / Heath Adams", "Security", "Penetration Testing", "ADVANCED", 35, 4.9, "https://academy.tcm-sec.com/p/practical-ethical-hacking-the-complete-course", "Hands-on practical exploitation, reconnaissance, active directory attacks, privilege escalation, and vulnerability reporting.", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300&auto=format&fit=crop&q=80", Arrays.asList("Penetration Testing", "Linux", "Cybersecurity Basics"));
        addCourse(12, "Linux Administration & Bash Shell Scripting", "Linux Foundation / edX", "Cloud & Infrastructure", "Linux", "BEGINNER", 16, 4.7, "https://www.edx.org/learn/linux", "Command line fluency, file system permissions, process control, system monitoring, and automated Bash scripting.", "https://images.unsplash.com/photo-1629654297299-c8506221ca97?w=300&auto=format&fit=crop&q=80", Arrays.asList("Linux", "Git"));

        // Seed Alex's enrollments (Student ID: 1)
        List<Enrollment> alexEnrollments = new ArrayList<>();
        Enrollment e1 = new Enrollment(1, 1, 1, "IN_PROGRESS", 45, new java.util.Date(), null);
        e1.setCourse(courseStore.get(1));
        alexEnrollments.add(e1);
        Enrollment e2 = new Enrollment(2, 1, 4, "ENROLLED", 10, new java.util.Date(), null);
        e2.setCourse(courseStore.get(4));
        alexEnrollments.add(e2);
        enrollmentStore.put(1, alexEnrollments);
    }

    private static void addCourse(int id, String title, String provider, String domain, String primarySkill,
                                  String difficulty, int duration, double rating, String url, String desc, String img, List<String> skills) {
        Course c = new Course(id, title, provider, domain, primarySkill, difficulty, duration, rating, url, desc, img);
        for (String s : skills) {
            c.addSkillTaught(new Skill(0, s, domain));
        }
        courseStore.put(id, c);
    }

    public List<Course> getAllCourses() {
        if (DatabaseConfig.isMySqlConnected()) {
            List<Course> dbList = loadFromDatabase();
            if (!dbList.isEmpty()) return dbList;
        }
        return new ArrayList<>(courseStore.values());
    }

    public Course getCourseById(int id) {
        return courseStore.get(id);
    }

    public synchronized boolean createCourse(Course course) {
        if (course == null) return false;
        int newId = idSeq.incrementAndGet();
        course.setId(newId);
        courseStore.put(newId, course);
        return true;
    }

    public synchronized boolean deleteCourse(int id) {
        return courseStore.remove(id) != null;
    }

    public synchronized boolean enrollCourse(int studentId, int courseId) {
        List<Enrollment> list = enrollmentStore.computeIfAbsent(studentId, k -> new ArrayList<>());
        for (Enrollment e : list) {
            if (e.getCourseId() == courseId) {
                return false; // Already enrolled
            }
        }
        int newEnrollId = enrollSeq.incrementAndGet();
        Enrollment en = new Enrollment(newEnrollId, studentId, courseId, "ENROLLED", 0, new java.util.Date(), null);
        en.setCourse(getCourseById(courseId));
        list.add(en);
        return true;
    }

    public List<Enrollment> getStudentEnrollments(int studentId) {
        List<Enrollment> list = enrollmentStore.getOrDefault(studentId, new ArrayList<>());
        // Refresh course references
        for (Enrollment e : list) {
            if (e.getCourse() == null) {
                e.setCourse(getCourseById(e.getCourseId()));
            }
        }
        return list;
    }

    private List<Course> loadFromDatabase() {
        List<Course> list = new ArrayList<>();
        String sql = "SELECT * FROM courses ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Course c = new Course(
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("provider"),
                    rs.getString("domain"),
                    rs.getString("primary_skill"),
                    rs.getString("difficulty"),
                    rs.getInt("duration_hours"),
                    rs.getDouble("rating"),
                    rs.getString("url"),
                    rs.getString("description"),
                    rs.getString("image_url")
                );
                list.add(c);
            }
        } catch (SQLException e) {
            System.err.println("[CourseDAO] loadFromDatabase error: " + e.getMessage());
        }
        return list;
    }
}
