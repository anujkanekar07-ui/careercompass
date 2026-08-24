package com.careercompass.dao;

import com.careercompass.model.Skill;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Data Access Object for master skills and categories.
 */
public class SkillDAO {

    private static final Map<Integer, Skill> skillStore = new LinkedHashMap<>();

    static {
        seedSkills();
    }

    private static void seedSkills() {
        addSkill(1, "Java", "Language", "Object-oriented, class-based programming language for enterprise software.");
        addSkill(2, "Python", "Language", "High-level versatile language for AI, data science, and scripting.");
        addSkill(3, "JavaScript", "Language", "Dynamic scripting language for client-side and server-side web development.");
        addSkill(4, "TypeScript", "Language", "Typed superset of JavaScript providing static type checking.");
        addSkill(5, "C++", "Language", "High-performance compiled language for systems and game development.");
        addSkill(6, "Go", "Language", "Statically typed language engineered at Google for scalable backend systems.");
        addSkill(7, "SQL", "Database", "Standard structured query language for relational database management.");
        addSkill(8, "PostgreSQL", "Database", "Advanced open-source relational database with JSON and GIS support.");
        addSkill(9, "MongoDB", "Database", "Document-oriented NoSQL database for unstructured and dynamic schemas.");
        addSkill(10, "HTML/CSS", "Framework", "Core markup and styling foundations for modern web interfaces.");
        addSkill(11, "React", "Framework", "Declarative, component-driven JavaScript library for responsive user interfaces.");
        addSkill(12, "Angular", "Framework", "TypeScript-based framework for enterprise single-page applications.");
        addSkill(13, "Node.js", "Framework", "V8 JavaScript runtime for building high-concurrency event-driven backends.");
        addSkill(14, "Spring Boot", "Framework", "Enterprise Java framework for production-ready microservices and REST APIs.");
        addSkill(15, "FastAPI", "Framework", "High-performance Python web framework for building APIs with type hints.");
        addSkill(16, "Docker", "Cloud", "Containerization platform to package applications with all dependencies.");
        addSkill(17, "Kubernetes", "Cloud", "Container orchestration engine for automated deployment, scaling, and operations.");
        addSkill(18, "AWS", "Cloud", "Leading cloud platform offering computing, storage, networking, and serverless.");
        addSkill(19, "Azure", "Cloud", "Microsoft cloud computing platform for enterprise cloud deployments.");
        addSkill(20, "Git", "Core", "Distributed version control system for collaborative source code management.");
        addSkill(21, "Linux", "Core", "Open-source Unix-like operating system foundation for server infrastructures.");
        addSkill(22, "TensorFlow", "AI/ML", "End-to-end open-source machine learning platform developed by Google.");
        addSkill(23, "PyTorch", "AI/ML", "Dynamic deep learning framework favored for AI research and production.");
        addSkill(24, "Scikit-Learn", "AI/ML", "Machine learning library in Python for classification, regression, and clustering.");
        addSkill(25, "Data Analysis", "AI/ML", "Extracting actionable insights using statistics, Pandas, and exploratory tools.");
        addSkill(26, "UI/UX Design", "Design", "User research, wireframing, usability testing, and visual design principles.");
        addSkill(27, "Figma", "Design", "Collaborative interface design and interactive prototyping tool.");
        addSkill(28, "Cybersecurity Basics", "Core", "Network defense, encryption protocols, vulnerability assessment, and OWASP.");
        addSkill(29, "Penetration Testing", "Core", "Authorized simulated cyberattacks to evaluate computer system security.");
        addSkill(30, "Agile/Scrum", "Core", "Iterative project management methodology for software engineering teams.");
    }

    private static void addSkill(int id, String name, String category, String desc) {
        Skill s = new Skill(id, name, category, "INTERMEDIATE");
        s.setDescription(desc);
        skillStore.put(id, s);
    }

    public List<Skill> getAllSkills() {
        return new ArrayList<>(skillStore.values());
    }

    public Skill getSkillByName(String name) {
        if (name == null) return null;
        for (Skill s : skillStore.values()) {
            if (s.getName().equalsIgnoreCase(name.trim())) {
                return s;
            }
        }
        return null;
    }
}
