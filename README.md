# 🧭 CareerCompass – Personalized Career & Education Advisor

A complete, fully functional, responsive web application engineered for college students to discover their ideal tech career pathways, identify prerequisite skill gaps, and access curated course roadmaps and industry internship opportunities.

Built from the ground up in **Java** showcasing all **4 Pillars of Object-Oriented Programming (OOP)**, with **MySQL persistence via JDBC**, an embedded zero-dependency HTTP server, and a responsive **HTML5/CSS3/JavaScript SPA** frontend.

---

## 🌟 Key Features

1. **User Authentication & Role-Based Access Control**:
   - Multi-role support for **Student**, **Mentor**, and **Admin** accounts.
   - Secure SHA-256 password hashing and token-based session management.
   - Pre-configured 1-click demo accounts for instant testing.

2. **Student Profile & Skill Inventory Manager**:
   - Academic criteria tracker: Degree, Major, Current Year, and CGPA ($0.00 - 10.00$ with boundary validation).
   - Interactive skill tagger with categorized proficiencies (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`).
   - Domain interest multi-select chips and target dream career goals.
   - Real-time profile completion strength calculation.

3. **Deterministic Rule-Based Career Recommendation Engine**:
   - A pure Java mathematical scoring algorithm (no AI/ML external library dependencies needed):
     - **Skill Overlap Score (50% Weight)**: Measures match ratio against career required skills, weighted by proficiency multipliers (Advanced $1.0\times$, Intermediate $0.85\times$, Beginner $0.65\times$).
     - **Academic CGPA Cutoff Score (25% Weight)**: Verifies eligibility against minimum career thresholds.
     - **Interest & Target Alignment Score (25% Weight)**: Evaluates domain and dream career synergy.
   - Calculates fit categories: **High Fit ($\ge 75\%$)**, **Moderate Fit ($48\% - 74\%$)**, and **Aspiring Track ($< 48\%$)**.
   - Generates transparent, human-readable algorithmic reasoning for each recommendation.

4. **Automated Skill Gap Analysis & Bridging Roadmaps**:
   - Distinguishes **"Skills You Have"** (green badges) from **"Prerequisite Skills to Bridge"** (amber badges).
   - Dynamically searches the course catalog to recommend tailored courses that teach the exact missing skills.

5. **Courses Catalog & Roadmaps**:
   - Filter by Domain (Software Engineering, Data & AI, Cloud, Security, Design) and Difficulty level.
   - 1-click course enrollment with progress tracking.

6. **Industry Internships Board**:
   - Openings from top tech companies (Google, Microsoft, Amazon, Netflix, Uber, Adobe, CrowdStrike, Salesforce, Spotify, Goldman Sachs).
   - Automatic CGPA eligibility check and skill matching.
   - 1-click application submission with custom notes and tracking.

7. **Admin & Mentor Portal**:
   - System overview metrics: Registered students, active career tracks, courses, internships, average CGPA.
   - Student Career Readiness Audit Table: View all registered students, their CGPA, skills, and top recommendation fit.
   - Direct forms to create and manage new career tracks, courses, and internships.

---

## 🏛️ Core Java OOP Architecture (The 4 Pillars)

```
                       +-------------------------------+
                       |        <<abstract>>           |
                       |             User              |
                       +-------------------------------+
                       | - id: int                     |
                       | - username: String            |
                       | - email: String               |
                       | - passwordHash: String        |
                       | - role: Role                  |
                       +-------------------------------+
                       | + getDashboardRoute()*        |
                       | + getDashboardSummary()*      |
                       | + getPermissions()*           |
                       | + canPerformAction()*         |
                       +---------------+---------------+
                                       |
        +------------------------------+------------------------------+
        |                              |                              |
+-------v-------+              +-------v-------+              +-------v-------+
|    Student    |              |     Mentor    |              |     Admin     |
+---------------+              +---------------+              +---------------+
| - cgpa        |              | - domain      |              | - adminLevel  |
| - skills      |              | - experience  |              | - department  |
| - interests   |              | - company     |              +---------------+
+---------------+              +---------------+
```

### 1. Abstraction (`User.java`, `RecommendationEngine.java`)
- **Abstract Class `User`**: Defines core identity attributes while enforcing abstract method contracts (`getDashboardRoute()`, `getDashboardSummary()`, `getPermissions()`, `canPerformAction()`).
- **Interface `RecommendationEngine`**: Specifies the formal contract for generating recommendations, calculating gap roadmaps, and filtering internships without exposing internal algorithm implementation details.

### 2. Inheritance (`Student.java`, `Mentor.java`, `Admin.java`)
- `Student`, `Mentor`, and `Admin` extend the abstract base class `User`, inheriting fundamental user attributes (`username`, `email`, `fullName`, `avatarUrl`) while introducing subclass-specific domain fields (e.g. `Student.cgpa`, `Mentor.specializationDomain`, `Admin.adminLevel`).

### 3. Polymorphism (`RuleBasedEngine.java`, `UserFactory.java`, Dynamic Dispatch)
- **Interface Polymorphism**: `RecommendationEngine engine = new RuleBasedEngine();` allows the recommendation strategy to be swapped or extended seamlessly.
- **Runtime Dynamic Dispatch**: Calls to `user.getPermissions()`, `user.getDashboardSummary()`, and `user.getDashboardRoute()` invoke the appropriate subclass implementation based on the runtime instance.
- **Factory Pattern**: `UserFactory.createUser(role, ...)` creates polymorphic `User` subtypes.

### 4. Encapsulation (All Domain Models)
- All fields in model classes (`User`, `Student`, `Mentor`, `Admin`, `CareerPath`, `Course`, `Internship`, `Skill`, `Application`, `Enrollment`, `RecommendationResult`) are `private`.
- Strict validation in setters:
  - CGPA validation: $0.00 \le \text{cgpa} \le 10.00$ (throws `IllegalArgumentException` on invalid values).
  - Non-blank email and username requirements.
  - Defensive copying of collections via `Collections.unmodifiableList()`.

---

## 📂 Project Directory Structure

```
CareerCompass/
├── pom.xml                                   # Standard Maven build descriptor
├── schema.sql                                # MySQL database schema & rich seed data
├── README.md                                 # Comprehensive documentation
├── build_and_run.bat                         # Windows batch one-click runner
├── build_and_run.ps1                         # PowerShell one-click runner
├── lib/
│   └── mysql-connector-j-8.3.0.jar          # MySQL JDBC driver JAR
└── src/
    └── main/
        ├── java/
        │   └── com/careercompass/
        │       ├── Main.java                 # Entry point & Embedded Web Server
        │       ├── config/
        │       │   └── DatabaseConfig.java   # JDBC Connection pool & auto-initializer
        │       ├── model/
        │       │   ├── Role.java             # User roles enum (STUDENT, MENTOR, ADMIN)
        │       │   ├── User.java             # [ABSTRACTION] Abstract base class
        │       │   ├── Student.java          # [INHERITANCE] Student subclass
        │       │   ├── Mentor.java           # [INHERITANCE] Mentor subclass
        │       │   ├── Admin.java            # [INHERITANCE] Admin subclass
        │       │   ├── CareerPath.java       # [ENCAPSULATION] Career track model
        │       │   ├── Course.java           # [ENCAPSULATION] Course model
        │       │   ├── Internship.java       # [ENCAPSULATION] Internship model
        │       │   ├── Skill.java            # [ENCAPSULATION] Skill entity
        │       │   ├── Application.java      # [ENCAPSULATION] Student application model
        │       │   ├── Enrollment.java       # [ENCAPSULATION] Student course enrollment model
        │       │   └── RecommendationResult.java # Recommendation DTO with gap analysis
        │       ├── factory/
        │       │   └── UserFactory.java      # [FACTORY PATTERN] Instantiates User subtypes
        │       ├── engine/
        │       │   ├── RecommendationEngine.java # [ABSTRACTION] Interface definition
        │       │   └── RuleBasedEngine.java      # [POLYMORPHISM] Deterministic rule engine
        │       ├── dao/
        │       │   ├── UserDAO.java          # User & Student profile JDBC CRUD
        │       │   ├── CareerPathDAO.java    # Career path JDBC CRUD
        │       │   ├── CourseDAO.java        # Course & Enrollment JDBC CRUD
        │       │   ├── InternshipDAO.java    # Internship & Application JDBC CRUD
        │       │   └── SkillDAO.java         # Master skills catalog DAO
        │       ├── service/
        │       │   ├── AuthService.java      # Registration, login & session service
        │       │   ├── StudentService.java   # Student profile & recommendations service
        │       │   ├── CareerService.java    # Catalog filtering & query service
        │       │   └── AdminService.java     # Metrics & management service
        │       ├── controller/
        │       │   ├── ApiHandler.java       # REST API endpoint router
        │       │   ├── StaticFileHandler.java# Static web asset server
        │       │   └── JsonUtil.java         # Lightweight JSON parser/serializer
        │       └── util/
        │           ├── SecurityUtil.java     # Password hashing & session tokens
        │           └── ValidationUtil.java   # Input validations (CGPA, email)
        └── resources/
            ├── db.properties                 # Database connection credentials
            └── web/
                ├── index.html                # Single Page Application HTML
                ├── css/
                │   └── style.css             # Modern responsive styling & design system
                └── js/
                    └── app.js                # Frontend client logic & REST calls
```

---

## 🗄️ Database Setup (MySQL)

### Option 1: Automatic Setup via Script
1. Open **MySQL Workbench** or your MySQL command line client.
2. Run the provided [`schema.sql`](schema.sql) file:
   ```sql
   SOURCE c:/Users/anujk/Desktop/SY SEM 3/OOP/CP2/schema.sql;
   ```
3. Verify or update your database credentials in [`src/main/resources/db.properties`](src/main/resources/db.properties):
   ```properties
   db.host=localhost
   db.port=3306
   db.name=careercompass_db
   db.user=root
   db.password=root
   ```

### Option 2: Automatic Zero-Config Fallback
- If MySQL is not running or credentials differ, CareerCompass automatically initializes an **in-memory synchronized repository** pre-populated with all 10+ Career Paths, 20+ Courses, 15+ Internships, and sample user accounts so the application runs out-of-the-box in any demo environment!

---

## 🚀 How to Run the Application

### Method 1: Using the PowerShell Runner (Recommended for Windows)
Open PowerShell in the project directory and execute:
```powershell
.\build_and_run.ps1
```

### Method 2: Using the Command Prompt Batch Runner
Double-click [`build_and_run.bat`](build_and_run.bat) or run from `cmd`:
```cmd
build_and_run.bat
```

### Method 3: Manual Compilation with `javac` & `java`
```powershell
# 1. Compile all Java source files
$sources = (Get-ChildItem -Recurse -Filter *.java src).FullName
javac -cp ".;lib/*;lib/mysql-connector-j-8.3.0.jar" -d bin $sources

# 2. Run the application server
java -cp "bin;lib/*;lib/mysql-connector-j-8.3.0.jar" com.careercompass.Main
```

### Method 4: Using Maven (Optional)
If Apache Maven is installed on your system:
```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.careercompass.Main"
```

Once started, open your web browser and navigate to:
👉 **[http://localhost:8080](http://localhost:8080)**

---

## 🔑 Pre-configured Demo Accounts

| Role | Username | Password | Full Name & Background |
| :--- | :--- | :--- | :--- |
| **Student (CS)** | `alex.student` | `password123` | **Alex Chen** (Computer Science 3rd Year, CGPA: 8.40) |
| **Student (AI)** | `priya.student` | `password123` | **Priya Sharma** (Data Science 4th Year, CGPA: 9.15) |
| **Mentor** | `dr.sarah` | `password123` | **Dr. Sarah Jenkins** (Principal Cloud Architect) |
| **Administrator** | `admin` | `admin123` | **System Administrator** (Career Advisory Board) |

*You can also click the **"Quick Demo Login"** buttons inside the Login modal to sign in with one click.*

---

## 🔌 REST API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Register new user (`STUDENT`, `MENTOR`, `ADMIN`) |
| `POST` | `/api/auth/login` | Authenticate user and receive session token |
| `GET` | `/api/auth/me` | Retrieve authenticated user profile & permissions |
| `POST` | `/api/auth/logout` | Invalidate session |
| `POST` | `/api/student/profile` | Update student CGPA, skills, interests & target domain |
| `GET` | `/api/student/recommendations` | Execute rule-based career match & gap analysis |
| `GET` | `/api/student/activities` | Fetch active enrollments & internship applications |
| `POST` | `/api/student/enroll` | Enroll student into a course |
| `POST` | `/api/student/apply` | Submit an internship application |
| `GET` | `/api/careers` | Browse & search career pathways catalog |
| `GET` | `/api/courses` | Browse & filter courses by domain and difficulty |
| `GET` | `/api/internships` | Browse & filter internships by domain and minimum CGPA |
| `GET` | `/api/skills` | List all master skills and categories |
| `GET` | `/api/admin/metrics` | Retrieve platform-wide summary metrics |
| `GET` | `/api/admin/student-reports` | Audit table of student career readiness scores |
| `POST` | `/api/admin/career-path` | Create a new career track |

---

## 🎓 Evaluation & College Project Notes
- **Course**: Object-Oriented Programming (OOP)
- **Architecture**: Modular Multi-Layer (Controller $\rightarrow$ Service $\rightarrow$ Engine / Factory $\rightarrow$ DAO $\rightarrow$ Model $\rightarrow$ DB)
- **Language Level**: Clean, readable, well-commented Java 17+ code with zero external container setup.
