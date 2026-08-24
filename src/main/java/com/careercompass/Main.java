package com.careercompass;

import com.careercompass.config.DatabaseConfig;
import com.careercompass.controller.ApiHandler;
import com.careercompass.controller.StaticFileHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * =========================================================================
 * CareerCompass – Personalized Career & Education Advisor
 * =========================================================================
 * Main application bootstrap initializing the embedded HTTP server,
 * database connectivity check, and API/Static routing.
 */
public class Main {

    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        String portEnv = System.getenv("PORT");
        if (portEnv != null) {
            try {
                port = Integer.parseInt(portEnv);
            } catch (NumberFormatException ignored) {
            }
        }

        try {
            // 1. Initialize Database Configuration & Schema
            System.out.println("==================================================================");
            System.out.println("   CAREERCOMPASS: Personalized Career & Education Advisor");
            System.out.println("   Object-Oriented Programming (OOP) Capstone Application");
            System.out.println("==================================================================");
            DatabaseConfig.loadConfiguration();

            // 2. Create Embedded HTTP Server
            HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

            // 3. Register Context Handlers
            server.createContext("/api/", new ApiHandler());

            // Static files base directory
            String webDir = "src/main/resources/web";
            if (!new File(webDir).exists()) {
                webDir = "web";
            }
            server.createContext("/", new StaticFileHandler(webDir));

            // Multithreaded Executor
            server.setExecutor(Executors.newFixedThreadPool(12));
            server.start();

            // 4. Print Startup Diagnostics & Demo Accounts
            System.out.println("\n Server is running successfully!");
            System.out.println(" Web UI URL:       http://localhost:" + port);
            System.out.println(" REST API Base:    http://localhost:" + port + "/api/");
            System.out.println(" Database Mode:    " + (DatabaseConfig.isMySqlConnected() ? "MySQL Active (" + DatabaseConfig.getDatabaseUrl() + ")" : "In-Memory Fallback Active (Zero-config)"));
            System.out.println("------------------------------------------------------------------");
            System.out.println(" Pre-configured Demo Accounts:");
            System.out.println("   Student 1: alex.student   | password: password123 (Alex Chen - CS 3rd Yr)");
            System.out.println("   Student 2: priya.student  | password: password123 (Priya Sharma - AI 4th Yr)");
            System.out.println("   Mentor:    dr.sarah       | password: password123 (Dr. Sarah Jenkins - Cloud Architect)");
            System.out.println("   Admin:     admin          | password: admin123    (System Administrator)");
            System.out.println("==================================================================\n");

        } catch (IOException e) {
            System.err.println("❌ Failed to start CareerCompass server on port " + port + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
