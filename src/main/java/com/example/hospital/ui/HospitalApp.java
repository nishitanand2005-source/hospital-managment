package com.example.hospital.ui;

import javafx.application.Application;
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

import java.sql.*;

public class HospitalApp extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Hospital Management System");
        showLoginScreen(primaryStage);
        primaryStage.show();
    }
    
    private void showLoginScreen(Stage stage) {
        // Main container with gradient background
        VBox mainBox = new VBox(20);
        mainBox.setAlignment(Pos.CENTER);
        mainBox.setPadding(new Insets(40));
        mainBox.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%);");
        
        // Login form container
        VBox loginBox = new VBox(15);
        loginBox.setAlignment(Pos.CENTER);
        loginBox.setPadding(new Insets(30));
        loginBox.setMaxWidth(400);
        loginBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 5);");
        
        // Title
        Label title = new Label("⚕ Hospital Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web("#667eea"));
        
        Label subtitle = new Label("Please login to continue");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setTextFill(Color.web("#666666"));
        
        // Username field
        Label userLabel = new Label("Username");
        userLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        // Password field
        Label passLabel = new Label("Password");
        passLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle("-fx-padding: 10; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        // Login button
        Button loginBtn = new Button("Login");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;");
        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle("-fx-background-color: #5568d3; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-font-size: 14; -fx-padding: 12; -fx-background-radius: 5; -fx-cursor: hand;"));
        
        // Message label
        Label message = new Label();
        message.setFont(Font.font("System", 12));
        message.setTextFill(Color.RED);
        
        // Info label
        Label infoLabel = new Label("Default: admin / admin123");
        infoLabel.setFont(Font.font("System", 11));
        infoLabel.setTextFill(Color.web("#999999"));
        
        // Creator info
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
        
        // Login action with BCrypt verification
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            
            if (username.isEmpty() || password.isEmpty()) {
                message.setText("⚠ Please enter both username and password");
                return;
            }
            
            // Authenticate with BCrypt password hashing
            try {
                Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
                PreparedStatement stmt = conn.prepareStatement("SELECT password_hash, full_name FROM users WHERE username=?");
                stmt.setString(1, username);
                ResultSet rs = stmt.executeQuery();
                
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    String fullName = rs.getString("full_name");
                    
                    // Verify password using BCrypt
                    BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), storedHash);
                    
                    if (result.verified) {
                        showMainScreen(stage, fullName);
                    } else {
                        message.setText("❌ Invalid username or password");
                    }
                } else {
                    message.setText("❌ Invalid username or password");
                }
                conn.close();
            } catch (Exception ex) {
                message.setText("⚠ Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // Allow Enter key to login
        passwordField.setOnAction(e -> loginBtn.fire());
        
        loginBox.getChildren().addAll(title, subtitle, userLabel, usernameField, passLabel, passwordField, loginBtn, message, infoLabel, creatorBox);
        mainBox.getChildren().add(loginBox);
        
        Scene scene = new Scene(mainBox, 500, 600);
        stage.setScene(scene);
    }
    
    private void showMainScreen(Stage stage, String userName) {
        BorderPane root = new BorderPane();
        
        // Top bar
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setStyle("-fx-background-color: #667eea;");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(20);
        
        Label titleLabel = new Label("⚕ Hospital Management System");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.WHITE);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label userLabel = new Label("👤 " + userName);
        userLabel.setFont(Font.font("System", 14));
        userLabel.setTextFill(Color.WHITE);
        
        topBar.getChildren().addAll(titleLabel, spacer, userLabel);
        root.setTop(topBar);
        
        // Main content area
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.setStyle("-fx-background-color: #f5f7fa;");
        
        // Patient list section
        VBox patientSection = new VBox(10);
        patientSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        Label patientTitle = new Label("📊 Patient List");
        patientTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        patientTitle.setTextFill(Color.web("#2c3e50"));
        
        TextArea patientArea = new TextArea();
        patientArea.setPrefHeight(200);
        patientArea.setEditable(false);
        patientArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5;");
        
        Button refreshBtn = new Button("🔄 Refresh Patient List");
        refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        refreshBtn.setOnMouseEntered(e -> refreshBtn.setStyle("-fx-background-color: #5568d3; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        refreshBtn.setOnMouseExited(e -> refreshBtn.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;"));
        
        refreshBtn.setOnAction(e -> {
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
                patientArea.setText(list.toString());
                conn.close();
            } catch (Exception ex) {
                patientArea.setText("⚠ Error loading patients: " + ex.getMessage());
            }
        });
        
        patientSection.getChildren().addAll(patientTitle, patientArea, refreshBtn);
        
        // Add patient section
        VBox addSection = new VBox(10);
        addSection.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        
        Label addTitle = new Label("➕ Add New Patient");
        addTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        addTitle.setTextFill(Color.web("#2c3e50"));
        
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(10);
        
        Label nameLabel = new Label("Name:");
        nameLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField nameField = new TextField();
        nameField.setPromptText("Enter patient name");
        nameField.setStyle("-fx-padding: 8; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label ageLabel = new Label("Age:");
        ageLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField ageField = new TextField();
        ageField.setPromptText("Enter age");
        ageField.setStyle("-fx-padding: 8; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");
        phoneField.setStyle("-fx-padding: 8; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label emailLabel = new Label("Email:");
        emailLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        TextField emailField = new TextField();
        emailField.setPromptText("Enter email");
        emailField.setStyle("-fx-padding: 8; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        form.add(nameLabel, 0, 0);
        form.add(nameField, 1, 0);
        form.add(ageLabel, 0, 1);
        form.add(ageField, 1, 1);
        form.add(phoneLabel, 0, 2);
        form.add(phoneField, 1, 2);
        form.add(emailLabel, 0, 3);
        form.add(emailField, 1, 3);
        
        Button addBtn = new Button("✓ Add Patient");
        addBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;");
        addBtn.setOnMouseEntered(e -> addBtn.setStyle("-fx-background-color: #059669; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;"));
        addBtn.setOnMouseExited(e -> addBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-padding: 10 30; -fx-background-radius: 5; -fx-cursor: hand; -fx-font-weight: bold;"));
        
        Label addMessage = new Label();
        addMessage.setFont(Font.font("System", 12));
        
        addBtn.setOnAction(e -> {
            try {
                if (nameField.getText().trim().isEmpty()) {
                    addMessage.setText("⚠ Please enter patient name");
                    addMessage.setTextFill(Color.RED);
                    return;
                }
                
                Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
                PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO patients (name, age, gender, phone, email, address) VALUES (?, ?, ?, ?, ?, ?)");
                stmt.setString(1, nameField.getText().trim());
                stmt.setInt(2, ageField.getText().trim().isEmpty() ? 0 : Integer.parseInt(ageField.getText().trim()));
                stmt.setString(3, "Not specified");
                stmt.setString(4, phoneField.getText().trim());
                stmt.setString(5, emailField.getText().trim());
                stmt.setString(6, "Not specified");
                stmt.executeUpdate();
                conn.close();
                
                addMessage.setText("✓ Patient added successfully!");
                addMessage.setTextFill(Color.web("#10b981"));
                nameField.clear();
                ageField.clear();
                phoneField.clear();
                emailField.clear();
                
                // Auto refresh patient list
                refreshBtn.fire();
            } catch (NumberFormatException ex) {
                addMessage.setText("⚠ Age must be a number");
                addMessage.setTextFill(Color.RED);
            } catch (Exception ex) {
                addMessage.setText("⚠ Error: " + ex.getMessage());
                addMessage.setTextFill(Color.RED);
            }
        });
        
        addSection.getChildren().addAll(addTitle, form, addBtn, addMessage);
        
        content.getChildren().addAll(patientSection, addSection);
        
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #f5f7fa; -fx-background-color: #f5f7fa;");
        
        root.setCenter(scrollPane);
        
        // Bottom footer with creator info
        HBox footer = new HBox(10);
        footer.setPadding(new Insets(10, 20, 10, 20));
        footer.setAlignment(Pos.CENTER);
        footer.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #e0e0e0; -fx-border-width: 1 0 0 0;");
        
        Label devLabel = new Label("👨‍💻 Developed by: NISHIT | PAYAL | RIYA");
        devLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 11));
        devLabel.setTextFill(Color.web("#667eea"));
        
        Label separator = new Label(" | ");
        separator.setTextFill(Color.web("#cccccc"));
        
        Label contactLabel = new Label("📧 0241cs222@niet.co.in | 0241cs020@niet.co.in | 0241cs205@niet.co.in");
        contactLabel.setFont(Font.font("System", 10));
        contactLabel.setTextFill(Color.web("#888888"));
        
        footer.getChildren().addAll(devLabel, separator, contactLabel);
        root.setBottom(footer);
        
        Scene scene = new Scene(root, 900, 700);
        stage.setScene(scene);
        
        // Auto-load patients on start
        refreshBtn.fire();
    }
}
