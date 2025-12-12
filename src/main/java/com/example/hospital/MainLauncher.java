package com.example.hospital;

import com.example.hospital.ui.HospitalApp;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

import javafx.application.Application;

import java.sql.*;
import java.io.*;

public class MainLauncher {
    
    public static void main(String[] args) {
        System.out.println("Starting Hospital System...");
        
        // Setup database
        setupDatabase();
        
        // Start web server
        Thread serverThread = new Thread(() -> {
            try {
                startServer();
            } catch (Exception e) {
                System.out.println("Server error: " + e.getMessage());
            }
        });
        serverThread.setDaemon(false);
        serverThread.start();
        
        // Wait a bit then start UI
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {}
        
        // Launch JavaFX UI
        Application.launch(HospitalApp.class, args);
    }
    
    private static void setupDatabase() {
        try {
            File dbFile = new File("hospital.db");
            boolean needsInit = !dbFile.exists();
            
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            
            if (needsInit) {
                System.out.println("Creating database...");
                
                // Run schema
                runSQLFile(conn, "sql/schema.sql");
                
                // Run seed data
                runSQLFile(conn, "sql/seed.sql");
                
                System.out.println("Database ready!");
            }
            
            conn.close();
        } catch (Exception e) {
            System.out.println("Database setup error: " + e.getMessage());
        }
    }
    
    private static void runSQLFile(Connection conn, String filename) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        StringBuilder sql = new StringBuilder();
        String line;
        
        while ((line = reader.readLine()) != null) {
            if (line.trim().startsWith("--") || line.trim().isEmpty()) {
                continue;
            }
            sql.append(line).append("\n");
            if (line.trim().endsWith(";")) {
                Statement stmt = conn.createStatement();
                stmt.execute(sql.toString());
                stmt.close();
                sql = new StringBuilder();
            }
        }
        reader.close();
    }
    
    private static void startServer() throws Exception {
        Server server = new Server(8080);
        
        ServletContextHandler context = new ServletContextHandler();
        context.setContextPath("/");
        server.setHandler(context);
        
        context.addServlet(new ServletHolder(new SimpleServlet()), "/patients");
        
        server.start();
        System.out.println("Server running at http://localhost:8080/patients");
        server.join();
    }
}
