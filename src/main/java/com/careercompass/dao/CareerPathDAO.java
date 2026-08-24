package com.careercompass.dao;

import com.careercompass.config.DatabaseConfig;
import com.careercompass.model.CareerPath;
import com.careercompass.model.Skill;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Data Access Object for CareerPath entities.
 */
public class CareerPathDAO {

    private static final Map<Integer, CareerPath> careerStore = new ConcurrentHashMap<>();
    private static final AtomicInteger idSeq = new AtomicInteger(20);

    static {
        seedCareerPaths();
    }

    private static void seedCareerPaths() {
        addPath(1, "Full Stack Java Developer", "Software Engineering",
            "Architects and builds robust end-to-end enterprise web applications using modern Java, Spring Boot microservices, relational databases, and interactive frontend frameworks.",
            6.50, "$120,000 / yr", "+25% (High Growth)", "INTERMEDIATE", "layers",
            Arrays.asList("Java", "Spring Boot", "SQL", "HTML/CSS", "React", "Git", "Docker"));

        addPath(2, "Data Scientist & AI Specialist", "Data & AI",
            "Leverages statistical modeling, machine learning algorithms, and deep data analytics in Python to extract actionable intelligence and build predictive models.",
            7.50, "$135,000 / yr", "+35% (Exceptional Growth)", "ADVANCED", "brain",
            Arrays.asList("Python", "SQL", "Data Analysis", "Scikit-Learn", "PyTorch", "Git"));

        addPath(3, "Cloud DevOps Engineer", "Cloud & Infrastructure",
            "Designs resilient cloud architectures on AWS/Azure, builds automated CI/CD deployment pipelines, and manages containerized orchestration using Docker and Kubernetes.",
            7.00, "$128,000 / yr", "+28% (High Growth)", "INTERMEDIATE", "cloud",
            Arrays.asList("Linux", "Docker", "Kubernetes", "AWS", "Git", "Python"));

        addPath(4, "Cybersecurity Analyst", "Security",
            "Protects vital infrastructure and networks from threats, monitors security incidents, performs vulnerability assessments, and enforces robust cryptographic security protocols.",
            6.80, "$115,000 / yr", "+32% (Critical Demand)", "INTERMEDIATE", "shield",
            Arrays.asList("Cybersecurity Basics", "Penetration Testing", "Linux", "SQL", "Python"));

        addPath(5, "Machine Learning Engineer", "Data & AI",
            "Bridges the gap between data science models and production software engineering, building scalable ML pipelines, model training workflows, and neural networks with PyTorch/TensorFlow.",
            8.00, "$142,000 / yr", "+40% (Top Market Demand)", "ADVANCED", "cpu",
            Arrays.asList("Python", "PyTorch", "TensorFlow", "Docker", "Data Analysis", "Git"));

        addPath(6, "Frontend React Developer", "Software Engineering",
            "Crafts highly responsive, accessible, and performant web user interfaces using modern React, TypeScript, state management, and modern CSS design systems.",
            6.00, "$105,000 / yr", "+20% (Steady Growth)", "BEGINNER", "layout",
            Arrays.asList("JavaScript", "TypeScript", "React", "HTML/CSS", "Git", "Figma"));

        addPath(7, "Backend Systems Engineer (Go/C++)", "Software Engineering",
            "Builds ultra-high-throughput, low-latency distributed systems, networked microservices, and storage engines using compiled systems languages.",
            7.50, "$138,000 / yr", "+24% (High Demand)", "ADVANCED", "server",
            Arrays.asList("Go", "C++", "SQL", "PostgreSQL", "Docker", "Linux", "Git"));

        addPath(8, "UI/UX & Product Designer", "Design & Product",
            "Transforms complex user workflows into intuitive, visually captivating digital product experiences through user research, wireframing, design systems, and Figma prototypes.",
            6.00, "$98,000 / yr", "+18% (Growing)", "BEGINNER", "figma",
            Arrays.asList("UI/UX Design", "Figma", "HTML/CSS", "Agile/Scrum"));

        addPath(9, "Mobile Application Developer", "Software Engineering",
            "Creates native and cross-platform mobile apps for iOS and Android, focusing on silky-smooth UI performance, offline storage, and responsive device integrations.",
            6.50, "$112,000 / yr", "+21% (High Demand)", "INTERMEDIATE", "smartphone",
            Arrays.asList("JavaScript", "TypeScript", "React", "Java", "Git"));

        addPath(10, "Data Engineer", "Data & AI",
            "Constructs scalable data pipelines, data warehouses, ETL processes, and distributed streaming infrastructures using SQL, Python, Kafka, and big data technologies.",
            7.20, "$126,000 / yr", "+30% (High Growth)", "INTERMEDIATE", "database",
            Arrays.asList("SQL", "PostgreSQL", "Python", "Docker", "AWS", "Linux", "Git"));
    }

    private static void addPath(int id, String title, String domain, String desc, double minCgpa,
                                String salary, String outlook, String difficulty, String icon, List<String> skillNames) {
        CareerPath cp = new CareerPath(id, title, domain, desc, minCgpa, salary, outlook, difficulty, icon);
        for (String sName : skillNames) {
            cp.addRequiredSkill(new Skill(0, sName, domain));
        }
        careerStore.put(id, cp);
    }

    public List<CareerPath> getAllCareerPaths() {
        if (DatabaseConfig.isMySqlConnected()) {
            List<CareerPath> dbPaths = loadFromDatabase();
            if (!dbPaths.isEmpty()) return dbPaths;
        }
        return new ArrayList<>(careerStore.values());
    }

    public CareerPath getCareerPathById(int id) {
        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "SELECT * FROM career_paths WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapCareerPath(rs, conn);
                    }
                }
            } catch (SQLException e) {
                System.err.println("[CareerPathDAO] getCareerPathById error: " + e.getMessage());
            }
        }
        return careerStore.get(id);
    }

    public synchronized boolean createCareerPath(CareerPath path) {
        if (path == null) return false;
        int newId = idSeq.incrementAndGet();
        path.setId(newId);

        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "INSERT INTO career_paths (title, domain, description, min_cgpa, avg_salary, growth_outlook, difficulty_level, icon) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, path.getTitle());
                ps.setString(2, path.getDomain());
                ps.setString(3, path.getDescription());
                ps.setDouble(4, path.getMinCgpa());
                ps.setString(5, path.getAvgSalary());
                ps.setString(6, path.getGrowthOutlook());
                ps.setString(7, path.getDifficultyLevel());
                ps.setString(8, path.getIcon());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) path.setId(rs.getInt(1));
                }
            } catch (SQLException e) {
                System.err.println("[CareerPathDAO] createCareerPath MySQL error: " + e.getMessage());
            }
        }

        careerStore.put(path.getId(), path);
        return true;
    }

    public synchronized boolean deleteCareerPath(int id) {
        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "DELETE FROM career_paths WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("[CareerPathDAO] deleteCareerPath MySQL error: " + e.getMessage());
            }
        }
        return careerStore.remove(id) != null;
    }

    private List<CareerPath> loadFromDatabase() {
        List<CareerPath> list = new ArrayList<>();
        String sql = "SELECT * FROM career_paths ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapCareerPath(rs, conn));
            }
        } catch (SQLException e) {
            System.err.println("[CareerPathDAO] loadFromDatabase error: " + e.getMessage());
        }
        return list;
    }

    private CareerPath mapCareerPath(ResultSet rs, Connection conn) throws SQLException {
        int id = rs.getInt("id");
        CareerPath cp = new CareerPath(
            id,
            rs.getString("title"),
            rs.getString("domain"),
            rs.getString("description"),
            rs.getDouble("min_cgpa"),
            rs.getString("avg_salary"),
            rs.getString("growth_outlook"),
            rs.getString("difficulty_level"),
            rs.getString("icon")
        );

        // Load skills from relationship
        String skillSql = "SELECT s.id, s.name, s.category FROM skills s " +
                          "INNER JOIN career_path_skills cps ON s.id = cps.skill_id " +
                          "WHERE cps.career_path_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(skillSql)) {
            ps.setInt(1, id);
            try (ResultSet srs = ps.executeQuery()) {
                while (srs.next()) {
                    cp.addRequiredSkill(new Skill(srs.getInt("id"), srs.getString("name"), srs.getString("category")));
                }
            }
        }
        return cp;
    }
}
