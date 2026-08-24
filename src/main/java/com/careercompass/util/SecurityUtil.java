package com.careercompass.util;

import com.careercompass.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Security utility for SHA-256 password hashing and in-memory session token management.
 */
public class SecurityUtil {

    // Thread-safe active session token registry
    private static final Map<String, User> activeSessions = new ConcurrentHashMap<>();

    /**
     * Hashes a plain text password using SHA-256.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) return "";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 hashing algorithm not available", e);
        }
    }

    /**
     * Verifies plain text password against SHA-256 hash.
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) return false;
        return hashPassword(plainPassword).equalsIgnoreCase(storedHash);
    }

    /**
     * Generates a new session token for an authenticated user.
     */
    public static String createSession(User user) {
        if (user == null) return null;
        String token = "cc_session_" + UUID.randomUUID().toString().replace("-", "");
        activeSessions.put(token, user);
        return token;
    }

    /**
     * Retrieves the authenticated User associated with a session token.
     */
    public static User getUserBySession(String token) {
        if (token == null) return null;
        return activeSessions.get(token);
    }

    /**
     * Updates cached user in active session after profile edits.
     */
    public static void updateSessionUser(String token, User updatedUser) {
        if (token != null && updatedUser != null && activeSessions.containsKey(token)) {
            activeSessions.put(token, updatedUser);
        }
    }

    /**
     * Invalidates a session token upon logout.
     */
    public static void invalidateSession(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
}
