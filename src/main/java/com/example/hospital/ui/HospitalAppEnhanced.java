package com.example.hospital.ui;

import com.example.hospital.dao.*;
import com.example.hospital.model.*;
import com.example.hospital.service.BillingService;
import com.example.hospital.service.VideoMeetingService;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import at.favre.lib.crypto.bcrypt.BCrypt;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HospitalAppEnhanced extends Application {
    
    private String currentUsername;
    private String currentUserRole;
    private Integer currentUserId;
    private BillingService billingService;
    private VideoMeetingService videoMeetingService;
    private PatientHistoryDAO historyDAO;
    
    @Override
    public void start(Stage primaryStage) {
        billingService = new BillingService();
        videoMeetingService = new VideoMeetingService();
        historyDAO = new PatientHistoryDAOImpl();
        
        primaryStage.setTitle("Hospital Management System - Enhanced");
        showLoginScreen(primaryStage);
        primaryStage.show();
    }
    
    private void showLoginScreen(Stage stage) {
        VBox mainBox = new VBox(20);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setPadding(new Insets(40));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));
        loginBox.setMaxWidth(450);
        loginBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);");
        
        // Close button
        HBox topBox = new HBox();
        topBox.setAlignment(Pos.TOP_RIGHT);
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        Button closeBtn = new Button("✕");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #999; -fx-font-size: 18; -fx-padding: 0; -fx-min-width: 30; -fx-min-height: 30; -fx-cursor: hand;");
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-background-color: #fee; -fx-text-fill: #f44; -fx-font-size: 18; -fx-padding: 0; -fx-min-width: 30; -fx-min-height: 30; -fx-cursor: hand; -fx-background-radius: 15;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #999; -fx-font-size: 18; -fx-padding: 0; -fx-min-width: 30; -fx-min-height: 30; -fx-cursor: hand;"));
        closeBtn.setOnAction(e -> System.exit(0));
        topBox.getChildren().addAll(spacer1, closeBtn);
        
        Label title = new Label("⚕ Hospital Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#667eea"));
        
        Label subtitle = new Label("Secure Healthcare Platform");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#666666"));
        
        Separator sep1 = new Separator();
        sep1.setMaxWidth(300);
        
        Label userLabel = new Label("Username");
        userLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label passLabel = new Label("Password");
        passLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        
        // Password field with visibility toggle
        HBox passwordBox = new HBox(5);
        PasswordField passwordField = new PasswordField();
        TextField passwordVisible = new TextField();
        passwordVisible.setManaged(false);
        passwordVisible.setVisible(false);
        passwordField.setPromptText("Enter your password");
        passwordVisible.setPromptText("Enter your password");
        passwordField.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        passwordVisible.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        HBox.setHgrow(passwordField, Priority.ALWAYS);
        HBox.setHgrow(passwordVisible, Priority.ALWAYS);
        
        // Bind text properties
        passwordField.textProperty().bindBidirectional(passwordVisible.textProperty());
        
        Button toggleBtn = new Button("👁");
        toggleBtn.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #666; -fx-font-size: 14; -fx-padding: 10; -fx-cursor: hand; -fx-border-radius: 5; -fx-background-radius: 5;");
        toggleBtn.setOnAction(e -> {
            if (passwordField.isVisible()) {
                passwordField.setVisible(false);
                passwordField.setManaged(false);
                passwordVisible.setVisible(true);
                passwordVisible.setManaged(true);
                toggleBtn.setText("🔒");
            } else {
                passwordVisible.setVisible(false);
                passwordVisible.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
                toggleBtn.setText("👁");
            }
        });
        
        passwordBox.getChildren().addAll(passwordField, passwordVisible, toggleBtn);
        
        // Remember me checkbox
        CheckBox rememberMe = new CheckBox("Remember me");
        rememberMe.setFont(Font.font("System", 11));
        rememberMe.setTextFill(Color.web("#666"));
        
        Button loginBtn = new Button("🔐 Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle("-fx-background-color: #5568d3; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        
        Label message = new Label();
        message.setFont(Font.font("System", 12));
        message.setTextFill(Color.RED);
        message.setWrapText(true);
        message.setMaxWidth(380);
        
        Separator sep2 = new Separator();
        sep2.setMaxWidth(300);
        
        // Create account button
        HBox createBox = new HBox(5);
        createBox.setAlignment(Pos.CENTER);
        Label noAccountLabel = new Label("Don't have an account?");
        noAccountLabel.setFont(Font.font("System", 11));
        noAccountLabel.setTextFill(Color.web("#666"));
        
        Button createAccountBtn = new Button("Create Account");
        createAccountBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;");
        createAccountBtn.setOnMouseEntered(e -> createAccountBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #5568d3; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;"));
        createAccountBtn.setOnMouseExited(e -> createAccountBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;"));
        createAccountBtn.setOnAction(e -> showCreateAccountScreen(stage));
        
        createBox.getChildren().addAll(noAccountLabel, createAccountBtn);
        
        Label infoLabel = new Label("Default admin: admin / admin123");
        infoLabel.setFont(Font.font("System", 10));
        infoLabel.setTextFill(Color.web("#999999"));
        
        VBox creatorBox = new VBox(3);
        creatorBox.setAlignment(Pos.CENTER);
        creatorBox.setStyle("-fx-padding: 10 0 0 0;");
        
        Label creatorLabel = new Label("👨‍💻 Developed By");
        creatorLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
        creatorLabel.setTextFill(Color.web("#888888"));
        
        Label namesLabel = new Label("NISHIT | PAYAL | RIYA");
        namesLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        namesLabel.setTextFill(Color.web("#667eea"));
        
        Label contactLabel = new Label("📧 Contact: 0241cs222@niet.co.in");
        contactLabel.setFont(Font.font("System", 9));
        contactLabel.setTextFill(Color.web("#999999"));
        
        creatorBox.getChildren().addAll(creatorLabel, namesLabel, contactLabel);
        
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            
            if (username.isEmpty() || password.isEmpty()) {
                message.setText("⚠ Please enter both username and password");
                message.setTextFill(Color.web("#f44336"));
                return;
            }
            
            try {
                Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
                PreparedStatement stmt = conn.prepareStatement(
                    "SELECT id, password_hash, full_name, role FROM users WHERE username=?");
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String fullName = rs.getString("full_name");
                    String role = rs.getString("role");
                    Integer userId = rs.getInt("id");
                    
                    BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), storedHash);
                    
                    if (result.verified) {
                        currentUsername = fullName;
                        currentUserRole = role;
                        currentUserId = userId;
                        message.setText("✓ Login successful! Welcome " + fullName);
                        message.setTextFill(Color.web("#4caf50"));
                        showMainScreen(stage, fullName, role);
                    } else {
                        message.setText("❌ Invalid username or password");
                        message.setTextFill(Color.web("#f44336"));
                    }
                } else {
                    message.setText("❌ User not found. Create an account first.");
                    message.setTextFill(Color.web("#f44336"));
                }
                conn.close();
            } catch (Exception ex) {
                message.setText("⚠ Error: " + ex.getMessage());
                message.setTextFill(Color.web("#f44336"));
                ex.printStackTrace();
            }
        });
        
        passwordField.setOnAction(e -> loginBtn.fire());
        passwordVisible.setOnAction(e -> loginBtn.fire());
        
        loginBox.getChildren().addAll(topBox, title, subtitle, sep1, 
                                      userLabel, usernameField, passLabel, passwordBox, 
                                      rememberMe, loginBtn, message, sep2, createBox, infoLabel, creatorBox);
        mainBox.getChildren().add(loginBox);
        
        Scene scene = new Scene(mainBox, 550, 750);
        stage.setScene(scene);
    }
    
    private void showCreateAccountScreen(Stage stage) {
        VBox mainBox = new VBox(20);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setPadding(new Insets(40));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        VBox createBox = new VBox(15);
        createBox.setAlignment(Pos.CENTER);
        createBox.setPadding(new Insets(30));
        createBox.setMaxWidth(450);
        createBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);");
        
        Label title = new Label("📝 Create Account");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#667eea"));
        
        Label subtitle = new Label("Join our healthcare platform");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#666666"));
        
        Separator sep1 = new Separator();
        sep1.setMaxWidth(300);
        
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        
        Label fullNameLabel = new Label("Full Name:");
        fullNameLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Enter your full name");
        fullNameField.setPrefWidth(280);
        
        Label usernameLabel = new Label("Username:");
        usernameLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        usernameField.setPrefWidth(280);
        
        Label passwordLabel = new Label("Password:");
        passwordLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");
        passwordField.setPrefWidth(280);
        
        Label confirmLabel = new Label("Confirm:");
        confirmLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");
        confirmField.setPrefWidth(280);
        
        Label roleLabel = new Label("Role:");
        roleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("PATIENT", "DOCTOR", "NURSE", "ADMIN");
        roleCombo.setValue("PATIENT");
        roleCombo.setPrefWidth(280);
        
        form.add(fullNameLabel, 0, 0);
        form.add(fullNameField, 1, 0);
        form.add(usernameLabel, 0, 1);
        form.add(usernameField, 1, 1);
        form.add(passwordLabel, 0, 2);
        form.add(passwordField, 1, 2);
        form.add(confirmLabel, 0, 3);
        form.add(confirmField, 1, 3);
        form.add(roleLabel, 0, 4);
        form.add(roleCombo, 1, 4);
        
        Button createBtn = new Button("✓ Create Account");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;");
        createBtn.setOnMouseEntered(e -> createBtn.setStyle("-fx-background-color: #059669; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        createBtn.setOnMouseExited(e -> createBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        
        Label message = new Label();
        message.setFont(Font.font("System", 12));
        message.setWrapText(true);
        message.setMaxWidth(380);
        
        createBtn.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirm = confirmField.getText();
            String role = roleCombo.getValue();
            
            // Validation
            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                message.setText("⚠ Please fill all fields");
                message.setTextFill(Color.web("#f44336"));
                return;
            }
            
            if (password.length() < 6) {
                message.setText("⚠ Password must be at least 6 characters");
                message.setTextFill(Color.web("#f44336"));
                return;
            }
            
            if (!password.equals(confirm)) {
                message.setText("⚠ Passwords do not match");
                message.setTextFill(Color.web("#f44336"));
                return;
            }
            
            try {
                Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
                
                // Check if username exists
                PreparedStatement checkStmt = conn.prepareStatement("SELECT id FROM users WHERE username=?");
                checkStmt.setString(1, username);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next()) {
                    message.setText("⚠ Username already exists. Choose another.");
                    message.setTextFill(Color.web("#f44336"));
                    conn.close();
                    return;
                }
                
                // Create user
                String passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray());
                PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO users (username, password_hash, full_name, role, email, active, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, 1, datetime('now'))");
                stmt.setString(1, username);
                stmt.setString(2, passwordHash);
                stmt.setString(3, fullName);
                stmt.setString(4, role);
                stmt.setString(5, username + "@hospital.com");
                
                int result = stmt.executeUpdate();
                
                if (result > 0) {
                    message.setText("✓ Account created successfully! Redirecting to login...");
                    message.setTextFill(Color.web("#4caf50"));
                    
                    // Wait 1.5 seconds then show login
                    new Thread(() -> {
                        try {
                            Thread.sleep(1500);
                            javafx.application.Platform.runLater(() -> showLoginScreen(stage));
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }).start();
                } else {
                    message.setText("⚠ Error creating account. Try again.");
                    message.setTextFill(Color.web("#f44336"));
                }
                
                conn.close();
            } catch (Exception ex) {
                message.setText("⚠ Error: " + ex.getMessage());
                message.setTextFill(Color.web("#f44336"));
                ex.printStackTrace();
            }
        });
        
        Separator sep2 = new Separator();
        sep2.setMaxWidth(300);
        
        HBox backBox = new HBox(5);
        backBox.setAlignment(Pos.CENTER);
        Label haveAccountLabel = new Label("Already have an account?");
        haveAccountLabel.setFont(Font.font("System", 11));
        haveAccountLabel.setTextFill(Color.web("#666"));
        
        Button backBtn = new Button("Back to Login");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;");
        backBtn.setOnMouseEntered(e -> backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #5568d3; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;"));
        backBtn.setOnMouseExited(e -> backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 0; -fx-cursor: hand; -fx-underline: true;"));
        backBtn.setOnAction(e -> showLoginScreen(stage));
        
        backBox.getChildren().addAll(haveAccountLabel, backBtn);
        
        createBox.getChildren().addAll(title, subtitle, sep1, form, createBtn, message, sep2, backBox);
        mainBox.getChildren().add(createBox);
        
        Scene scene = new Scene(mainBox, 550, 680);
        stage.setScene(scene);
    }
    
    private void showMainScreen(Stage stage, String userName, String userRole) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f0f2f5;");
        
        // Top bar with modern design
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(20, 30, 20, 30));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(20);
        
        Label titleLabel = new Label("⚕ Hospital Management System");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.WHITE);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info card in top bar
        HBox userCard = new HBox(10);
        userCard.setAlignment(Pos.CENTER);
        userCard.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-background-radius: 20; -fx-padding: 8 15;");
        
        Label userIcon = new Label("👤");
        userIcon.setFont(Font.font(16));
        Label userLabel = new Label(userName);
        userLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        userLabel.setTextFill(Color.WHITE);
        Label roleLabel = new Label("(" + userRole + ")");
        roleLabel.setFont(Font.font("System", 12));
        roleLabel.setTextFill(Color.web("#E0E0E0"));
        
        Button logoutBtn = new Button("🚪 Logout");
        logoutBtn.setStyle("-fx-background-color: rgba(239,68,68,0.9); -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 15; -fx-font-weight: bold; -fx-cursor: hand;");
        logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 15; -fx-font-weight: bold; -fx-cursor: hand;"));
        logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle("-fx-background-color: rgba(239,68,68,0.9); -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 15; -fx-font-weight: bold; -fx-cursor: hand;"));
        logoutBtn.setOnAction(e -> showLoginScreen(stage));
        
        userCard.getChildren().addAll(userIcon, userLabel, roleLabel);
        topBar.getChildren().addAll(titleLabel, spacer, userCard, logoutBtn);
        root.setTop(topBar);
        
        // Left sidebar with modern design
        VBox sidebar = createModernSidebar(root, userRole);
        root.setLeft(sidebar);
        
        // Show dashboard by default
        showDashboardView(root);
        
        Scene scene = new Scene(root, 1400, 850);
        stage.setScene(scene);
    }
    
    private VBox createModernSidebar(BorderPane root, String userRole) {
        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(25, 15, 25, 15));
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #2c3e50, #1a252f);");
        sidebar.setPrefWidth(250);
        
        Label menuLabel = new Label("📋 MAIN MENU");
        menuLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        menuLabel.setTextFill(Color.web("#95a5a6"));
        menuLabel.setPadding(new Insets(0, 0, 15, 5));
        
        Button dashboardBtn = createModernMenuButton("🏠 Dashboard", () -> showDashboardView(root), true);
        Button patientsBtn = createModernMenuButton("👥 Patients", () -> showPatientsView(root), false);
        Button appointmentsBtn = createModernMenuButton("📅 Appointments", () -> showAppointmentsView(root), false);
        Button billingBtn = createModernMenuButton("💰 Billing", () -> showBillingView(root), false);
        Button historyBtn = createModernMenuButton("📊 Medical Records", () -> showHistoryView(root), false);
        Button videoBtn = createModernMenuButton("🎥 Video Calls", () -> showVideoCallsView(root), false);
        
        sidebar.getChildren().addAll(menuLabel, dashboardBtn, patientsBtn, appointmentsBtn, billingBtn, historyBtn, videoBtn);
        
        if ("PATIENT".equals(userRole)) {
            Separator sep = new Separator();
            sep.setPadding(new Insets(10, 0, 10, 0));
            Label patientLabel = new Label("👤 PATIENT");
            patientLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
            patientLabel.setTextFill(Color.web("#95a5a6"));
            patientLabel.setPadding(new Insets(0, 0, 10, 5));
            Button myAppointmentsBtn = createModernMenuButton("📝 My Appointments", () -> showPatientBookingView(root), false);
            sidebar.getChildren().addAll(sep, patientLabel, myAppointmentsBtn);
        }
        
        // Add spacing at bottom
        Region bottomSpacer = new Region();
        VBox.setVgrow(bottomSpacer, Priority.ALWAYS);
        
        // Version info at bottom
        VBox versionBox = new VBox(5);
        versionBox.setAlignment(Pos.CENTER);
        versionBox.setStyle("-fx-padding: 15; -fx-background-color: rgba(0,0,0,0.2); -fx-background-radius: 10;");
        Label versionLabel = new Label("Version 2.0");
        versionLabel.setFont(Font.font("System", 10));
        versionLabel.setTextFill(Color.web("#95a5a6"));
        Label developersLabel = new Label("NISHIT | PAYAL | RIYA");
        developersLabel.setFont(Font.font("System", FontWeight.BOLD, 9));
        developersLabel.setTextFill(Color.web("#667eea"));
        versionBox.getChildren().addAll(versionLabel, developersLabel);
        
        sidebar.getChildren().addAll(bottomSpacer, versionBox);
        
        return sidebar;
    }
    
    private Button createModernMenuButton(String text, Runnable action, boolean isActive) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        
        if (isActive) {
            btn.setStyle("-fx-background-color: rgba(102,126,234,0.25); -fx-text-fill: white; -fx-padding: 14; -fx-background-radius: 10; -fx-cursor: hand; -fx-border-color: #667eea; -fx-border-width: 0 0 0 4; -fx-border-radius: 10;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b0b9c3; -fx-padding: 14; -fx-background-radius: 10; -fx-cursor: hand;");
            btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-text-fill: white; -fx-padding: 14; -fx-background-radius: 10; -fx-cursor: hand;"));
            btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b0b9c3; -fx-padding: 14; -fx-background-radius: 10; -fx-cursor: hand;"));
        }
        
        btn.setOnAction(e -> action.run());
        return btn;
    }
    
    private void showDashboardView(BorderPane root) {
        VBox content = new VBox(25);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f0f2f5;");
        
        Label pageTitle = new Label("🏠 Dashboard");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 28));
        pageTitle.setTextFill(Color.web("#1f2937"));
        
        Label subtitle = new Label("Overview of your hospital management system");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#6b7280"));
        
        // Statistics Cards Row
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER);
        
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            
            // Patient count
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery("SELECT COUNT(*) as count FROM patients");
            int patientCount = rs1.next() ? rs1.getInt("count") : 0;
            
            // Appointment count  
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery("SELECT COUNT(*) as count FROM appointments");
            int appointmentCount = rs2.next() ? rs2.getInt("count") : 0;
            
            // Doctor count
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery("SELECT COUNT(*) as count FROM doctors");
            int doctorCount = rs3.next() ? rs3.getInt("count") : 0;
            
            // Today's appointments
            Statement stmt4 = conn.createStatement();
            ResultSet rs4 = stmt4.executeQuery("SELECT COUNT(*) as count FROM appointments WHERE appointment_date = date('now')");
            int todayCount = rs4.next() ? rs4.getInt("count") : 0;
            
            conn.close();
            
            statsRow.getChildren().addAll(
                createStatCard("👥", "Total Patients", String.valueOf(patientCount), "#667eea"),
                createStatCard("📅", "Appointments", String.valueOf(appointmentCount), "#10b981"),
                createStatCard("👨‍⚕️", "Doctors", String.valueOf(doctorCount), "#f59e0b"),
                createStatCard("📆", "Today", String.valueOf(todayCount), "#ef4444")
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Recent Activity Section
        VBox activitySection = new VBox(15);
        activitySection.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 2);");
        
        Label activityTitle = new Label("📋 Recent Activity");
        activityTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        activityTitle.setTextFill(Color.web("#1f2937"));
        
        TextArea activityArea = new TextArea();
        activityArea.setEditable(false);
        activityArea.setPrefHeight(250);
        activityArea.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13; -fx-background-color: #f9fafb; -fx-border-color: #e5e7eb; -fx-border-radius: 8; -fx-background-radius: 8;");
        loadRecentActivity(activityArea);
        
        activitySection.getChildren().addAll(activityTitle, activityArea);
        
        content.getChildren().addAll(pageTitle, subtitle, statsRow, activitySection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f0f2f5; -fx-background-color: #f0f2f5;");
        
        root.setCenter(scrollPane);
    }
    
    private VBox createStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(250);
        card.setPrefHeight(140);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 2); -fx-cursor: hand;");
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(40));
        iconLabel.setTextFill(Color.web(color));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.web("#1f2937"));
        
        Label textLabel = new Label(label);
        textLabel.setFont(Font.font("System", 14));
        textLabel.setTextFill(Color.web("#6b7280"));
        
        card.getChildren().addAll(iconLabel, valueLabel, textLabel);
        
        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, " + color.replace("#", "rgba(") + ",0.25), 20, 0, 0, 5); -fx-cursor: hand; -fx-scale-x: 1.03; -fx-scale-y: 1.03;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 15, 0, 0, 2); -fx-cursor: hand;"));
        
        return card;
    }
    
    private void loadRecentActivity(TextArea area) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT 'Appointment' as type, a.id, p.name as patient, d.name as doctor, a.appointment_date, a.appointment_time " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC LIMIT 10");
            
            StringBuilder activity = new StringBuilder();
            activity.append("═══════════════════════════════════════════════════════════════════\n");
            activity.append(String.format("%-8s %-20s %-20s %-12s %-10s\n", "Type", "Patient", "Doctor", "Date", "Time"));
            activity.append("═══════════════════════════════════════════════════════════════════\n");
            
            while (rs.next()) {
                activity.append(String.format("%-8s %-20s %-20s %-12s %-10s\n",
                    "📅 Appt",
                    rs.getString("patient") != null ? rs.getString("patient").substring(0, Math.min(20, rs.getString("patient").length())) : "N/A",
                    rs.getString("doctor") != null ? rs.getString("doctor").substring(0, Math.min(20, rs.getString("doctor").length())) : "N/A",
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time") != null ? rs.getString("appointment_time") : "N/A"
                ));
            }
            
            area.setText(activity.toString());
            conn.close();
        } catch (Exception e) {
            area.setText("⚠ Unable to load recent activity\n" + e.getMessage());
        }
    }
    
    private VBox createSidebar(BorderPane root, String userRole) {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #2c3e50;");
        sidebar.setPrefWidth(220);
        
        Label menuLabel = new Label("📋 MENU");
        menuLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        menuLabel.setTextFill(Color.WHITE);
        menuLabel.setPadding(new Insets(0, 0, 10, 0));
        
        Button patientsBtn = createMenuButton("👥 Patients", () -> showPatientsView(root));
        Button appointmentsBtn = createMenuButton("📅 Appointments", () -> showAppointmentsView(root));
        Button billingBtn = createMenuButton("💰 Billing", () -> showBillingView(root));
        Button historyBtn = createMenuButton("📊 Patient History", () -> showHistoryView(root));
        Button videoBtn = createMenuButton("🎥 Video Calls", () -> showVideoCallsView(root));
        
        sidebar.getChildren().addAll(menuLabel, patientsBtn, appointmentsBtn, billingBtn, historyBtn, videoBtn);
        
        // Patient-specific features
        if ("PATIENT".equals(userRole)) {
            Button myAppointmentsBtn = createMenuButton("📝 Book Appointment", () -> showPatientBookingView(root));
            sidebar.getChildren().add(myAppointmentsBtn);
        }
        
        return sidebar;
    }
    
    private Button createMenuButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 12; -fx-font-size: 13; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-padding: 12; -fx-font-size: 13; -fx-cursor: hand; -fx-background-radius: 5;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 12; -fx-font-size: 13; -fx-cursor: hand;"));
        btn.setOnAction(e -> action.run());
        return btn;
    }
    
    private void showPatientsView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("👥 Patients Management");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        // Patient list
        VBox listSection = new VBox(10);
        listSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        TextArea patientArea = new TextArea();
        patientArea.setPrefHeight(300);
        patientArea.setEditable(false);
        patientArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12;");
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> loadPatients(patientArea));
        
        listSection.getChildren().addAll(new Label("Patient List:"), patientArea, refreshBtn);
        
        // Add patient form
        VBox addSection = new VBox(10);
        addSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label addTitle = new Label("➕ Add New Patient");
        addTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        TextField nameField = new TextField();
        nameField.setPromptText("Patient Name");
        TextField ageField = new TextField();
        ageField.setPromptText("Age");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        
        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Age:"), 0, 1);
        form.add(ageField, 1, 1);
        form.add(new Label("Phone:"), 0, 2);
        form.add(phoneField, 1, 2);
        form.add(new Label("Email:"), 0, 3);
        form.add(emailField, 1, 3);
        
        Button addBtn = new Button("✓ Add Patient");
        addBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Label addMessage = new Label();
        
        addBtn.setOnAction(e -> {
            if (addPatient(nameField.getText(), ageField.getText(), phoneField.getText(), emailField.getText())) {
                addMessage.setText("✓ Patient added successfully!");
                addMessage.setTextFill(Color.web("#10b981"));
                nameField.clear();
                ageField.clear();
                phoneField.clear();
                emailField.clear();
                refreshBtn.fire();
            } else {
                addMessage.setText("⚠ Error adding patient");
                addMessage.setTextFill(Color.RED);
            }
        });
        
        addSection.getChildren().addAll(addTitle, form, addBtn, addMessage);
        
        content.getChildren().addAll(pageTitle, listSection, addSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        refreshBtn.fire();
    }
    
    private void showBillingView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("💰 Billing Management");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        // Billing list
        VBox listSection = new VBox(10);
        listSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        TextArea billingArea = new TextArea();
        billingArea.setPrefHeight(300);
        billingArea.setEditable(false);
        billingArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");
        
        Button refreshBtn = new Button("🔄 Refresh Billings");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> loadBillings(billingArea));
        
        listSection.getChildren().addAll(new Label("Billing Records:"), billingArea, refreshBtn);
        
        // Create billing form
        VBox createSection = new VBox(10);
        createSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label createTitle = new Label("➕ Create New Invoice");
        createTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        ComboBox<String> patientCombo = new ComboBox<>();
        patientCombo.setPromptText("Select Patient");
        patientCombo.setPrefWidth(250);
        loadPatientsToCombo(patientCombo);
        
        TextField descField = new TextField();
        descField.setPromptText("Description");
        TextField amountField = new TextField();
        amountField.setPromptText("Amount");
        ComboBox<String> paymentMethodBox = new ComboBox<>(FXCollections.observableArrayList(
            "CASH", "CREDIT_CARD", "DEBIT_CARD", "INSURANCE", "UPI", "NET_BANKING"));
        paymentMethodBox.setPromptText("Payment Method");
        
        form.add(new Label("Patient:"), 0, 0);
        form.add(patientCombo, 1, 0);
        form.add(new Label("Description:"), 0, 1);
        form.add(descField, 1, 1);
        form.add(new Label("Amount:"), 0, 2);
        form.add(amountField, 1, 2);
        form.add(new Label("Payment Method:"), 0, 3);
        form.add(paymentMethodBox, 1, 3);
        
        Button createBtn = new Button("💳 Create Invoice");
        createBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Label createMessage = new Label();
        
        createBtn.setOnAction(e -> {
            try {
                // Validation
                if (patientCombo.getValue() == null) {
                    createMessage.setText("⚠ Please select a patient");
                    createMessage.setTextFill(Color.RED);
                    return;
                }
                if (amountField.getText().trim().isEmpty()) {
                    createMessage.setText("⚠ Please enter amount");
                    createMessage.setTextFill(Color.RED);
                    return;
                }
                
                Billing billing = new Billing();
                billing.setPatientId(extractId(patientCombo.getValue()));
                billing.setDescription(descField.getText());
                BigDecimal amount = new BigDecimal(amountField.getText());
                billing.setSubtotal(amount);
                billing.calculateTax(18.0);
                if (paymentMethodBox.getValue() != null) {
                    billing.setPaymentMethod(Billing.PaymentMethod.valueOf(paymentMethodBox.getValue()));
                }
                billing.setCreatedBy(currentUserId);
                
                Integer id = billingService.createBilling(billing);
                if (id != null) {
                    createMessage.setText("✓ Invoice created: " + billing.getInvoiceNumber());
                    createMessage.setTextFill(Color.web("#10b981"));
                    patientCombo.setValue(null);
                    descField.clear();
                    amountField.clear();
                    paymentMethodBox.setValue(null);
                    refreshBtn.fire();
                } else {
                    createMessage.setText("⚠ Error creating invoice. Check patient ID.");
                    createMessage.setTextFill(Color.RED);
                }
            } catch (NumberFormatException ex) {
                createMessage.setText("⚠ Invalid amount format");
                createMessage.setTextFill(Color.RED);
            } catch (Exception ex) {
                createMessage.setText("⚠ Error: " + ex.getMessage());
                createMessage.setTextFill(Color.RED);
                ex.printStackTrace();
            }
        });
        
        createSection.getChildren().addAll(createTitle, form, createBtn, createMessage);
        
        content.getChildren().addAll(pageTitle, listSection, createSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        refreshBtn.fire();
    }
    
    private void showHistoryView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("📊 Patient History Reports");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        // History list
        VBox listSection = new VBox(10);
        listSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        TextArea historyArea = new TextArea();
        historyArea.setPrefHeight(400);
        historyArea.setEditable(false);
        historyArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");
        
        HBox searchBox = new HBox(10);
        TextField patientSearchField = new TextField();
        patientSearchField.setPromptText("Enter Patient ID to view history");
        Button searchBtn = new Button("🔍 Search");
        searchBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;");
        
        Button refreshBtn = new Button("🔄 Show All");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 8 20; -fx-background-radius: 5;");
        
        searchBox.getChildren().addAll(patientSearchField, searchBtn, refreshBtn);
        
        searchBtn.setOnAction(e -> {
            try {
                int patientId = Integer.parseInt(patientSearchField.getText());
                loadPatientHistory(historyArea, patientId);
            } catch (NumberFormatException ex) {
                historyArea.setText("⚠ Please enter a valid patient ID");
            }
        });
        
        refreshBtn.setOnAction(e -> loadAllHistory(historyArea));
        
        listSection.getChildren().addAll(new Label("Medical History Records:"), searchBox, historyArea);
        
        // Add history record form
        VBox addSection = new VBox(10);
        addSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label addTitle = new Label("➕ Add Medical Record");
        addTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        TextField patientIdField = new TextField();
        patientIdField.setPromptText("Patient ID");
        TextField diagnosisField = new TextField();
        diagnosisField.setPromptText("Diagnosis");
        TextArea prescriptionArea = new TextArea();
        prescriptionArea.setPromptText("Prescription");
        prescriptionArea.setPrefRowCount(3);
        TextArea notesArea = new TextArea();
        notesArea.setPromptText("Notes");
        notesArea.setPrefRowCount(3);
        
        form.add(new Label("Patient ID:"), 0, 0);
        form.add(patientIdField, 1, 0);
        form.add(new Label("Diagnosis:"), 0, 1);
        form.add(diagnosisField, 1, 1);
        form.add(new Label("Prescription:"), 0, 2);
        form.add(prescriptionArea, 1, 2);
        form.add(new Label("Notes:"), 0, 3);
        form.add(notesArea, 1, 3);
        
        Button addBtn = new Button("✓ Add Record");
        addBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Label addMessage = new Label();
        
        addBtn.setOnAction(e -> {
            try {
                PatientHistoryRecord record = new PatientHistoryRecord();
                record.setPatientId(Integer.parseInt(patientIdField.getText()));
                record.setDiagnosis(diagnosisField.getText());
                record.setPrescription(prescriptionArea.getText());
                record.setNotes(notesArea.getText());
                record.setCreatedBy(currentUserId);
                
                Integer id = historyDAO.createHistoryRecord(record);
                if (id != null) {
                    addMessage.setText("✓ Medical record added successfully!");
                    addMessage.setTextFill(Color.web("#10b981"));
                    patientIdField.clear();
                    diagnosisField.clear();
                    prescriptionArea.clear();
                    notesArea.clear();
                    refreshBtn.fire();
                } else {
                    addMessage.setText("⚠ Error adding record");
                    addMessage.setTextFill(Color.RED);
                }
            } catch (Exception ex) {
                addMessage.setText("⚠ Error: " + ex.getMessage());
                addMessage.setTextFill(Color.RED);
            }
        });
        
        addSection.getChildren().addAll(addTitle, form, addBtn, addMessage);
        
        content.getChildren().addAll(pageTitle, listSection, addSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        refreshBtn.fire();
    }
    
    private void showAppointmentsView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("📅 Appointments");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        VBox listSection = new VBox(10);
        listSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        TextArea appointmentArea = new TextArea();
        appointmentArea.setPrefHeight(300);
        appointmentArea.setEditable(false);
        appointmentArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");
        
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> loadAppointments(appointmentArea));
        
        listSection.getChildren().addAll(new Label("Appointment List:"), appointmentArea, refreshBtn);
        
        // Book appointment form
        VBox bookSection = new VBox(10);
        bookSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label bookTitle = new Label("➕ Book New Appointment");
        bookTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        TextField patientIdField = new TextField();
        patientIdField.setPromptText("Patient ID");
        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Doctor ID");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField timeField = new TextField();
        timeField.setPromptText("HH:MM (e.g., 14:30)");
        TextField reasonField = new TextField();
        reasonField.setPromptText("Reason for visit");
        
        form.add(new Label("Patient ID:"), 0, 0);
        form.add(patientIdField, 1, 0);
        form.add(new Label("Doctor ID:"), 0, 1);
        form.add(doctorIdField, 1, 1);
        form.add(new Label("Date:"), 0, 2);
        form.add(datePicker, 1, 2);
        form.add(new Label("Time:"), 0, 3);
        form.add(timeField, 1, 3);
        form.add(new Label("Reason:"), 0, 4);
        form.add(reasonField, 1, 4);
        
        Button bookBtn = new Button("📅 Book Appointment");
        bookBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Label bookMessage = new Label();
        
        bookBtn.setOnAction(e -> {
            if (bookAppointment(patientIdField.getText(), doctorIdField.getText(), 
                               datePicker.getValue(), timeField.getText(), reasonField.getText())) {
                bookMessage.setText("✓ Appointment booked successfully!");
                bookMessage.setTextFill(Color.web("#10b981"));
                patientIdField.clear();
                doctorIdField.clear();
                timeField.clear();
                reasonField.clear();
                refreshBtn.fire();
            } else {
                bookMessage.setText("⚠ Error booking appointment");
                bookMessage.setTextFill(Color.RED);
            }
        });
        
        bookSection.getChildren().addAll(bookTitle, form, bookBtn, bookMessage);
        
        content.getChildren().addAll(pageTitle, listSection, bookSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        refreshBtn.fire();
    }
    
    private void showVideoCallsView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("🎥 Video Consultations");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        // Meetings list
        VBox listSection = new VBox(10);
        listSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        TextArea meetingsArea = new TextArea();
        meetingsArea.setPrefHeight(300);
        meetingsArea.setEditable(false);
        meetingsArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");
        
        Button refreshBtn = new Button("🔄 Refresh Meetings");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> loadVideoMeetings(meetingsArea));
        
        listSection.getChildren().addAll(new Label("Scheduled Video Meetings:"), meetingsArea, refreshBtn);
        
        // Schedule meeting form
        VBox scheduleSection = new VBox(10);
        scheduleSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label scheduleTitle = new Label("➕ Schedule Video Consultation");
        scheduleTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        ComboBox<String> patientCombo = new ComboBox<>();
        patientCombo.setPromptText("Select Patient");
        patientCombo.setPrefWidth(250);
        loadPatientsToCombo(patientCombo);
        
        ComboBox<String> doctorCombo = new ComboBox<>();
        doctorCombo.setPromptText("Select Doctor");
        doctorCombo.setPrefWidth(250);
        loadDoctorsToCombo(doctorCombo);
        
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField timeField = new TextField();
        timeField.setPromptText("HH:MM (e.g., 14:30)");
        TextField purposeField = new TextField();
        purposeField.setPromptText("Purpose of consultation");
        TextField durationField = new TextField("30");
        durationField.setPromptText("Duration (minutes)");
        
        form.add(new Label("Patient:"), 0, 0);
        form.add(patientCombo, 1, 0);
        form.add(new Label("Doctor:"), 0, 1);
        form.add(doctorCombo, 1, 1);
        form.add(new Label("Date:"), 0, 2);
        form.add(datePicker, 1, 2);
        form.add(new Label("Time:"), 0, 3);
        form.add(timeField, 1, 3);
        form.add(new Label("Duration (min):"), 0, 4);
        form.add(durationField, 1, 4);
        form.add(new Label("Purpose:"), 0, 5);
        form.add(purposeField, 1, 5);
        
        Button scheduleBtn = new Button("📅 Schedule Meeting");
        scheduleBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        TextField meetingIdField = new TextField();
        meetingIdField.setPromptText("Meeting ID to join");
        Button joinBtn = new Button("🎥 Join Video Call");
        joinBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5;");
        
        Label scheduleMessage = new Label();
        
        // Meeting link display area (initially hidden)
        VBox meetingLinkBox = new VBox(15);
        meetingLinkBox.setStyle("-fx-background-color: #f0fdf4; -fx-padding: 20; -fx-border-color: #10b981; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;");
        meetingLinkBox.setVisible(false);
        meetingLinkBox.setManaged(false);
        
        Label successTitle = new Label("✅ Meeting Scheduled Successfully!");
        successTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        successTitle.setTextFill(Color.web("#10b981"));
        
        Label meetingInfoLabel = new Label();
        meetingInfoLabel.setFont(Font.font("System", 13));
        meetingInfoLabel.setWrapText(true);
        
        Label linkTitleLabel = new Label("🔗 Meeting Link:");
        linkTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        
        TextField generatedLinkField = new TextField();
        generatedLinkField.setEditable(false);
        generatedLinkField.setStyle("-fx-font-size: 12; -fx-padding: 10; -fx-background-color: white;");
        
        HBox linkButtonsBox = new HBox(10);
        
        Button copyLinkBtn = new Button("📋 Copy Link");
        copyLinkBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        
        Button joinNowBtn = new Button("🎥 Join Now");
        joinNowBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        
        Button shareBtn = new Button("📤 Share");
        shareBtn.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5;");
        
        linkButtonsBox.getChildren().addAll(copyLinkBtn, joinNowBtn, shareBtn);
        
        Label shareInfoLabel = new Label("💡 Share this link with the patient via Email, WhatsApp, SMS, or any messaging app");
        shareInfoLabel.setFont(Font.font("System", 11));
        shareInfoLabel.setTextFill(Color.web("#666"));
        shareInfoLabel.setWrapText(true);
        
        meetingLinkBox.getChildren().addAll(successTitle, meetingInfoLabel, linkTitleLabel, generatedLinkField, linkButtonsBox, shareInfoLabel);
        
        scheduleBtn.setOnAction(e -> {
            try {
                // Validation
                if (patientCombo.getValue() == null) {
                    scheduleMessage.setText("⚠ Please select a patient");
                    scheduleMessage.setTextFill(Color.RED);
                    meetingLinkBox.setVisible(false);
                    meetingLinkBox.setManaged(false);
                    return;
                }
                if (doctorCombo.getValue() == null) {
                    scheduleMessage.setText("⚠ Please select a doctor");
                    scheduleMessage.setTextFill(Color.RED);
                    meetingLinkBox.setVisible(false);
                    meetingLinkBox.setManaged(false);
                    return;
                }
                if (timeField.getText().trim().isEmpty()) {
                    scheduleMessage.setText("⚠ Please enter time");
                    scheduleMessage.setTextFill(Color.RED);
                    meetingLinkBox.setVisible(false);
                    meetingLinkBox.setManaged(false);
                    return;
                }
                
                VideoMeeting meeting = new VideoMeeting();
                // Extract ID from "ID: Name" format
                meeting.setPatientId(extractId(patientCombo.getValue()));
                meeting.setDoctorId(extractId(doctorCombo.getValue()));
                
                LocalDate date = datePicker.getValue();
                LocalTime time = LocalTime.parse(timeField.getText());
                meeting.setScheduledTime(LocalDateTime.of(date, time));
                
                meeting.setDurationMinutes(Integer.parseInt(durationField.getText()));
                meeting.setPurpose(purposeField.getText());
                meeting.setCreatedBy(currentUserId);
                
                Integer id = videoMeetingService.createMeeting(meeting);
                if (id != null && meeting.getMeetingUrl() != null) {
                    // Meeting was created successfully - use the meeting object directly
                    // (The service already generated the URL before saving)
                    
                    // Show success message
                    scheduleMessage.setText("✓ Meeting #" + id + " scheduled successfully!");
                    scheduleMessage.setTextFill(Color.web("#10b981"));
                    
                    // Display meeting link box
                    meetingInfoLabel.setText(String.format(
                        "Meeting ID: %d\nRoom: %s\nScheduled: %s\nDuration: %d minutes",
                        id,
                        meeting.getRoomName(),
                        meeting.getScheduledTime().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a")),
                        meeting.getDurationMinutes()
                    ));
                    
                    final String meetingUrl = meeting.getMeetingUrl();
                    final String roomName = meeting.getRoomName();
                    generatedLinkField.setText(meetingUrl);
                    
                    meetingLinkBox.setVisible(true);
                    meetingLinkBox.setManaged(true);
                    
                    // Copy link button action
                    copyLinkBtn.setOnAction(evt -> {
                        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
                        javafx.scene.input.ClipboardContent clipContent = new javafx.scene.input.ClipboardContent();
                        clipContent.putString(meetingUrl);
                        clipboard.setContent(clipContent);
                        copyLinkBtn.setText("✓ Copied!");
                        new Thread(() -> {
                            try {
                                Thread.sleep(2000);
                                javafx.application.Platform.runLater(() -> copyLinkBtn.setText("📋 Copy Link"));
                            } catch (InterruptedException ex) {}
                        }).start();
                    });
                    
                    // Join now button action
                    joinNowBtn.setOnAction(evt -> {
                        VideoCallWindow videoWindow = new VideoCallWindow(
                            meetingUrl, 
                            roomName, 
                            currentUsername
                        );
                        videoWindow.show();
                        videoMeetingService.startMeeting(id);
                    });
                    
                    // Share button action
                    shareBtn.setOnAction(evt -> {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Share Meeting Link");
                        alert.setHeaderText("Share this link with the patient:");
                        alert.setContentText(meetingUrl + "\n\nYou can send this via:\n• Email\n• WhatsApp\n• SMS\n• Any messaging app");
                        alert.showAndWait();
                    });
                    
                    // Clear form
                    patientCombo.setValue(null);
                    doctorCombo.setValue(null);
                    timeField.clear();
                    purposeField.clear();
                    refreshBtn.fire();
                } else {
                    scheduleMessage.setText("⚠ Error scheduling meeting. Check patient/doctor IDs.");
                    scheduleMessage.setTextFill(Color.RED);
                    meetingLinkBox.setVisible(false);
                    meetingLinkBox.setManaged(false);
                }
            } catch (NumberFormatException ex) {
                scheduleMessage.setText("⚠ Invalid time format. Use HH:MM (e.g., 14:30)");
                scheduleMessage.setTextFill(Color.RED);
                meetingLinkBox.setVisible(false);
                meetingLinkBox.setManaged(false);
            } catch (Exception ex) {
                scheduleMessage.setText("⚠ Error: " + ex.getMessage());
                scheduleMessage.setTextFill(Color.RED);
                meetingLinkBox.setVisible(false);
                meetingLinkBox.setManaged(false);
                ex.printStackTrace();
            }
        });
        
        joinBtn.setOnAction(e -> {
            try {
                int meetingId = Integer.parseInt(meetingIdField.getText());
                VideoMeeting meeting = videoMeetingService.getMeetingById(meetingId);
                if (meeting != null) {
                    VideoCallWindow videoWindow = new VideoCallWindow(
                        meeting.getMeetingUrl(), 
                        meeting.getRoomName(), 
                        currentUsername
                    );
                    videoWindow.show();
                    videoMeetingService.startMeeting(meetingId);
                } else {
                    scheduleMessage.setText("⚠ Meeting not found");
                    scheduleMessage.setTextFill(Color.RED);
                }
            } catch (Exception ex) {
                scheduleMessage.setText("⚠ Error: " + ex.getMessage());
                scheduleMessage.setTextFill(Color.RED);
            }
        });
        
        HBox joinBox = new HBox(10);
        joinBox.getChildren().addAll(meetingIdField, joinBtn);
        
        scheduleSection.getChildren().addAll(scheduleTitle, form, scheduleBtn, scheduleMessage, 
                                             meetingLinkBox, new Separator(), 
                                             new Label("Join Existing Meeting:"), joinBox);
        
        content.getChildren().addAll(pageTitle, listSection, scheduleSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        refreshBtn.fire();
    }
    
    private void showPatientBookingView(BorderPane root) {
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        Label pageTitle = new Label("📝 Book Your Appointment");
        pageTitle.setFont(Font.font("System", FontWeight.BOLD, 24));
        pageTitle.setTextFill(Color.web("#2c3e50"));
        
        VBox bookSection = new VBox(15);
        bookSection.setStyle("-fx-background-color: white; -fx-padding: 30; -fx-background-radius: 10;");
        bookSection.setMaxWidth(600);
        
        Label info = new Label("Schedule an appointment with our medical professionals");
        info.setFont(Font.font("System", 14));
        info.setTextFill(Color.web("#666666"));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        
        TextField doctorIdField = new TextField();
        doctorIdField.setPromptText("Doctor ID");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        TextField timeField = new TextField();
        timeField.setPromptText("HH:MM (e.g., 10:00)");
        TextArea reasonArea = new TextArea();
        reasonArea.setPromptText("Reason for appointment");
        reasonArea.setPrefRowCount(4);
        
        form.add(new Label("Doctor ID:"), 0, 0);
        form.add(doctorIdField, 1, 0);
        form.add(new Label("Preferred Date:"), 0, 1);
        form.add(datePicker, 1, 1);
        form.add(new Label("Preferred Time:"), 0, 2);
        form.add(timeField, 1, 2);
        form.add(new Label("Reason:"), 0, 3);
        form.add(reasonArea, 1, 3);
        
        Button bookBtn = new Button("📅 Book Appointment");
        bookBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 12 40; -fx-font-size: 14; -fx-background-radius: 5;");
        
        Label message = new Label();
        message.setFont(Font.font("System", 13));
        
        bookBtn.setOnAction(e -> {
            // For patient users, use their own patient ID
            if (bookAppointmentForPatient(doctorIdField.getText(), datePicker.getValue(), 
                                         timeField.getText(), reasonArea.getText())) {
                message.setText("✓ Your appointment has been booked successfully!");
                message.setTextFill(Color.web("#10b981"));
                doctorIdField.clear();
                timeField.clear();
                reasonArea.clear();
            } else {
                message.setText("⚠ Error booking appointment. Please try again.");
                message.setTextFill(Color.RED);
            }
        });
        
        bookSection.getChildren().addAll(info, form, bookBtn, message);
        
        content.getChildren().add(pageTitle);
        content.getChildren().add(bookSection);
        content.setAlignment(Pos.TOP_CENTER);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa;");
        
        root.setCenter(scrollPane);
    }
    
    // Helper methods
    
    private void loadPatients(TextArea area) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM patients ORDER BY id");
            
            StringBuilder list = new StringBuilder();
            list.append(String.format("%-5s %-25s %-5s %-15s %-30s\n", "ID", "Name", "Age", "Phone", "Email"));
            list.append("=".repeat(85)).append("\n");
            
            while (rs.next()) {
                list.append(String.format("%-5d %-25s %-5d %-15s %-30s\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("phone"),
                    rs.getString("email") != null ? rs.getString("email") : "N/A"
                ));
            }
            area.setText(list.toString());
            conn.close();
        } catch (Exception ex) {
            area.setText("⚠ Error loading patients: " + ex.getMessage());
        }
    }
    
    private boolean addPatient(String name, String age, String phone, String email) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO patients (name, age, gender, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)");
            stmt.setString(1, name);
            stmt.setInt(2, age.isEmpty() ? 0 : Integer.parseInt(age));
            stmt.setString(3, "Not specified");
            stmt.setString(4, phone);
            stmt.setString(5, email);
            stmt.setString(6, "Not specified");
            stmt.executeUpdate();
            conn.close();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
    
    private void loadBillings(TextArea area) {
        List<Billing> billings = billingService.getAllBillings();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-15s %-20s %-12s %-12s %-15s\n", 
            "ID", "Invoice", "Patient", "Total", "Paid", "Status"));
        sb.append("=".repeat(90)).append("\n");
        
        for (Billing b : billings) {
            sb.append(String.format("%-5d %-15s %-20s ₹%-11.2f ₹%-11.2f %-15s\n",
                b.getBillingId(),
                b.getInvoiceNumber(),
                b.getPatientName() != null ? b.getPatientName() : "N/A",
                b.getTotalAmount(),
                b.getAmountPaid(),
                b.getStatus()
            ));
        }
        area.setText(sb.toString());
    }
    
    private void loadPatientHistory(TextArea area, int patientId) {
        List<PatientHistoryRecord> records = historyDAO.getHistoryByPatientId(patientId);
        displayHistory(area, records);
    }
    
    private void loadAllHistory(TextArea area) {
        List<PatientHistoryRecord> records = historyDAO.getAllHistoryRecords();
        displayHistory(area, records);
    }
    
    private void displayHistory(TextArea area, List<PatientHistoryRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-15s %-12s %-25s %-30s\n", 
            "ID", "Patient", "Date", "Diagnosis", "Prescription"));
        sb.append("=".repeat(95)).append("\n");
        
        for (PatientHistoryRecord r : records) {
            sb.append(String.format("%-5d %-15s %-12s %-25s %-30s\n",
                r.getRecordId(),
                r.getPatientName() != null ? r.getPatientName() : "N/A",
                r.getVisitDate(),
                r.getDiagnosis() != null ? r.getDiagnosis().substring(0, Math.min(25, r.getDiagnosis().length())) : "N/A",
                r.getPrescription() != null ? r.getPrescription().substring(0, Math.min(30, r.getPrescription().length())) : "N/A"
            ));
        }
        area.setText(sb.toString());
    }
    
    private void loadAppointments(TextArea area) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                "FROM appointments a " +
                "LEFT JOIN patients p ON a.patient_id = p.id " +
                "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                "ORDER BY a.appointment_date DESC");
            
            StringBuilder list = new StringBuilder();
            list.append(String.format("%-5s %-20s %-20s %-12s %-10s %-15s\n", 
                "ID", "Patient", "Doctor", "Date", "Time", "Status"));
            list.append("=".repeat(95)).append("\n");
            
            while (rs.next()) {
                list.append(String.format("%-5d %-20s %-20s %-12s %-10s %-15s\n",
                    rs.getInt("id"),
                    rs.getString("patient_name") != null ? rs.getString("patient_name") : "N/A",
                    rs.getString("doctor_name") != null ? rs.getString("doctor_name") : "N/A",
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time") != null ? rs.getString("appointment_time") : "N/A",
                    rs.getString("status")
                ));
            }
            area.setText(list.toString());
            conn.close();
        } catch (Exception ex) {
            area.setText("⚠ Error loading appointments: " + ex.getMessage());
        }
    }
    
    private boolean bookAppointment(String patientId, String doctorId, LocalDate date, String time, String reason) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason, status) " +
                "VALUES (?, ?, ?, ?, ?, 'Scheduled')");
            stmt.setInt(1, Integer.parseInt(patientId));
            stmt.setInt(2, Integer.parseInt(doctorId));
            stmt.setString(3, date.toString());
            stmt.setString(4, time);
            stmt.setString(5, reason);
            stmt.executeUpdate();
            conn.close();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
    
    private boolean bookAppointmentForPatient(String doctorId, LocalDate date, String time, String reason) {
        // This would need to link to actual patient ID from user account
        // For now, using a placeholder
        return bookAppointment("1", doctorId, date, time, reason);
    }
    
    private void loadVideoMeetings(TextArea area) {
        List<VideoMeeting> meetings = videoMeetingService.getAllMeetings();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-20s %-20s %-15s %-12s\n", 
            "ID", "Patient", "Doctor", "Scheduled Time", "Status", "Room"));
        sb.append("=".repeat(100)).append("\n");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (VideoMeeting m : meetings) {
            sb.append(String.format("%-5d %-20s %-20s %-20s %-15s %-12s\n",
                m.getMeetingId(),
                m.getPatientName() != null ? m.getPatientName() : "N/A",
                m.getDoctorName() != null ? m.getDoctorName() : "N/A",
                m.getScheduledTime().format(formatter),
                m.getStatus(),
                m.getRoomName()
            ));
        }
        area.setText(sb.toString());
    }
    
    // Helper methods for ComboBox population
    private void loadPatientsToCombo(ComboBox<String> combo) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, name FROM patients ORDER BY name");
            
            while (rs.next()) {
                combo.getItems().add(rs.getInt("id") + ": " + rs.getString("name"));
            }
            conn.close();
        } catch (Exception ex) {
            System.err.println("Error loading patients: " + ex.getMessage());
        }
    }
    
    private void loadDoctorsToCombo(ComboBox<String> combo) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT id, name, specialization FROM doctors ORDER BY name");
            
            while (rs.next()) {
                String spec = rs.getString("specialization");
                combo.getItems().add(rs.getInt("id") + ": " + rs.getString("name") + 
                    (spec != null ? " (" + spec + ")" : ""));
            }
            conn.close();
        } catch (Exception ex) {
            System.err.println("Error loading doctors: " + ex.getMessage());
        }
    }
    
    private int extractId(String comboValue) {
        // Extract ID from "ID: Name" or "ID: Name (Specialization)" format
        if (comboValue == null || !comboValue.contains(":")) {
            throw new NumberFormatException("Invalid selection format");
        }
        return Integer.parseInt(comboValue.substring(0, comboValue.indexOf(":")).trim());
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}

