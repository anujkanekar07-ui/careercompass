package com.careercompass.config;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.Properties;

/**
 * Manages MySQL JDBC database connectivity, credentials loading from db.properties,
 * connection pooling / testing, and schema initialization.
 */
public class DatabaseConfig {

    private static String url;
    private static String user;
    private static String password;
    private static boolean isMySqlConnected = false;

    static {
        loadConfiguration();
    }

    public static void loadConfiguration() {
        Properties props = new Properties();
        File propFile = new File("src/main/resources/db.properties");
        if (!propFile.exists()) {
            propFile = new File("db.properties");
        }

        if (propFile.exists()) {
            try (InputStream input = new FileInputStream(propFile)) {
                props.load(input);
            } catch (IOException e) {
                System.err.println("[DatabaseConfig] Warning: Could not read db.properties: " + e.getMessage());
            }
        }

        String host = props.getProperty("db.host", "localhost");
        String port = props.getProperty("db.port", "3306");
        String dbName = props.getProperty("db.name", "careercompass_db");
        user = props.getProperty("db.user", "root");
        password = props.getProperty("db.password", "root");

        url = "jdbc:mysql://" + host + ":" + port + "/" + dbName +
              "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        testAndInitializeDatabase(host, port, dbName);
    }

    private static void testAndInitializeDatabase(String host, String port, String dbName) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Attempt connecting directly to the database
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                System.out.println("[DatabaseConfig] Successfully connected to MySQL database: " + dbName);
                isMySqlConnected = true;
                return;
            } catch (SQLException e) {
                // If database doesn't exist yet, connect to MySQL server root and create it
                String rootUrl = "jdbc:mysql://" + host + ":" + port + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
                try (Connection rootConn = DriverManager.getConnection(rootUrl, user, password);
                     Statement stmt = rootConn.createStatement()) {
                    
                    System.out.println("[DatabaseConfig] Creating database '" + dbName + "' and executing schema.sql...");
                    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
                    
                    // Now execute schema.sql
                    executeSchemaScript(url, user, password);
                    isMySqlConnected = true;
                    System.out.println("[DatabaseConfig] MySQL Schema initialization complete!");
                    return;
                } catch (SQLException rootEx) {
                    System.err.println("[DatabaseConfig] Notice: MySQL not reachable with credentials (" + user + ":***).");
                    System.err.println("  " + rootEx.getMessage());
                    System.out.println("[DatabaseConfig] Using fallback in-memory data store for standalone execution.");
                    isMySqlConnected = false;
                }
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[DatabaseConfig] MySQL JDBC Driver not found on classpath. Falling back to in-memory store.");
            isMySqlConnected = false;
        }
    }

    private static void executeSchemaScript(String dbUrl, String dbUser, String dbPass) {
        File schemaFile = new File("schema.sql");
        if (!schemaFile.exists()) {
            return;
        }

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
             BufferedReader reader = new BufferedReader(new FileReader(schemaFile))) {

            StringBuilder sb = new StringBuilder();
            String line;
            Statement stmt = conn.createStatement();

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.startsWith("--") || trimmed.isEmpty()) {
                    continue;
                }
                sb.append(line).append("\n");
                if (trimmed.endsWith(";")) {
                    String query = sb.toString().trim();
                    if (!query.toLowerCase().startsWith("create database") && !query.toLowerCase().startsWith("use ")) {
                        try {
                            stmt.execute(query);
                        } catch (SQLException ex) {
                            // Ignore duplicates
                        }
                    }
                    sb.setLength(0);
                }
            }
            stmt.close();
        } catch (Exception ex) {
            System.err.println("[DatabaseConfig] Schema execution note: " + ex.getMessage());
        }
    }

    /**
     * Gets a new JDBC connection to MySQL if available.
     */
    public static Connection getConnection() throws SQLException {
        if (!isMySqlConnected) {
            throw new SQLException("MySQL is not connected. Using in-memory repository.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean isMySqlConnected() {
        return isMySqlConnected;
    }

    public static String getDatabaseUrl() {
        return url;
    }
}
