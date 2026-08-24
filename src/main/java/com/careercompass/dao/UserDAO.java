package com.careercompass.dao;

import com.careercompass.config.DatabaseConfig;
import com.careercompass.factory.UserFactory;
import com.careercompass.model.*;
import com.careercompass.util.SecurityUtil;

import java.sql.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Data Access Object for User entities (Student, Mentor, Admin) using pure JDBC
 * with prepared statements and in-memory caching fallback.
 */
public class UserDAO {

    // In-memory persistent cache / fallback store
    private static final Map<Integer, User> userStore = new ConcurrentHashMap<>();
    private static final Map<String, Integer> usernameIndex = new ConcurrentHashMap<>();
    private static final Map<String, Integer> emailIndex = new ConcurrentHashMap<>();
    private static final AtomicInteger idSequence = new AtomicInteger(10);

    static {
        seedInitialUsers();
    }

    private static void seedInitialUsers() {
        // 1. Student Alex Chen
        Student alex = new Student(
            1, "alex.student", "alex.chen@university.edu",
            SecurityUtil.hashPassword("password123"), "Alex Chen",
            "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
            8.40, "Computer Science & Engineering", "3rd Year", "Software Engineering",
            "Aspiring Full Stack Engineer passionate about building high-scale Java and React web platforms."
        );
        alex.addSkill(new Skill(1, "Java", "Language", "INTERMEDIATE"));
        alex.addSkill(new Skill(7, "SQL", "Database", "INTERMEDIATE"));
        alex.addSkill(new Skill(10, "HTML/CSS", "Framework", "INTERMEDIATE"));
        alex.addSkill(new Skill(20, "Git", "Core", "ADVANCED"));
        alex.addInterest("Software Engineering");
        alex.addInterest("Cloud & Infrastructure");
        alex.addInterest("Web Development");
        Map<String, Object> cert1 = new HashMap<>();
        cert1.put("title", "Oracle Certified Associate: Java SE 8");
        cert1.put("issuer", "Oracle");
        cert1.put("issueYear", 2024);
        alex.getCertifications().add(cert1);
        saveToMemory(alex);

        // 2. Student Priya Sharma
        Student priya = new Student(
            2, "priya.student", "priya.sharma@university.edu",
            SecurityUtil.hashPassword("password123"), "Priya Sharma",
            "https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150&auto=format&fit=crop&q=80",
            9.15, "Data Science & Artificial Intelligence", "4th Year", "Data & AI",
            "Passionate about deep learning, natural language processing, and statistical inference."
        );
        priya.addSkill(new Skill(2, "Python", "Language", "ADVANCED"));
        priya.addSkill(new Skill(7, "SQL", "Database", "ADVANCED"));
        priya.addSkill(new Skill(25, "Data Analysis", "AI/ML", "ADVANCED"));
        priya.addSkill(new Skill(24, "Scikit-Learn", "AI/ML", "ADVANCED"));
        priya.addSkill(new Skill(23, "PyTorch", "AI/ML", "ADVANCED"));
        priya.addInterest("Data & AI");
        priya.addInterest("Machine Learning");
        saveToMemory(priya);

        // 3. Mentor Dr. Sarah Jenkins
        Mentor sarah = new Mentor(
            3, "dr.sarah", "sarah.jenkins@techmentor.org",
            SecurityUtil.hashPassword("password123"), "Dr. Sarah Jenkins",
            "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150&auto=format&fit=crop&q=80",
            "Cloud & Distributed Systems", 12, "Google Cloud",
            "Principal Architect mentoring future engineers in distributed backend systems, cloud native architectures, and tech interview prep.",
            true
        );
        sarah.setMentoredStudentsCount(18);
        saveToMemory(sarah);

        // 4. System Admin
        Admin admin = new Admin(
            4, "admin", "admin@careercompass.org",
            SecurityUtil.hashPassword("admin123"), "System Administrator",
            "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150&auto=format&fit=crop&q=80",
            "CHIEF_ACADEMIC_ADMIN", "University Career Development Board"
        );
        saveToMemory(admin);
    }

    private static void saveToMemory(User user) {
        userStore.put(user.getId(), user);
        usernameIndex.put(user.getUsername().toLowerCase(), user.getId());
        emailIndex.put(user.getEmail().toLowerCase(), user.getId());
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        String clean = username.trim().toLowerCase();

        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "SELECT * FROM users WHERE LOWER(username) = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, clean);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapUserFromResultSet(rs, conn);
                    }
                }
            } catch (SQLException e) {
                System.err.println("[UserDAO] MySQL findByUsername error: " + e.getMessage());
            }
        }

        Integer id = usernameIndex.get(clean);
        return (id != null) ? userStore.get(id) : null;
    }

    public User findByEmail(String email) {
        if (email == null) return null;
        String clean = email.trim().toLowerCase();

        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "SELECT * FROM users WHERE LOWER(email) = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, clean);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapUserFromResultSet(rs, conn);
                    }
                }
            } catch (SQLException e) {
                System.err.println("[UserDAO] MySQL findByEmail error: " + e.getMessage());
            }
        }

        Integer id = emailIndex.get(clean);
        return (id != null) ? userStore.get(id) : null;
    }

    public User findById(int id) {
        if (DatabaseConfig.isMySqlConnected()) {
            String sql = "SELECT * FROM users WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return mapUserFromResultSet(rs, conn);
                    }
                }
            } catch (SQLException e) {
                System.err.println("[UserDAO] MySQL findById error: " + e.getMessage());
            }
        }
        return userStore.get(id);
    }

    public synchronized boolean createUser(User user) {
        if (user == null) return false;

        // Generate ID
        int newId = idSequence.incrementAndGet();
        user.setId(newId);

        if (DatabaseConfig.isMySqlConnected()) {
            String userSql = "INSERT INTO users (username, email, password_hash, role, full_name, avatar_url) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPasswordHash());
                ps.setString(4, user.getRole().name());
                ps.setString(5, user.getFullName());
                ps.setString(6, user.getAvatarUrl());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }

                // Insert into polymorphic sub-table
                if (user instanceof Student) {
                    Student s = (Student) user;
                    String sSql = "INSERT INTO students (user_id, cgpa, major, year_of_study, target_domain, bio) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement sps = conn.prepareStatement(sSql)) {
                        sps.setInt(1, user.getId());
                        sps.setDouble(2, s.getCgpa());
                        sps.setString(3, s.getMajor());
                        sps.setString(4, s.getYearOfStudy());
                        sps.setString(5, s.getTargetDomain());
                        sps.setString(6, s.getBio());
                        sps.executeUpdate();
                    }
                } else if (user instanceof Mentor) {
                    Mentor m = (Mentor) user;
                    String mSql = "INSERT INTO mentors (user_id, specialization_domain, years_of_experience, company, bio, is_verified) VALUES (?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement mps = conn.prepareStatement(mSql)) {
                        mps.setInt(1, user.getId());
                        mps.setString(2, m.getSpecializationDomain());
                        mps.setInt(3, m.getYearsOfExperience());
                        mps.setString(4, m.getCompany());
                        mps.setString(5, m.getBio());
                        mps.setBoolean(6, m.isVerified());
                        mps.executeUpdate();
                    }
                } else if (user instanceof Admin) {
                    Admin a = (Admin) user;
                    String aSql = "INSERT INTO admins (user_id, admin_level, department) VALUES (?, ?, ?)";
                    try (PreparedStatement aps = conn.prepareStatement(aSql)) {
                        aps.setInt(1, user.getId());
                        aps.setString(2, a.getAdminLevel());
                        aps.setString(3, a.getDepartment());
                        aps.executeUpdate();
                    }
                }
            } catch (SQLException e) {
                System.err.println("[UserDAO] MySQL createUser error: " + e.getMessage());
            }
        }

        saveToMemory(user);
        return true;
    }

    public synchronized boolean updateStudentProfile(Student student) {
        if (student == null) return false;

        if (DatabaseConfig.isMySqlConnected()) {
            String uSql = "UPDATE users SET full_name = ?, avatar_url = ? WHERE id = ?";
            String sSql = "UPDATE students SET cgpa = ?, major = ?, year_of_study = ?, target_domain = ?, bio = ? WHERE user_id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ups = conn.prepareStatement(uSql);
                 PreparedStatement sps = conn.prepareStatement(sSql)) {

                ups.setString(1, student.getFullName());
                ups.setString(2, student.getAvatarUrl());
                ups.setInt(3, student.getId());
                ups.executeUpdate();

                sps.setDouble(1, student.getCgpa());
                sps.setString(2, student.getMajor());
                sps.setString(3, student.getYearOfStudy());
                sps.setString(4, student.getTargetDomain());
                sps.setString(5, student.getBio());
                sps.setInt(6, student.getId());
                sps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("[UserDAO] MySQL updateStudentProfile error: " + e.getMessage());
            }
        }

        saveToMemory(student);
        return true;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        for (User u : userStore.values()) {
            if (u instanceof Student) {
                students.add((Student) u);
            }
        }
        return students;
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(userStore.values());
    }

    private User mapUserFromResultSet(ResultSet rs, Connection conn) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        Role role = Role.fromString(rs.getString("role"));
        String fullName = rs.getString("full_name");
        String avatarUrl = rs.getString("avatar_url");

        if (role == Role.STUDENT) {
            String sSql = "SELECT * FROM students WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sSql)) {
                ps.setInt(1, id);
                try (ResultSet srs = ps.executeQuery()) {
                    if (srs.next()) {
                        Student s = new Student(
                            id, username, email, passwordHash, fullName, avatarUrl,
                            srs.getDouble("cgpa"), srs.getString("major"),
                            srs.getString("year_of_study"), srs.getString("target_domain"),
                            srs.getString("bio")
                        );
                        // Load cached skills & interests into student
                        User mem = userStore.get(id);
                        if (mem instanceof Student) {
                            Student memS = (Student) mem;
                            s.setSkills(memS.getSkills());
                            s.setInterests(memS.getInterests());
                            s.setCertifications(memS.getCertifications());
                        }
                        return s;
                    }
                }
            }
            return new Student(id, username, email, passwordHash, fullName, avatarUrl, 0.0, "Computer Science", "1st Year", "Software Engineering", "");
        } else if (role == Role.MENTOR) {
            String mSql = "SELECT * FROM mentors WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(mSql)) {
                ps.setInt(1, id);
                try (ResultSet mrs = ps.executeQuery()) {
                    if (mrs.next()) {
                        return new Mentor(
                            id, username, email, passwordHash, fullName, avatarUrl,
                            mrs.getString("specialization_domain"), mrs.getInt("years_of_experience"),
                            mrs.getString("company"), mrs.getString("bio"), mrs.getBoolean("is_verified")
                        );
                    }
                }
            }
            return new Mentor(id, username, email, passwordHash, fullName, avatarUrl, "Tech", 5, "Company", "", true);
        } else {
            String aSql = "SELECT * FROM admins WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(aSql)) {
                ps.setInt(1, id);
                try (ResultSet ars = ps.executeQuery()) {
                    if (ars.next()) {
                        return new Admin(id, username, email, passwordHash, fullName, avatarUrl,
                                         ars.getString("admin_level"), ars.getString("department"));
                    }
                }
            }
            return new Admin(id, username, email, passwordHash, fullName, avatarUrl, "SUPER_ADMIN", "Board");
        }
    }
}
