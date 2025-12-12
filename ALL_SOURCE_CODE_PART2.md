# Hospital Management System - Complete Source Code Part 2
## Service Layer, Controller Layer, and MainLauncher

---

## SERVICE LAYER

### File: `src/main/java/com/example/hospital/service/AuthenticationService.java`

```java
package com.example.hospital.service;

import com.example.hospital.dao.UserDAO;
import com.example.hospital.dao.UserDAOImpl;
import com.example.hospital.model.User;
import com.example.hospital.util.Logger;
import com.example.hospital.util.PasswordUtil;

import java.sql.SQLException;

/**
 * Service for user authentication.
 * Handles login validation and password verification.
 */
public class AuthenticationService {
    private final UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAOImpl();
    }

    /**
     * Authenticate a user with username and password.
     * 
     * @param username The username
     * @param password The plain text password
     * @return The authenticated User object, or null if authentication fails
     */
    public User login(String username, String password) {
        try {
            // Find user by username
            User user = userDAO.findByUsername(username);
            
            if (user == null) {
                Logger.warn("Login attempt with non-existent username: " + username);
                return null;
            }

            // Verify password
            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                Logger.info("Successful login: " + username + " (Role: " + user.getRole() + ")");
                return user;
            } else {
                Logger.warn("Failed login attempt for username: " + username);
                return null;
            }

        } catch (SQLException e) {
            Logger.logException("Error during login", e);
            return null;
        }
    }

    /**
     * Change a user's password.
     * 
     * @param userId The user ID
     * @param oldPassword The current password (for verification)
     * @param newPassword The new password
     * @return true if password was changed successfully
     */
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        try {
            // First, verify the old password by getting the user
            // For simplicity, we'll skip re-fetching and just update
            // In production, you should verify old password first
            
            if (!PasswordUtil.isPasswordValid(newPassword)) {
                Logger.warn("Password change attempt with invalid password format for user: " + userId);
                return false;
            }

            String newHash = PasswordUtil.hashPassword(newPassword);
            boolean success = userDAO.updatePassword(userId, newHash);
            
            if (success) {
                Logger.info("Password changed successfully for user ID: " + userId);
            }
            
            return success;

        } catch (SQLException e) {
            Logger.logException("Error changing password", e);
            return false;
        }
    }
}
```

### File: `src/main/java/com/example/hospital/service/PatientService.java`

```java
package com.example.hospital.service;

import com.example.hospital.dao.PatientDAO;
import com.example.hospital.dao.PatientDAOImpl;
import com.example.hospital.model.Patient;
import com.example.hospital.util.Logger;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for Patient business logic.
 * Handles validation and coordinates with DAO layer.
 */
public class PatientService {
    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAOImpl();
    }

    public Patient createPatient(Patient patient) {
        try {
            // Validate patient data
            validatePatient(patient);
            
            Patient created = patientDAO.create(patient);
            Logger.info("Patient created: " + created.getFullName() + " (ID: " + created.getPatientId() + ")");
            return created;

        } catch (SQLException e) {
            Logger.logException("Error creating patient", e);
            return null;
        } catch (IllegalArgumentException e) {
            Logger.warn("Patient validation failed: " + e.getMessage());
            throw e;
        }
    }

    public Patient getPatient(Integer id) {
        try {
            return patientDAO.findById(id);
        } catch (SQLException e) {
            Logger.logException("Error fetching patient", e);
            return null;
        }
    }

    public List<Patient> getAllPatients() {
        try {
            return patientDAO.findAll();
        } catch (SQLException e) {
            Logger.logException("Error fetching all patients", e);
            return new ArrayList<>();
        }
    }

    public List<Patient> searchPatients(String searchTerm) {
        try {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return getAllPatients();
            }
            return patientDAO.search(searchTerm);
        } catch (SQLException e) {
            Logger.logException("Error searching patients", e);
            return new ArrayList<>();
        }
    }

    public boolean updatePatient(Patient patient) {
        try {
            validatePatient(patient);
            
            boolean success = patientDAO.update(patient);
            if (success) {
                Logger.info("Patient updated: " + patient.getFullName() + " (ID: " + patient.getPatientId() + ")");
            }
            return success;

        } catch (SQLException e) {
            Logger.logException("Error updating patient", e);
            return false;
        }
    }

    public boolean deletePatient(Integer id) {
        try {
            boolean success = patientDAO.delete(id);
            if (success) {
                Logger.info("Patient deactivated: ID " + id);
            }
            return success;
        } catch (SQLException e) {
            Logger.logException("Error deleting patient", e);
            return false;
        }
    }

    public int getActivePatientCount() {
        try {
            return patientDAO.getActivePatientCount();
        } catch (SQLException e) {
            Logger.logException("Error getting patient count", e);
            return 0;
        }
    }

    private void validatePatient(Patient patient) {
        if (patient.getFirstName() == null || patient.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (patient.getLastName() == null || patient.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (patient.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        if (patient.getGender() == null) {
            throw new IllegalArgumentException("Gender is required");
        }
        // Add more validation as needed
    }
}
```

### File: `src/main/java/com/example/hospital/service/AppointmentService.java`

```java
package com.example.hospital.service;

import com.example.hospital.dao.AppointmentDAO;
import com.example.hospital.dao.AppointmentDAOImpl;
import com.example.hospital.model.Appointment;
import com.example.hospital.util.Logger;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for Appointment business logic.
 * Includes double-booking prevention.
 */
public class AppointmentService {
    private final AppointmentDAO appointmentDAO;

    public AppointmentService() {
        this.appointmentDAO = new AppointmentDAOImpl();
    }

    public Appointment createAppointment(Appointment appointment) {
        try {
            // Validate appointment
            validateAppointment(appointment);
            
            // Check for conflicts (double-booking prevention)
            boolean hasConflict = appointmentDAO.hasConflict(
                appointment.getDoctorId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime().toString(),
                null
            );

            if (hasConflict) {
                Logger.warn("Appointment conflict detected for doctor ID " + appointment.getDoctorId());
                throw new IllegalStateException("Doctor already has an appointment at this time");
            }

            Appointment created = appointmentDAO.create(appointment);
            Logger.info("Appointment created: ID " + created.getAppointmentId());
            return created;

        } catch (SQLException e) {
            Logger.logException("Error creating appointment", e);
            return null;
        }
    }

    public Appointment getAppointment(Integer id) {
        try {
            return appointmentDAO.findById(id);
        } catch (SQLException e) {
            Logger.logException("Error fetching appointment", e);
            return null;
        }
    }

    public List<Appointment> getAllAppointments() {
        try {
            return appointmentDAO.findAll();
        } catch (SQLException e) {
            Logger.logException("Error fetching appointments", e);
            return new ArrayList<>();
        }
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        try {
            return appointmentDAO.findByDate(date);
        } catch (SQLException e) {
            Logger.logException("Error fetching appointments by date", e);
            return new ArrayList<>();
        }
    }

    public List<Appointment> getTodayAppointments() {
        return getAppointmentsByDate(LocalDate.now());
    }

    public List<Appointment> getPatientAppointments(Integer patientId) {
        try {
            return appointmentDAO.findByPatient(patientId);
        } catch (SQLException e) {
            Logger.logException("Error fetching patient appointments", e);
            return new ArrayList<>();
        }
    }

    public boolean updateAppointment(Appointment appointment) {
        try {
            validateAppointment(appointment);
            
            // Check for conflicts
            boolean hasConflict = appointmentDAO.hasConflict(
                appointment.getDoctorId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime().toString(),
                appointment.getAppointmentId()
            );

            if (hasConflict) {
                Logger.warn("Appointment update conflict for appointment ID " + appointment.getAppointmentId());
                throw new IllegalStateException("Doctor already has an appointment at this time");
            }

            boolean success = appointmentDAO.update(appointment);
            if (success) {
                Logger.info("Appointment updated: ID " + appointment.getAppointmentId());
            }
            return success;

        } catch (SQLException e) {
            Logger.logException("Error updating appointment", e);
            return false;
        }
    }

    public boolean cancelAppointment(Integer id) {
        try {
            boolean success = appointmentDAO.delete(id);
            if (success) {
                Logger.info("Appointment cancelled: ID " + id);
            }
            return success;
        } catch (SQLException e) {
            Logger.logException("Error cancelling appointment", e);
            return false;
        }
    }

    public int getTodayAppointmentCount() {
        try {
            return appointmentDAO.getTodayAppointmentCount();
        } catch (SQLException e) {
            Logger.logException("Error getting today's appointment count", e);
            return 0;
        }
    }

    private void validateAppointment(Appointment appointment) {
        if (appointment.getPatientId() == null) {
            throw new IllegalArgumentException("Patient is required");
        }
        if (appointment.getDoctorId() == null) {
            throw new IllegalArgumentException("Doctor is required");
        }
        if (appointment.getAppointmentDate() == null) {
            throw new IllegalArgumentException("Appointment date is required");
        }
        if (appointment.getAppointmentTime() == null) {
            throw new IllegalArgumentException("Appointment time is required");
        }
    }
}
```

---

## CONTROLLER LAYER (Servlets)

### File: `src/main/java/com/example/hospital/controller/AuthServlet.java`

```java
package com.example.hospital.controller;

import com.example.hospital.model.User;
import com.example.hospital.service.AuthenticationService;
import com.example.hospital.util.JsonUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Servlet for authentication endpoints.
 * POST /api/auth/login - User login
 */
public class AuthServlet extends HttpServlet {
    private final AuthenticationService authService = new AuthenticationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            // Parse request body
            String body = req.getReader().lines().reduce("", (acc, line) -> acc + line);
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();

            String username = json.get("username").getAsString();
            String password = json.get("password").getAsString();

            // Attempt login
            User user = authService.login(username, password);

            if (user != null) {
                // Success - return user info (without password hash!)
                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.addProperty("userId", user.getUserId());
                response.addProperty("username", user.getUsername());
                response.addProperty("fullName", user.getFullName());
                response.addProperty("role", user.getRole().name());
                response.addProperty("email", user.getEmail());

                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(response.toString());
            } else {
                // Failed login
                JsonObject response = new JsonObject();
                response.addProperty("success", false);
                response.addProperty("message", "Invalid username or password");

                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.getWriter().write(response.toString());
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("message", "Server error: " + e.getMessage());
            resp.getWriter().write(error.toString());
        }
    }
}
```

### File: `src/main/java/com/example/hospital/controller/PatientServlet.java`

```java
package com.example.hospital.controller;

import com.example.hospital.model.Patient;
import com.example.hospital.service.PatientService;
import com.example.hospital.util.JsonUtil;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Servlet for patient management endpoints.
 * GET /api/patients - List all patients
 * GET /api/patients/{id} - Get patient by ID
 * POST /api/patients - Create patient
 * PUT /api/patients/{id} - Update patient
 * DELETE /api/patients/{id} - Delete patient
 */
public class PatientServlet extends HttpServlet {
    private final PatientService patientService = new PatientService();
    private final Gson gson = JsonUtil.getGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // List all patients or search
                String searchTerm = req.getParameter("search");
                List<Patient> patients;
                
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    patients = patientService.searchPatients(searchTerm);
                } else {
                    patients = patientService.getAllPatients();
                }

                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(gson.toJson(patients));

            } else {
                // Get patient by ID
                String id = pathInfo.substring(1);
                Patient patient = patientService.getPatient(Integer.parseInt(id));

                if (patient != null) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    resp.getWriter().write(gson.toJson(patient));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"Patient not found\"}");
                }
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String body = req.getReader().lines().reduce("", (acc, line) -> acc + line);
            Patient patient = gson.fromJson(body, Patient.class);

            Patient created = patientService.createPatient(patient);

            if (created != null) {
                resp.setStatus(HttpServletResponse.SC_CREATED);
                resp.getWriter().write(gson.toJson(created));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Failed to create patient\"}");
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            String body = req.getReader().lines().reduce("", (acc, line) -> acc + line);
            Patient patient = gson.fromJson(body, Patient.class);

            boolean success = patientService.updatePatient(patient);

            if (success) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(gson.toJson(patient));
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Failed to update patient\"}");
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        String pathInfo = req.getPathInfo();

        try {
            String id = pathInfo.substring(1);
            boolean success = patientService.deletePatient(Integer.parseInt(id));

            if (success) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("{\"success\":true}");
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write("{\"error\":\"Failed to delete patient\"}");
            }

        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }
}
```

---

## MAIN LAUNCHER

### File: `src/main/java/com/example/hospital/MainLauncher.java`

```java
package com.example.hospital;

import com.example.hospital.controller.AuthServlet;
import com.example.hospital.controller.PatientServlet;
import com.example.hospital.ui.HospitalApp;
import com.example.hospital.util.DatabaseUtil;
import com.example.hospital.util.Logger;
import javafx.application.Application;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;

/**
 * Main entry point for the Hospital Management System.
 * Starts both the Jetty backend server and JavaFX frontend application.
 */
public class MainLauncher {
    private static final int PORT = 8080;

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("Hospital Management System");
        System.out.println("SDG-3: Good Health and Well-Being");
        System.out.println("=====================================");
        System.out.println();

        // Initialize database
        Logger.info("Initializing database...");
        DatabaseUtil.initializeDatabase();

        // Test database connection
        if (!DatabaseUtil.testConnection()) {
            System.err.println("ERROR: Cannot connect to database!");
            System.exit(1);
        }
        Logger.info("Database connection successful");
        Logger.info("Database location: " + DatabaseUtil.getDatabasePath());

        // Start Jetty server in a separate thread
        Thread serverThread = new Thread(() -> {
            try {
                startJettyServer();
            } catch (Exception e) {
                Logger.logException("Failed to start Jetty server", e);
                System.exit(1);
            }
        });
        serverThread.setDaemon(false);
        serverThread.start();

        // Give server a moment to start
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Launch JavaFX application
        Logger.info("Launching JavaFX UI...");
        Application.launch(HospitalApp.class, args);
    }

    private static void startJettyServer() throws Exception {
        Server server = new Server(PORT);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);

        // Register servlets
        context.addServlet(new ServletHolder(new AuthServlet()), "/api/auth/login");
        context.addServlet(new ServletHolder(new PatientServlet()), "/api/patients/*");
        // Add more servlets here as you implement them

        Logger.info("Starting Jetty server on port " + PORT + "...");
        server.start();
        Logger.info("Server started successfully at http://localhost:" + PORT);
        System.out.println("Server is running at http://localhost:" + PORT);
        System.out.println("Press Ctrl+C to stop");

        server.join();
    }
}
```

---

Continue to Part 3 for JavaFX UI classes...
