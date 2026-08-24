-- ==========================================================
-- CareerCompass Database Schema & Comprehensive Seed Data
-- ==========================================================

CREATE DATABASE IF NOT EXISTS careercompass_db;
USE careercompass_db;

-- 1. Users Table (Base entity for polymorphic users)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'MENTOR', 'ADMIN') NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    avatar_url VARCHAR(255) DEFAULT 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Students Subclass Table
CREATE TABLE IF NOT EXISTS students (
    user_id INT PRIMARY KEY,
    cgpa DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    major VARCHAR(100) DEFAULT 'Computer Science',
    year_of_study VARCHAR(20) DEFAULT '3rd Year',
    target_domain VARCHAR(100) DEFAULT 'Software Engineering',
    bio TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Mentors Subclass Table
CREATE TABLE IF NOT EXISTS mentors (
    user_id INT PRIMARY KEY,
    specialization_domain VARCHAR(100) NOT NULL DEFAULT 'Software Engineering',
    years_of_experience INT NOT NULL DEFAULT 5,
    company VARCHAR(100) DEFAULT 'Tech Industry',
    bio TEXT,
    is_verified BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Admins Subclass Table
CREATE TABLE IF NOT EXISTS admins (
    user_id INT PRIMARY KEY,
    admin_level VARCHAR(50) DEFAULT 'SUPER_ADMIN',
    department VARCHAR(100) DEFAULT 'Academic Advisory Board',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 5. Master Skills Table
CREATE TABLE IF NOT EXISTS skills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    category VARCHAR(50) NOT NULL, -- 'Language', 'Framework', 'Database', 'Cloud', 'AI/ML', 'Design', 'Core'
    description VARCHAR(255)
);

-- 6. Student Skills Mapping
CREATE TABLE IF NOT EXISTS student_skills (
    student_id INT NOT NULL,
    skill_id INT NOT NULL,
    proficiency_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') DEFAULT 'INTERMEDIATE',
    PRIMARY KEY (student_id, skill_id),
    FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 7. Student Interests
CREATE TABLE IF NOT EXISTS student_interests (
    student_id INT NOT NULL,
    interest_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (student_id, interest_name),
    FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE
);

-- 8. Student Certifications
CREATE TABLE IF NOT EXISTS student_certifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    issuer VARCHAR(100) NOT NULL,
    issue_year INT NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE
);

-- 9. Career Paths
CREATE TABLE IF NOT EXISTS career_paths (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL UNIQUE,
    domain VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    min_cgpa DECIMAL(3,2) NOT NULL DEFAULT 6.50,
    avg_salary VARCHAR(50) NOT NULL DEFAULT '$115,000 / yr',
    growth_outlook VARCHAR(50) NOT NULL DEFAULT '+22% (Much faster than average)',
    difficulty_level ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') DEFAULT 'INTERMEDIATE',
    icon VARCHAR(50) DEFAULT 'code'
);

-- 10. Career Path Required Skills
CREATE TABLE IF NOT EXISTS career_path_skills (
    career_path_id INT NOT NULL,
    skill_id INT NOT NULL,
    is_core BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (career_path_id, skill_id),
    FOREIGN KEY (career_path_id) REFERENCES career_paths(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 11. Courses Catalog
CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    provider VARCHAR(100) NOT NULL,
    domain VARCHAR(50) NOT NULL,
    primary_skill VARCHAR(50) NOT NULL,
    difficulty ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED') DEFAULT 'BEGINNER',
    duration_hours INT NOT NULL DEFAULT 20,
    rating DECIMAL(2,1) NOT NULL DEFAULT 4.8,
    url VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(255)
);

-- 12. Course Skills Taught
CREATE TABLE IF NOT EXISTS course_skills (
    course_id INT NOT NULL,
    skill_id INT NOT NULL,
    PRIMARY KEY (course_id, skill_id),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 13. Internships Board
CREATE TABLE IF NOT EXISTS internships (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company VARCHAR(100) NOT NULL,
    role_title VARCHAR(150) NOT NULL,
    domain VARCHAR(50) NOT NULL,
    location VARCHAR(100) NOT NULL DEFAULT 'Remote / Hybrid',
    stipend_monthly VARCHAR(50) NOT NULL DEFAULT '$4,500 / mo',
    min_cgpa DECIMAL(3,2) NOT NULL DEFAULT 7.00,
    duration_weeks INT NOT NULL DEFAULT 12,
    deadline DATE NOT NULL,
    description TEXT NOT NULL,
    apply_url VARCHAR(255)
);

-- 14. Internship Required Skills
CREATE TABLE IF NOT EXISTS internship_skills (
    internship_id INT NOT NULL,
    skill_id INT NOT NULL,
    PRIMARY KEY (internship_id, skill_id),
    FOREIGN KEY (internship_id) REFERENCES internships(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 15. Student Internship Applications
CREATE TABLE IF NOT EXISTS applications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    internship_id INT NOT NULL,
    status ENUM('APPLIED', 'UNDER_REVIEW', 'INTERVIEW_SCHEDULED', 'ACCEPTED', 'REJECTED') DEFAULT 'APPLIED',
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    notes TEXT,
    FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE,
    FOREIGN KEY (internship_id) REFERENCES internships(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_internship (student_id, internship_id)
);

-- 16. Student Course Enrollments
CREATE TABLE IF NOT EXISTS enrollments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    status ENUM('ENROLLED', 'IN_PROGRESS', 'COMPLETED') DEFAULT 'ENROLLED',
    progress_percent INT DEFAULT 0,
    enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    FOREIGN KEY (student_id) REFERENCES students(user_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_course (student_id, course_id)
);

-- ==========================================================
-- SEED DATA
-- ==========================================================

-- Insert Skills
INSERT INTO skills (name, category, description) VALUES
('Java', 'Language', 'Object-oriented, class-based programming language for enterprise software.'),
('Python', 'Language', 'High-level versatile language for AI, data science, and scripting.'),
('JavaScript', 'Language', 'Dynamic scripting language for client-side and server-side web development.'),
('TypeScript', 'Language', 'Typed superset of JavaScript providing static type checking.'),
('C++', 'Language', 'High-performance compiled language for systems and game development.'),
('Go', 'Language', 'Statically typed language engineered at Google for scalable backend systems.'),
('SQL', 'Database', 'Standard structured query language for relational database management.'),
('PostgreSQL', 'Database', 'Advanced open-source relational database with JSON and GIS support.'),
('MongoDB', 'Database', 'Document-oriented NoSQL database for unstructured and dynamic schemas.'),
('HTML/CSS', 'Framework', 'Core markup and styling foundations for modern web interfaces.'),
('React', 'Framework', 'Declarative, component-driven JavaScript library for responsive user interfaces.'),
('Angular', 'Framework', 'TypeScript-based framework for enterprise single-page applications.'),
('Node.js', 'Framework', 'V8 JavaScript runtime for building high-concurrency event-driven backends.'),
('Spring Boot', 'Framework', 'Enterprise Java framework for production-ready microservices and REST APIs.'),
('FastAPI', 'Framework', 'High-performance Python web framework for building APIs with type hints.'),
('Docker', 'Cloud', 'Containerization platform to package applications with all dependencies.'),
('Kubernetes', 'Cloud', 'Container orchestration engine for automated deployment, scaling, and operations.'),
('AWS', 'Cloud', 'Leading cloud platform offering computing, storage, networking, and serverless.'),
('Azure', 'Cloud', 'Microsoft cloud computing platform for enterprise cloud deployments.'),
('Git', 'Core', 'Distributed version control system for collaborative source code management.'),
('Linux', 'Core', 'Open-source Unix-like operating system foundation for server infrastructures.'),
('TensorFlow', 'AI/ML', 'End-to-end open-source machine learning platform developed by Google.'),
('PyTorch', 'AI/ML', 'Dynamic deep learning framework favored for AI research and production.'),
('Scikit-Learn', 'AI/ML', 'Machine learning library in Python for classification, regression, and clustering.'),
('Data Analysis', 'AI/ML', 'Extracting actionable insights using statistics, Pandas, and exploratory tools.'),
('UI/UX Design', 'Design', 'User research, wireframing, usability testing, and visual design principles.'),
('Figma', 'Design', 'Collaborative interface design and interactive prototyping tool.'),
('Cybersecurity Basics', 'Core', 'Network defense, encryption protocols, vulnerability assessment, and OWASP.'),
('Penetration Testing', 'Core', 'Authorized simulated cyberattacks to evaluate computer system security.'),
('Agile/Scrum', 'Core', 'Iterative project management methodology for software engineering teams.')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Insert Career Paths
INSERT INTO career_paths (title, domain, description, min_cgpa, avg_salary, growth_outlook, difficulty_level, icon) VALUES
('Full Stack Java Developer', 'Software Engineering', 'Architects and builds robust end-to-end enterprise web applications using modern Java, Spring Boot microservices, relational databases, and interactive frontend frameworks.', 6.50, '$120,000 / yr', '+25% (High Growth)', 'INTERMEDIATE', 'layers'),
('Data Scientist & AI Specialist', 'Data & AI', 'Leverages statistical modeling, machine learning algorithms, and deep data analytics in Python to extract actionable intelligence and build predictive models.', 7.50, '$135,000 / yr', '+35% (Exceptional Growth)', 'ADVANCED', 'brain'),
('Cloud DevOps Engineer', 'Cloud & Infrastructure', 'Designs resilient cloud architectures on AWS/Azure, builds automated CI/CD deployment pipelines, and manages containerized orchestration using Docker and Kubernetes.', 7.00, '$128,000 / yr', '+28% (High Growth)', 'INTERMEDIATE', 'cloud'),
('Cybersecurity Analyst', 'Security', 'Protects vital infrastructure and networks from threats, monitors security incidents, performs vulnerability assessments, and enforces robust cryptographic security protocols.', 6.80, '$115,000 / yr', '+32% (Critical Demand)', 'INTERMEDIATE', 'shield'),
('Machine Learning Engineer', 'Data & AI', 'Bridges the gap between data science models and production software engineering, building scalable ML pipelines, model training workflows, and neural networks with PyTorch/TensorFlow.', 8.00, '$142,000 / yr', '+40% (Top Market Demand)', 'ADVANCED', 'cpu'),
('Frontend React Developer', 'Software Engineering', 'Crafts highly responsive, accessible, and performant web user interfaces using modern React, TypeScript, state management, and modern CSS design systems.', 6.00, '$105,000 / yr', '+20% (Steady Growth)', 'BEGINNER', 'layout'),
('Backend Systems Engineer (Go/C++)', 'Software Engineering', 'Builds ultra-high-throughput, low-latency distributed systems, networked microservices, and storage engines using compiled systems languages.', 7.50, '$138,000 / yr', '+24% (High Demand)', 'ADVANCED', 'server'),
('UI/UX & Product Designer', 'Design & Product', 'Transforms complex user workflows into intuitive, visually captivating digital product experiences through user research, wireframing, design systems, and Figma prototypes.', 6.00, '$98,000 / yr', '+18% (Growing)', 'BEGINNER', 'figma'),
('Mobile Application Developer', 'Software Engineering', 'Creates native and cross-platform mobile apps for iOS and Android, focusing on silky-smooth UI performance, offline storage, and responsive device integrations.', 6.50, '$112,000 / yr', '+21% (High Demand)', 'INTERMEDIATE', 'smartphone'),
('Data Engineer', 'Data & AI', 'Constructs scalable data pipelines, data warehouses, ETL processes, and distributed streaming infrastructures using SQL, Python, Kafka, and big data technologies.', 7.20, '$126,000 / yr', '+30% (High Growth)', 'INTERMEDIATE', 'database')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Map Career Paths to Skills
INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Full Stack Java Developer' AND s.name IN ('Java', 'Spring Boot', 'SQL', 'HTML/CSS', 'React', 'Git', 'Docker');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Data Scientist & AI Specialist' AND s.name IN ('Python', 'SQL', 'Data Analysis', 'Scikit-Learn', 'PyTorch', 'Git');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Cloud DevOps Engineer' AND s.name IN ('Linux', 'Docker', 'Kubernetes', 'AWS', 'Git', 'Python');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Cybersecurity Analyst' AND s.name IN ('Cybersecurity Basics', 'Penetration Testing', 'Linux', 'SQL', 'Python');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Machine Learning Engineer' AND s.name IN ('Python', 'PyTorch', 'TensorFlow', 'Docker', 'Data Analysis', 'Git');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Frontend React Developer' AND s.name IN ('JavaScript', 'TypeScript', 'React', 'HTML/CSS', 'Git', 'Figma');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Backend Systems Engineer (Go/C++)' AND s.name IN ('Go', 'C++', 'SQL', 'PostgreSQL', 'Docker', 'Linux', 'Git');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'UI/UX & Product Designer' AND s.name IN ('UI/UX Design', 'Figma', 'HTML/CSS', 'Agile/Scrum');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Mobile Application Developer' AND s.name IN ('JavaScript', 'TypeScript', 'React', 'Java', 'Git');

INSERT IGNORE INTO career_path_skills (career_path_id, skill_id, is_core)
SELECT cp.id, s.id, TRUE FROM career_paths cp, skills s 
WHERE cp.title = 'Data Engineer' AND s.name IN ('SQL', 'PostgreSQL', 'Python', 'Docker', 'AWS', 'Linux', 'Git');

-- Insert Courses Catalog
INSERT INTO courses (title, provider, domain, primary_skill, difficulty, duration_hours, rating, url, description, image_url) VALUES
('Spring Boot 3 & Microservices Architecture', 'Udemy / Chad Darby', 'Software Engineering', 'Spring Boot', 'INTERMEDIATE', 32, 4.9, 'https://www.udemy.com/course/spring-hibernate-tutorial/', 'Build production enterprise applications with Spring Boot 3, Spring Data JPA, REST APIs, Security, and Microservice architectures.', 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=300&auto=format&fit=crop&q=80'),
('Complete Python Data Science & ML Masterclass', 'Coursera / DeepLearning.AI', 'Data & AI', 'Python', 'BEGINNER', 45, 4.8, 'https://www.coursera.org/learn/python-for-applied-data-science-ai', 'Master Python from basics to advanced data manipulation, Pandas, NumPy, Scikit-Learn, and statistical model evaluation.', 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=300&auto=format&fit=crop&q=80'),
('Modern React with Redux Toolkit & TypeScript', 'Stephen Grider / Udemy', 'Software Engineering', 'React', 'INTERMEDIATE', 38, 4.9, 'https://www.udemy.com/course/react-redux/', 'Master React 18, Hooks, Custom Hooks, Redux Toolkit query, TypeScript integrations, and enterprise frontend state management.', 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=300&auto=format&fit=crop&q=80'),
('Docker & Kubernetes: The Complete Practical Guide', 'Academind / Maximilian', 'Cloud & Infrastructure', 'Docker', 'INTERMEDIATE', 24, 4.9, 'https://www.udemy.com/course/docker-kubernetes-the-practical-guide/', 'Learn Docker from ground up, multi-container compose, Kubernetes cluster orchestration, deployments, and CI/CD pipelines.', 'https://images.unsplash.com/photo-1605745341112-85968b19335b?w=300&auto=format&fit=crop&q=80'),
('AWS Certified Solutions Architect Associate', 'A Cloud Guru / Stephane Maarek', 'Cloud & Infrastructure', 'AWS', 'INTERMEDIATE', 28, 4.9, 'https://www.udemy.com/course/aws-certified-solutions-architect-associate-saa-c03/', 'In-depth coverage of Amazon EC2, S3, RDS, Lambda, VPC, IAM, and high-availability architecture patterns.', 'https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=300&auto=format&fit=crop&q=80'),
('Complete SQL Database Design & Query Optimization', 'edX / Stanford Online', 'Database', 'SQL', 'BEGINNER', 18, 4.7, 'https://www.edx.org/learn/relational-databases', 'Understand relational database normal forms, complex joins, indexing, window functions, and transaction ACID properties.', 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=300&auto=format&fit=crop&q=80'),
('Deep Learning Specialization with PyTorch', 'DeepLearning.AI / Andrew Ng', 'Data & AI', 'PyTorch', 'ADVANCED', 50, 4.9, 'https://www.coursera.org/specializations/deep-learning', 'Learn Convolutional Neural Networks, Transformers, LLM foundations, and optimization strategies using PyTorch.', 'https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=300&auto=format&fit=crop&q=80'),
('CompTIA Security+ Practical Cybersecurity Bootcamp', 'Cybrary / Jason Dion', 'Security', 'Cybersecurity Basics', 'BEGINNER', 30, 4.8, 'https://www.cybrary.it/course/comptia-security-plus', 'Master cybersecurity principles, network threat vector identification, cryptography, risk mitigation, and security compliance.', 'https://images.unsplash.com/photo-1563986768609-322da13575f3?w=300&auto=format&fit=crop&q=80'),
('UI/UX Design Masterclass: Wireframe to Figma Prototype', 'DesignCode / Meng To', 'Design & Product', 'Figma', 'BEGINNER', 20, 4.8, 'https://designcode.io/figma-handbook', 'Design modern responsive UI components, interactive clickable prototypes, design systems, and auto-layout interfaces in Figma.', 'https://images.unsplash.com/photo-1581291518655-9523c932edcf?w=300&auto=format&fit=crop&q=80'),
('Go (Golang): The Complete Developer Guide', 'Stephen Grider', 'Software Engineering', 'Go', 'INTERMEDIATE', 22, 4.8, 'https://www.udemy.com/course/go-the-complete-developers-guide/', 'Master Go concurrency with Goroutines and Channels, structural typing, interfaces, and building high-speed network services.', 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300&auto=format&fit=crop&q=80'),
('Ethical Hacking & Penetration Testing Hands-On', 'TCM Security / Heath Adams', 'Security', 'Penetration Testing', 'ADVANCED', 35, 4.9, 'https://academy.tcm-sec.com/p/practical-ethical-hacking-the-complete-course', 'Hands-on practical exploitation, reconnaissance, active directory attacks, privilege escalation, and vulnerability reporting.', 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300&auto=format&fit=crop&q=80'),
('Linux Administration & Bash Shell Scripting', 'Linux Foundation / edX', 'Cloud & Infrastructure', 'Linux', 'BEGINNER', 16, 4.7, 'https://www.edx.org/learn/linux', 'Command line fluency, file system permissions, process control, system monitoring, and automated Bash scripting.', 'https://images.unsplash.com/photo-1629654297299-c8506221ca97?w=300&auto=format&fit=crop&q=80')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Map Courses to Skills
INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%Spring Boot%' AND s.name IN ('Spring Boot', 'Java', 'SQL');

INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%Python Data Science%' AND s.name IN ('Python', 'Data Analysis', 'Scikit-Learn');

INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%Modern React%' AND s.name IN ('React', 'JavaScript', 'TypeScript', 'HTML/CSS');

INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%Docker & Kubernetes%' AND s.name IN ('Docker', 'Kubernetes', 'Linux');

INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%AWS Certified%' AND s.name IN ('AWS', 'Cloud');

INSERT IGNORE INTO course_skills (course_id, skill_id)
SELECT c.id, s.id FROM courses c, skills s 
WHERE c.title LIKE '%Deep Learning%' AND s.name IN ('PyTorch', 'TensorFlow', 'AI/ML');

-- Insert Internships Board
INSERT INTO internships (company, role_title, domain, location, stipend_monthly, min_cgpa, duration_weeks, deadline, description, apply_url) VALUES
('Google', 'Software Engineering Intern (Enterprise & Cloud)', 'Software Engineering', 'Mountain View, CA / Hybrid', '$8,500 / mo', 7.50, 12, '2026-11-30', 'Join Google engineering teams building world-scale backend infrastructure, cloud computing engines, and developer tooling in Java and Go.', 'https://careers.google.com/jobs/results/'),
('Microsoft', 'Cloud Infrastructure & DevOps Intern', 'Cloud & Infrastructure', 'Redmond, WA / Remote', '$7,800 / mo', 7.20, 12, '2026-12-15', 'Work with Azure core teams to automate cloud deployments, container orchestration with Kubernetes, and observability tooling.', 'https://careers.microsoft.com/'),
('Amazon', 'Data Science & Machine Learning Intern', 'Data & AI', 'Seattle, WA / Hybrid', '$8,000 / mo', 7.80, 14, '2026-11-20', 'Develop machine learning forecasting algorithms, recommendation engines, and customer behavioral models using Python and PyTorch.', 'https://www.amazon.jobs/'),
('Netflix', 'UI & Frontend Platform Engineering Intern', 'Software Engineering', 'Los Gatos, CA / Remote', '$8,200 / mo', 7.00, 12, '2026-12-01', 'Build high-performance web experiences with React, TypeScript, and state-of-the-art UI animation libraries seen by 250M+ global users.', 'https://jobs.netflix.com/'),
('Uber', 'Systems & High-Concurrency Backend Intern', 'Software Engineering', 'San Francisco, CA / Hybrid', '$8,400 / mo', 7.60, 12, '2026-12-10', 'Architect real-time trip dispatch services, distributed caching, and microservices in Go and Java processing millions of requests per second.', 'https://www.uber.com/us/en/careers/'),
('Adobe', 'Creative Cloud UI/UX Design Intern', 'Design & Product', 'San Jose, CA / Hybrid', '$6,500 / mo', 6.50, 10, '2026-12-25', 'Conduct user research studies, design interactive design system components in Figma, and prototype innovative design software interfaces.', 'https://www.adobe.com/careers.html'),
('CrowdStrike', 'Cybersecurity Threat Detection & Defense Intern', 'Security', 'Austin, TX / Remote', '$7,200 / mo', 7.00, 12, '2026-12-05', 'Analyze endpoint telemetry, investigate emerging security vulnerabilities, and build automated threat detection playbooks in Python and Linux.', 'https://www.crowdstrike.com/careers/'),
('Salesforce', 'Full Stack Cloud Applications Intern', 'Software Engineering', 'San Francisco, CA / Hybrid', '$7,500 / mo', 6.80, 12, '2026-12-18', 'Develop enterprise CRM features with Java, Spring Boot microservices, modern JavaScript web components, and relational data stores.', 'https://www.salesforce.com/company/careers/'),
('Spotify', 'Mobile Client & Recommendations Intern', 'Software Engineering', 'New York, NY / Hybrid', '$7,600 / mo', 7.00, 12, '2026-11-25', 'Enhance music streaming client applications, audio caching mechanisms, and personalized playlist discovery interfaces.', 'https://www.lifeatspotify.com/'),
('Goldman Sachs', 'Quantitative Data & Analytics Intern', 'Data & AI', 'New York, NY / On-site', '$8,600 / mo', 8.20, 10, '2026-11-15', 'Build mathematical statistical models, risk analytics pipelines, and quantitative trading tools using SQL, Python, and C++.', 'https://www.goldmansachs.com/careers/')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- Map Internships to Skills
INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Google' AND s.name IN ('Java', 'Go', 'SQL', 'Git');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Microsoft' AND s.name IN ('AWS', 'Azure', 'Docker', 'Kubernetes', 'Linux');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Amazon' AND s.name IN ('Python', 'PyTorch', 'Data Analysis', 'SQL');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Netflix' AND s.name IN ('React', 'JavaScript', 'TypeScript', 'HTML/CSS');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'CrowdStrike' AND s.name IN ('Cybersecurity Basics', 'Linux', 'Python');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Salesforce' AND s.name IN ('Java', 'Spring Boot', 'SQL', 'JavaScript');

INSERT IGNORE INTO internship_skills (internship_id, skill_id)
SELECT i.id, s.id FROM internships i, skills s 
WHERE i.company = 'Adobe' AND s.name IN ('UI/UX Design', 'Figma', 'HTML/CSS');

-- ==========================================================
-- SEED USERS (Password for all demo accounts: password123 / admin: admin123)
-- SHA-256 Hashes:
-- 'password123': ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f
-- 'admin123':    240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
-- ==========================================================

-- 1. Student: Alex Chen
INSERT INTO users (id, username, email, password_hash, role, full_name, avatar_url) VALUES
(1, 'alex.student', 'alex.chen@university.edu', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'STUDENT', 'Alex Chen', 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80'),
(2, 'priya.student', 'priya.sharma@university.edu', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'STUDENT', 'Priya Sharma', 'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150&auto=format&fit=crop&q=80'),
(3, 'dr.sarah', 'sarah.jenkins@techmentor.org', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', 'MENTOR', 'Dr. Sarah Jenkins', 'https://images.unsplash.com/photo-1580489944761-15a19d654956?w=150&auto=format&fit=crop&q=80'),
(4, 'admin', 'admin@careercompass.org', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'ADMIN', 'System Administrator', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150&auto=format&fit=crop&q=80')
ON DUPLICATE KEY UPDATE full_name=VALUES(full_name);

-- Student Details
INSERT INTO students (user_id, cgpa, major, year_of_study, target_domain, bio) VALUES
(1, 8.40, 'Computer Science & Engineering', '3rd Year', 'Software Engineering', 'Aspiring Full Stack Engineer passionate about building high-scale Java and React web platforms.'),
(2, 9.15, 'Data Science & Artificial Intelligence', '4th Year', 'Data & AI', 'Passionate about deep learning, natural language processing, and statistical inference.')
ON DUPLICATE KEY UPDATE cgpa=VALUES(cgpa);

-- Mentor Details
INSERT INTO mentors (user_id, specialization_domain, years_of_experience, company, bio, is_verified) VALUES
(3, 'Cloud & Distributed Systems', 12, 'Google Cloud', 'Principal Architect mentoring future engineers in distributed backend systems, cloud native architectures, and tech interview prep.', TRUE)
ON DUPLICATE KEY UPDATE specialization_domain=VALUES(specialization_domain);

-- Admin Details
INSERT INTO admins (user_id, admin_level, department) VALUES
(4, 'CHIEF_ACADEMIC_ADMIN', 'University Career Development Board')
ON DUPLICATE KEY UPDATE department=VALUES(department);

-- Alex's Skills (Java, SQL, HTML/CSS, Git)
INSERT IGNORE INTO student_skills (student_id, skill_id, proficiency_level)
SELECT 1, s.id, 'INTERMEDIATE' FROM skills s WHERE s.name IN ('Java', 'SQL', 'HTML/CSS', 'Git');

-- Alex's Interests
INSERT IGNORE INTO student_interests (student_id, interest_name) VALUES
(1, 'Software Engineering'),
(1, 'Cloud & Infrastructure'),
(1, 'Web Development');

-- Alex's Certifications
INSERT INTO student_certifications (student_id, title, issuer, issue_year) VALUES
(1, 'Oracle Certified Associate: Java SE 8', 'Oracle', 2024),
(1, 'Git Version Control Pro', 'Coursera', 2024);

-- Priya's Skills (Python, SQL, Data Analysis, Scikit-Learn, PyTorch)
INSERT IGNORE INTO student_skills (student_id, skill_id, proficiency_level)
SELECT 2, s.id, 'ADVANCED' FROM skills s WHERE s.name IN ('Python', 'SQL', 'Data Analysis', 'Scikit-Learn', 'PyTorch');

-- Priya's Interests
INSERT IGNORE INTO student_interests (student_id, interest_name) VALUES
(2, 'Data & AI'),
(2, 'Machine Learning');

-- Enrollments for Alex
INSERT IGNORE INTO enrollments (student_id, course_id, status, progress_percent) VALUES
(1, 1, 'IN_PROGRESS', 45),
(1, 4, 'ENROLLED', 10);

-- Applications for Alex
INSERT IGNORE INTO applications (student_id, internship_id, status, notes) VALUES
(1, 1, 'APPLIED', 'Submitted resume and portfolio linking GitHub project CP2.'),
(1, 8, 'UNDER_REVIEW', 'Completed initial coding round.');
