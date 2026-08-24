package com.careercompass.service;

import com.careercompass.dao.UserDAO;
import com.careercompass.factory.UserFactory;
import com.careercompass.model.Role;
import com.careercompass.model.Student;
import com.careercompass.model.User;
import com.careercompass.util.SecurityUtil;
import com.careercompass.util.ValidationUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * Service handling authentication, user registration, and active session management.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Registers a new user polymorphic instance.
     */
    public Map<String, Object> register(String username, String email, String password, String roleStr, String fullName) {
        Map<String, Object> response = new HashMap<>();

        // Validation
        if (!ValidationUtil.isNotEmpty(username) || username.trim().length() < 3) {
            response.put("success", false);
            response.put("message", "Username must be at least 3 characters long.");
            return response;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            response.put("success", false);
            response.put("message", "A valid email address is required.");
            return response;
        }

        if (!ValidationUtil.isNotEmpty(password) || password.length() < 6) {
            response.put("success", false);
            response.put("message", "Password must be at least 6 characters long.");
            return response;
        }

        if (userDAO.findByUsername(username) != null) {
            response.put("success", false);
            response.put("message", "Username is already taken.");
            return response;
        }

        if (userDAO.findByEmail(email) != null) {
            response.put("success", false);
            response.put("message", "An account with this email already exists.");
            return response;
        }

        Role role = Role.fromString(roleStr);
        String passwordHash = SecurityUtil.hashPassword(password);

        // FACTORY PATTERN: Create polymorphic User subtype
        User newUser = UserFactory.createUser(role, username, email, passwordHash, fullName);
        boolean created = userDAO.createUser(newUser);

        if (created) {
            String token = SecurityUtil.createSession(newUser);
            response.put("success", true);
            response.put("message", "Registration successful!");
            response.put("token", token);
            response.put("user", newUser);
            response.put("dashboardSummary", newUser.getDashboardSummary());
            response.put("dashboardRoute", newUser.getDashboardRoute());
        } else {
            response.put("success", false);
            response.put("message", "Could not create user account. Please try again.");
        }

        return response;
    }

    /**
     * Authenticates a user by username/email and password.
     */
    public Map<String, Object> login(String usernameOrEmail, String password) {
        Map<String, Object> response = new HashMap<>();

        if (!ValidationUtil.isNotEmpty(usernameOrEmail) || !ValidationUtil.isNotEmpty(password)) {
            response.put("success", false);
            response.put("message", "Please enter both username/email and password.");
            return response;
        }

        User user = userDAO.findByUsername(usernameOrEmail);
        if (user == null && usernameOrEmail.contains("@")) {
            user = userDAO.findByEmail(usernameOrEmail);
        }

        if (user == null) {
            response.put("success", false);
            response.put("message", "No account found matching credentials.");
            return response;
        }

        if (!SecurityUtil.verifyPassword(password, user.getPasswordHash())) {
            response.put("success", false);
            response.put("message", "Invalid password. Please try again.");
            return response;
        }

        // Generate session token
        String token = SecurityUtil.createSession(user);
        response.put("success", true);
        response.put("message", "Login successful! Welcome back, " + user.getFullName());
        response.put("token", token);
        response.put("user", user);
        response.put("dashboardSummary", user.getDashboardSummary());
        response.put("dashboardRoute", user.getDashboardRoute());

        return response;
    }

    /**
     * Authenticates a session token and returns the current user.
     */
    public User authenticateSession(String token) {
        return SecurityUtil.getUserBySession(token);
    }

    /**
     * Logs out the user by destroying the session token.
     */
    public void logout(String token) {
        SecurityUtil.invalidateSession(token);
    }
}
