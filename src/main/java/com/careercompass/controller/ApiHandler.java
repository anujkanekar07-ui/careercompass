package com.careercompass.controller;

import com.careercompass.model.*;
import com.careercompass.service.*;
import com.careercompass.util.SecurityUtil;
import com.careercompass.util.ValidationUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * REST API HTTP handler dispatching incoming JSON requests to backend services.
 */
public class ApiHandler implements HttpHandler {

    private final AuthService authService;
    private final StudentService studentService;
    private final CareerService careerService;
    private final AdminService adminService;

    public ApiHandler() {
        this.authService = new AuthService();
        this.studentService = new StudentService();
        this.careerService = new CareerService();
        this.adminService = new AdminService();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Session-Token");

        String method = exchange.getRequestMethod().toUpperCase();
        if ("OPTIONS".equals(method)) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        URI uri = exchange.getRequestURI();
        String path = uri.getPath();
        Map<String, String> queryParams = parseQueryParams(uri.getQuery());
        String token = extractSessionToken(exchange, queryParams);

        try {
            if (path.startsWith("/api/auth/")) {
                handleAuthEndpoints(exchange, method, path, token);
            } else if (path.startsWith("/api/student/")) {
                handleStudentEndpoints(exchange, method, path, token);
            } else if (path.equals("/api/careers")) {
                handleCareers(exchange, method, queryParams);
            } else if (path.equals("/api/courses")) {
                handleCourses(exchange, method, queryParams);
            } else if (path.equals("/api/internships")) {
                handleInternships(exchange, method, queryParams);
            } else if (path.equals("/api/skills")) {
                handleSkills(exchange, method);
            } else if (path.startsWith("/api/admin/")) {
                handleAdminEndpoints(exchange, method, path, token, queryParams);
            } else {
                sendJsonResponse(exchange, 404, createErrorResponse("API endpoint not found: " + path));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonResponse(exchange, 500, createErrorResponse("Internal server error: " + e.getMessage()));
        }
    }

    private void handleAuthEndpoints(HttpExchange exchange, String method, String path, String token) throws IOException {
        if ("/api/auth/register".equals(path) && "POST".equals(method)) {
            String body = readRequestBody(exchange);
            Map<String, Object> req = JsonUtil.parseObject(body);
            String username = (String) req.get("username");
            String email = (String) req.get("email");
            String password = (String) req.get("password");
            String role = (String) req.get("role");
            String fullName = (String) req.get("fullName");

            Map<String, Object> res = authService.register(username, email, password, role, fullName);
            int statusCode = Boolean.TRUE.equals(res.get("success")) ? 201 : 400;
            sendJsonResponse(exchange, statusCode, res);
        } else if ("/api/auth/login".equals(path) && "POST".equals(method)) {
            String body = readRequestBody(exchange);
            Map<String, Object> req = JsonUtil.parseObject(body);
            String usernameOrEmail = (String) req.get("username");
            if (usernameOrEmail == null) usernameOrEmail = (String) req.get("email");
            String password = (String) req.get("password");

            Map<String, Object> res = authService.login(usernameOrEmail, password);
            int statusCode = Boolean.TRUE.equals(res.get("success")) ? 200 : 401;
            sendJsonResponse(exchange, statusCode, res);
        } else if ("/api/auth/me".equals(path) && "GET".equals(method)) {
            User user = authService.authenticateSession(token);
            if (user == null) {
                sendJsonResponse(exchange, 401, createErrorResponse("Unauthenticated session."));
                return;
            }
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("user", user);
            res.put("dashboardSummary", user.getDashboardSummary());
            res.put("dashboardRoute", user.getDashboardRoute());
            res.put("permissions", user.getPermissions());
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/auth/logout".equals(path) && "POST".equals(method)) {
            authService.logout(token);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("message", "Logged out successfully.");
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 405, createErrorResponse("Method not allowed for " + path));
        }
    }

    @SuppressWarnings("unchecked")
    private void handleStudentEndpoints(HttpExchange exchange, String method, String path, String token) throws IOException {
        User user = authService.authenticateSession(token);
        if (user == null || !(user instanceof Student)) {
            sendJsonResponse(exchange, 403, createErrorResponse("Access restricted to authenticated students."));
            return;
        }
        Student student = (Student) user;

        if ("/api/student/profile".equals(path) && ("POST".equals(method) || "PUT".equals(method))) {
            String body = readRequestBody(exchange);
            Map<String, Object> req = JsonUtil.parseObject(body);

            double cgpa = ValidationUtil.parseDoubleOrDefault(String.valueOf(req.get("cgpa")), student.getCgpa());
            String major = (String) req.getOrDefault("major", student.getMajor());
            String year = (String) req.getOrDefault("yearOfStudy", student.getYearOfStudy());
            String targetDomain = (String) req.getOrDefault("targetDomain", student.getTargetDomain());
            String bio = (String) req.getOrDefault("bio", student.getBio());

            List<Map<String, String>> skillsList = new ArrayList<>();
            Object skillsRaw = req.get("skills");
            if (skillsRaw instanceof List) {
                for (Object item : (List<?>) skillsRaw) {
                    if (item instanceof Map) {
                        Map<?, ?> m = (Map<?, ?>) item;
                        Map<String, String> sMap = new HashMap<>();
                        Object nameObj = m.get("name");
                        Object profObj = m.get("proficiencyLevel");
                        if (profObj == null) profObj = m.get("proficiency");
                        Object catObj = m.get("category");

                        sMap.put("name", (nameObj != null) ? nameObj.toString() : "");
                        sMap.put("proficiency", (profObj != null) ? profObj.toString() : "INTERMEDIATE");
                        sMap.put("category", (catObj != null) ? catObj.toString() : "General");
                        skillsList.add(sMap);
                    } else if (item instanceof String) {
                        Map<String, String> sMap = new HashMap<>();
                        sMap.put("name", (String) item);
                        sMap.put("proficiency", "INTERMEDIATE");
                        skillsList.add(sMap);
                    }
                }
            }

            List<String> interestsList = new ArrayList<>();
            Object intRaw = req.get("interests");
            if (intRaw instanceof List) {
                for (Object item : (List<?>) intRaw) {
                    if (item != null) interestsList.add(item.toString());
                }
            }

            Map<String, Object> res = studentService.updateProfile(student, cgpa, major, year, targetDomain, bio, skillsList, interestsList);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/student/recommendations".equals(path) && "GET".equals(method)) {
            Map<String, Object> res = studentService.getRecommendations(student);
            res.put("success", true);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/student/activities".equals(path) && "GET".equals(method)) {
            Map<String, Object> res = studentService.getStudentActivities(student.getId());
            res.put("success", true);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/student/enroll".equals(path) && "POST".equals(method)) {
            String body = readRequestBody(exchange);
            Map<String, Object> req = JsonUtil.parseObject(body);
            int courseId = ValidationUtil.parseIntOrDefault(String.valueOf(req.get("courseId")), 0);
            Map<String, Object> res = studentService.enrollCourse(student.getId(), courseId);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/student/apply".equals(path) && "POST".equals(method)) {
            String body = readRequestBody(exchange);
            Map<String, Object> req = JsonUtil.parseObject(body);
            int internshipId = ValidationUtil.parseIntOrDefault(String.valueOf(req.get("internshipId")), 0);
            String notes = (String) req.getOrDefault("notes", "Submitted application via CareerCompass portal.");
            Map<String, Object> res = studentService.applyInternship(student.getId(), internshipId, notes);
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 404, createErrorResponse("Student endpoint not found"));
        }
    }

    private void handleCareers(HttpExchange exchange, String method, Map<String, String> params) throws IOException {
        if ("GET".equals(method)) {
            String q = params.get("q");
            String domain = params.get("domain");
            List<CareerPath> paths = careerService.getAllCareerPaths(q, domain);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("careerPaths", paths);
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 405, createErrorResponse("Method not allowed"));
        }
    }

    private void handleCourses(HttpExchange exchange, String method, Map<String, String> params) throws IOException {
        if ("GET".equals(method)) {
            String q = params.get("q");
            String domain = params.get("domain");
            String diff = params.get("difficulty");
            List<Course> courses = careerService.getAllCourses(q, domain, diff);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("courses", courses);
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 405, createErrorResponse("Method not allowed"));
        }
    }

    private void handleInternships(HttpExchange exchange, String method, Map<String, String> params) throws IOException {
        if ("GET".equals(method)) {
            String q = params.get("q");
            String domain = params.get("domain");
            Double cgpa = params.containsKey("cgpa") ? ValidationUtil.parseDoubleOrDefault(params.get("cgpa"), 0.0) : null;
            List<Internship> interns = careerService.getAllInternships(q, domain, cgpa);
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("internships", interns);
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 405, createErrorResponse("Method not allowed"));
        }
    }

    private void handleSkills(HttpExchange exchange, String method) throws IOException {
        if ("GET".equals(method)) {
            List<Skill> skills = careerService.getAllSkills();
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("skills", skills);
            sendJsonResponse(exchange, 200, res);
        } else {
            sendJsonResponse(exchange, 405, createErrorResponse("Method not allowed"));
        }
    }

    @SuppressWarnings("unchecked")
    private void handleAdminEndpoints(HttpExchange exchange, String method, String path, String token, Map<String, String> queryParams) throws IOException {
        User user = authService.authenticateSession(token);
        if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.MENTOR)) {
            sendJsonResponse(exchange, 403, createErrorResponse("Access restricted to Admins and Mentors."));
            return;
        }

        if ("/api/admin/metrics".equals(path) && "GET".equals(method)) {
            Map<String, Object> res = adminService.getSystemMetrics();
            res.put("success", true);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/admin/student-reports".equals(path) && "GET".equals(method)) {
            List<Map<String, Object>> reports = adminService.getStudentSummaryReports();
            Map<String, Object> res = new HashMap<>();
            res.put("success", true);
            res.put("reports", reports);
            sendJsonResponse(exchange, 200, res);
        } else if ("/api/admin/career-path".equals(path)) {
            if ("POST".equals(method)) {
                String body = readRequestBody(exchange);
                Map<String, Object> req = JsonUtil.parseObject(body);
                CareerPath cp = new CareerPath(
                    0,
                    (String) req.get("title"),
                    (String) req.get("domain"),
                    (String) req.get("description"),
                    ValidationUtil.parseDoubleOrDefault(String.valueOf(req.get("minCgpa")), 6.5),
                    (String) req.getOrDefault("avgSalary", "$110,000 / yr"),
                    (String) req.getOrDefault("growthOutlook", "+20% (Growing)"),
                    (String) req.getOrDefault("difficultyLevel", "INTERMEDIATE"),
                    (String) req.getOrDefault("icon", "briefcase")
                );
                Object skillsObj = req.get("skills");
                if (skillsObj instanceof List) {
                    for (Object s : (List<?>) skillsObj) {
                        if (s != null) cp.addRequiredSkill(new Skill(0, s.toString(), cp.getDomain()));
                    }
                }
                boolean ok = adminService.addCareerPath(cp);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                res.put("message", ok ? "Career path added successfully!" : "Failed to add career path.");
                sendJsonResponse(exchange, ok ? 201 : 400, res);
            } else if ("DELETE".equals(method)) {
                int id = ValidationUtil.parseIntOrDefault(queryParams.get("id"), 0);
                boolean ok = adminService.deleteCareerPath(id);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                res.put("message", ok ? "Career path removed." : "Could not find career path.");
                sendJsonResponse(exchange, 200, res);
            }
        } else if ("/api/admin/course".equals(path)) {
            if ("POST".equals(method)) {
                String body = readRequestBody(exchange);
                Map<String, Object> req = JsonUtil.parseObject(body);
                Course c = new Course(
                    0,
                    (String) req.get("title"),
                    (String) req.getOrDefault("provider", "CareerCompass Learning"),
                    (String) req.getOrDefault("domain", "General"),
                    (String) req.getOrDefault("primarySkill", "General"),
                    (String) req.getOrDefault("difficulty", "BEGINNER"),
                    ValidationUtil.parseIntOrDefault(String.valueOf(req.get("durationHours")), 20),
                    ValidationUtil.parseDoubleOrDefault(String.valueOf(req.get("rating")), 4.8),
                    (String) req.getOrDefault("url", "https://coursera.org"),
                    (String) req.getOrDefault("description", "Course curriculum."),
                    (String) req.getOrDefault("imageUrl", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=300")
                );
                boolean ok = adminService.addCourse(c);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                res.put("message", ok ? "Course added successfully!" : "Failed to add course.");
                sendJsonResponse(exchange, ok ? 201 : 400, res);
            } else if ("DELETE".equals(method)) {
                int id = ValidationUtil.parseIntOrDefault(queryParams.get("id"), 0);
                boolean ok = adminService.deleteCourse(id);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                sendJsonResponse(exchange, 200, res);
            }
        } else if ("/api/admin/internship".equals(path)) {
            if ("POST".equals(method)) {
                String body = readRequestBody(exchange);
                Map<String, Object> req = JsonUtil.parseObject(body);
                Internship i = new Internship(
                    0,
                    (String) req.get("company"),
                    (String) req.get("roleTitle"),
                    (String) req.getOrDefault("domain", "Software Engineering"),
                    (String) req.getOrDefault("location", "Remote / Hybrid"),
                    (String) req.getOrDefault("stipendMonthly", "$4,500 / mo"),
                    ValidationUtil.parseDoubleOrDefault(String.valueOf(req.get("minCgpa")), 7.0),
                    ValidationUtil.parseIntOrDefault(String.valueOf(req.get("durationWeeks")), 12),
                    (String) req.getOrDefault("deadline", "2026-12-31"),
                    (String) req.getOrDefault("description", "Internship opportunity."),
                    (String) req.getOrDefault("applyUrl", "https://careers.google.com")
                );
                boolean ok = adminService.addInternship(i);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                res.put("message", ok ? "Internship posted successfully!" : "Failed to post internship.");
                sendJsonResponse(exchange, ok ? 201 : 400, res);
            } else if ("DELETE".equals(method)) {
                int id = ValidationUtil.parseIntOrDefault(queryParams.get("id"), 0);
                boolean ok = adminService.deleteInternship(id);
                Map<String, Object> res = new HashMap<>();
                res.put("success", ok);
                sendJsonResponse(exchange, 200, res);
            }
        } else {
            sendJsonResponse(exchange, 404, createErrorResponse("Admin endpoint not found"));
        }
    }

    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, Object data) throws IOException {
        String jsonStr = JsonUtil.toJson(data);
        byte[] bytes = jsonStr.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String extractSessionToken(HttpExchange exchange, Map<String, String> queryParams) {
        String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        String customHeader = exchange.getRequestHeaders().getFirst("X-Session-Token");
        if (customHeader != null && !customHeader.trim().isEmpty()) {
            return customHeader.trim();
        }
        if (queryParams.containsKey("token")) {
            return queryParams.get("token");
        }
        return null;
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null || query.trim().isEmpty()) return params;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            int idx = pair.indexOf("=");
            try {
                if (idx > 0) {
                    String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8.name());
                    String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8.name());
                    params.put(k, v);
                } else {
                    String k = URLDecoder.decode(pair, StandardCharsets.UTF_8.name());
                    params.put(k, "");
                }
            } catch (Exception ignored) {
            }
        }
        return params;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", false);
        map.put("message", message);
        return map;
    }
}
