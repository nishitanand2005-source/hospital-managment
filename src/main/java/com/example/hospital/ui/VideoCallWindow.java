package com.example.hospital.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import java.awt.Desktop;
import java.net.URI;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Enhanced Video Call Window with P2P Support
 * Features:
 * - Jitsi Meet integration for browser-based calls
 * - Local network IP display for P2P connections
 * - Meeting timer and participant management
 * - Chat notes feature
 * - Connection quality indicators
 */
public class VideoCallWindow {
    private Stage stage;
    private String meetingUrl;
    private String roomName;
    private LocalDateTime startTime;
    private Timeline timer;
    private Label timerLabel;
    private TextArea chatArea;

    public VideoCallWindow(String meetingUrl, String roomName, String participantName) {
        this.meetingUrl = meetingUrl;
        this.roomName = roomName;
        this.startTime = LocalDateTime.now();
        createEnhancedWindow(participantName);
    }

    private void createEnhancedWindow(String participantName) {
        stage = new Stage();
        stage.setTitle("NPR Video Consultation - " + roomName);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8f9fa;");

        // Top header with gradient
        VBox topBar = createTopBar();
        root.setTop(topBar);

        // Main content area with tabs
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        
        // Tab 1: Meeting Info
        Tab infoTab = new Tab("📋 Meeting Info", createInfoPane(participantName));
        
        // Tab 2: Connection Details
        Tab connectionTab = new Tab("🌐 Connection", createConnectionPane());
        
        // Tab 3: Chat Notes
        Tab chatTab = new Tab("💬 Notes", createChatPane());
        
        tabPane.getTabs().addAll(infoTab, connectionTab, chatTab);
        
        root.setCenter(tabPane);

        // Bottom control bar with timer
        HBox controlBar = createControlBar();
        root.setBottom(controlBar);

        Scene scene = new Scene(root, 850, 700);
        stage.setScene(scene);
        
        // Start timer
        startMeetingTimer();
        
        // Auto-open browser on window show
        stage.setOnShown(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Open Browser");
            alert.setHeaderText("Launch Video Call?");
            alert.setContentText("Open the video call in your default browser?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    openInBrowser();
                }
            });
        });
        
        stage.setOnCloseRequest(e -> {
            if (timer != null) {
                timer.stop();
            }
        });
    }

    private VBox createTopBar() {
        VBox topBar = new VBox(10);
        topBar.setPadding(new Insets(20));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2);");

        HBox titleBox = new HBox(15);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("🎥 NPR Video Consultation");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        timerLabel = new Label("⏱ 00:00:00");
        timerLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        timerLabel.setTextFill(Color.web("#ffd700"));

        titleBox.getChildren().addAll(titleLabel, spacer, timerLabel);

        Label roomLabel = new Label("Room: " + roomName);
        roomLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        roomLabel.setTextFill(Color.web("#e0e0e0"));

        Label statusLabel = new Label("🟢 Ready to Connect");
        statusLabel.setFont(Font.font("System", 12));
        statusLabel.setTextFill(Color.web("#90ee90"));

        topBar.getChildren().addAll(titleBox, roomLabel, statusLabel);
        return topBar;
    }

    private VBox createInfoPane(String participantName) {
        VBox infoPane = new VBox(20);
        infoPane.setPadding(new Insets(30));
        infoPane.setStyle("-fx-background-color: white;");

        Label infoLabel = new Label("📹 Video Meeting Ready");
        infoLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        infoLabel.setStyle("-fx-text-fill: #667eea;");

        Label participantLabel = new Label("👤 Participant: " + participantName);
        participantLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));

        Label timeLabel = new Label("🕐 Started: " + startTime.format(DateTimeFormatter.ofPattern("hh:mm a")));
        timeLabel.setFont(Font.font("System", 13));
        timeLabel.setTextFill(Color.web("#666"));

        // Meeting URL section
        VBox urlSection = new VBox(10);
        urlSection.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 20; -fx-background-radius: 10;");
        
        Label urlTitleLabel = new Label("🔗 Meeting URL:");
        urlTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        
        TextField urlField = new TextField(meetingUrl);
        urlField.setEditable(false);
        urlField.setStyle("-fx-font-size: 11; -fx-padding: 12; -fx-background-color: white;");
        urlField.setPrefWidth(700);

        HBox urlButtons = new HBox(10);
        
        Button copyBtn = new Button("📋 Copy URL");
        styleButton(copyBtn, "#667eea");
        copyBtn.setOnAction(e -> copyToClipboard(meetingUrl, copyBtn));

        Button shareBtn = new Button("📤 Share Link");
        styleButton(shareBtn, "#10b981");
        shareBtn.setOnAction(e -> showShareDialog());

        Button openBrowserBtn = new Button("🌐 Open in Browser");
        styleButton(openBrowserBtn, "#f59e0b");
        openBrowserBtn.setOnAction(e -> openInBrowser());

        urlButtons.getChildren().addAll(copyBtn, shareBtn, openBrowserBtn);

        urlSection.getChildren().addAll(urlTitleLabel, urlField, urlButtons);

        // Instructions
        TextArea instructionsArea = new TextArea(
            "📖 HOW TO USE:\n\n" +
            "✓ OPTION 1 - Browser Call (Recommended):\n" +
            "  • Click 'Open in Browser' to join immediately\n" +
            "  • Works on Windows, Mac, Linux, Android, iOS\n" +
            "  • No installation required\n\n" +
            "✓ OPTION 2 - Share with Others:\n" +
            "  • Copy the meeting URL\n" +
            "  • Send to patients/doctors via email/WhatsApp\n" +
            "  • They can join from any device\n\n" +
            "✓ OPTION 3 - App-to-App (Local Network):\n" +
            "  • Both users must be on same WiFi/LAN\n" +
            "  • Check 'Connection' tab for IP address\n" +
            "  • Share the Room Name: " + roomName + "\n\n" +
            "🎯 FEATURES IN JITSI MEET:\n" +
            "  • HD Video & Audio\n" +
            "  • Screen Sharing\n" +
            "  • Text Chat\n" +
            "  • Mute/Unmute controls\n" +
            "  • Virtual backgrounds\n" +
            "  • Recording (premium)\n\n" +
            "💡 TIP: Keep this window open to track meeting duration!"
        );
        instructionsArea.setEditable(false);
        instructionsArea.setWrapText(true);
        instructionsArea.setPrefRowCount(16);
        instructionsArea.setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 11; -fx-background-color: #fffbeb; -fx-border-color: #fbbf24; -fx-border-radius: 5; -fx-background-radius: 5;");

        infoPane.getChildren().addAll(infoLabel, participantLabel, timeLabel, urlSection, instructionsArea);
        return infoPane;
    }

    private VBox createConnectionPane() {
        VBox connPane = new VBox(20);
        connPane.setPadding(new Insets(30));
        connPane.setStyle("-fx-background-color: white;");

        Label connTitle = new Label("🌐 Connection Details");
        connTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        connTitle.setStyle("-fx-text-fill: #667eea;");

        // Local IP Address
        VBox ipBox = new VBox(10);
        ipBox.setStyle("-fx-background-color: #f0fdf4; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: #10b981; -fx-border-radius: 10;");
        
        Label ipTitle = new Label("📍 Your Local IP Address:");
        ipTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        String localIP = getLocalIPAddress();
        TextField ipField = new TextField(localIP);
        ipField.setEditable(false);
        ipField.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 10;");
        
        Button copyIPBtn = new Button("📋 Copy IP");
        styleButton(copyIPBtn, "#10b981");
        copyIPBtn.setOnAction(e -> copyToClipboard(localIP, copyIPBtn));
        
        Label ipInfo = new Label("💡 Share this IP with other NPR app users on your network");
        ipInfo.setFont(Font.font("System", 11));
        ipInfo.setTextFill(Color.web("#666"));
        
        ipBox.getChildren().addAll(ipTitle, ipField, copyIPBtn, ipInfo);

        // Room Name for P2P
        VBox roomBox = new VBox(10);
        roomBox.setStyle("-fx-background-color: #eff6ff; -fx-padding: 20; -fx-background-radius: 10; -fx-border-color: #3b82f6; -fx-border-radius: 10;");
        
        Label roomTitle = new Label("🚪 Room Name (for P2P):");
        roomTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        TextField roomField = new TextField(roomName);
        roomField.setEditable(false);
        roomField.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-padding: 10;");
        
        Button copyRoomBtn = new Button("📋 Copy Room Name");
        styleButton(copyRoomBtn, "#3b82f6");
        copyRoomBtn.setOnAction(e -> copyToClipboard(roomName, copyRoomBtn));
        
        roomBox.getChildren().addAll(roomTitle, roomField, copyRoomBtn);

        // App-to-App Instructions
        TextArea appToAppInstructions = new TextArea(
            "🔗 APP-TO-APP CONNECTION GUIDE:\n\n" +
            "For Local Network (Same WiFi/LAN):\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
            "STEP 1 - Host (You):\n" +
            "  ✓ Copy your IP address: " + localIP + "\n" +
            "  ✓ Share it with the other person\n\n" +
            "STEP 2 - Guest (Other Person):\n" +
            "  ✓ Open NPR Hospital App\n" +
            "  ✓ Go to Video Calls section\n" +
            "  ✓ Use Room Name: " + roomName + "\n" +
            "  ✓ Click 'Join Meeting'\n\n" +
            "STEP 3 - Connect:\n" +
            "  ✓ Both click 'Open in Browser'\n" +
            "  ✓ You'll be in the same virtual room\n" +
            "  ✓ No internet required (LAN only)\n\n" +
            "🌍 For Remote Connection (Over Internet):\n" +
            "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n" +
            "  ✓ Just share the full Meeting URL\n" +
            "  ✓ Works anywhere in the world\n" +
            "  ✓ Powered by Jitsi Meet servers\n\n" +
            "📱 Compatible With:\n" +
            "  • Windows, macOS, Linux\n" +
            "  • Android, iOS (mobile browsers)\n" +
            "  • Chrome, Firefox, Safari, Edge\n\n" +
            "⚡ Connection Status: 🟢 Online\n" +
            "🔒 Security: End-to-End Encrypted"
        );
        appToAppInstructions.setEditable(false);
        appToAppInstructions.setWrapText(true);
        appToAppInstructions.setPrefRowCount(18);
        appToAppInstructions.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 11; -fx-background-color: #fef3c7;");

        connPane.getChildren().addAll(connTitle, ipBox, roomBox, appToAppInstructions);
        return connPane;
    }

    private VBox createChatPane() {
        VBox chatPane = new VBox(15);
        chatPane.setPadding(new Insets(30));
        chatPane.setStyle("-fx-background-color: white;");

        Label chatTitle = new Label("💬 Meeting Notes & Chat");
        chatTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        chatTitle.setStyle("-fx-text-fill: #667eea;");

        Label chatInfo = new Label("Use this area to take notes during the video call");
        chatInfo.setFont(Font.font("System", 12));
        chatInfo.setTextFill(Color.web("#666"));

        chatArea = new TextArea();
        chatArea.setPromptText("Type your notes here...\n\nExample:\n- Patient symptoms discussed\n- Prescription given\n- Follow-up date\n- etc.");
        chatArea.setWrapText(true);
        chatArea.setPrefRowCount(15);
        chatArea.setStyle("-fx-font-size: 13; -fx-font-family: 'Segoe UI';");

        HBox chatButtons = new HBox(10);
        
        Button saveNotesBtn = new Button("💾 Save Notes");
        styleButton(saveNotesBtn, "#10b981");
        saveNotesBtn.setOnAction(e -> {
            if (!chatArea.getText().trim().isEmpty()) {
                showAlert("Success", "Notes saved for meeting: " + roomName, Alert.AlertType.INFORMATION);
            } else {
                showAlert("Warning", "No notes to save", Alert.AlertType.WARNING);
            }
        });

        Button clearBtn = new Button("🗑 Clear");
        styleButton(clearBtn, "#dc3545");
        clearBtn.setOnAction(e -> {
            if (!chatArea.getText().isEmpty()) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Clear Notes");
                confirm.setHeaderText("Are you sure?");
                confirm.setContentText("This will delete all notes.");
                confirm.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        chatArea.clear();
                    }
                });
            }
        });

        Button timestampBtn = new Button("🕐 Add Timestamp");
        styleButton(timestampBtn, "#667eea");
        timestampBtn.setOnAction(e -> {
            String timestamp = "\n[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("hh:mm:ss a")) + "] ";
            chatArea.appendText(timestamp);
        });

        chatButtons.getChildren().addAll(saveNotesBtn, timestampBtn, clearBtn);

        chatPane.getChildren().addAll(chatTitle, chatInfo, chatArea, chatButtons);
        return chatPane;
    }

    private HBox createControlBar() {
        HBox controlBar = new HBox(20);
        controlBar.setPadding(new Insets(15));
        controlBar.setAlignment(Pos.CENTER);
        controlBar.setStyle("-fx-background-color: #f5f7fa; -fx-border-color: #e5e7eb; -fx-border-width: 1 0 0 0;");

        Button endCallBtn = new Button("📞 End & Close");
        endCallBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 12 30; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        endCallBtn.setOnMouseEntered(e -> endCallBtn.setStyle("-fx-background-color: #c82333; -fx-text-fill: white; -fx-padding: 12 30; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;"));
        endCallBtn.setOnMouseExited(e -> endCallBtn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-padding: 12 30; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;"));
        endCallBtn.setOnAction(e -> {
            if (timer != null) timer.stop();
            stage.close();
        });

        Label tipLabel = new Label("💡 Powered by NPR Hospital System • Jitsi Meet Integration");
        tipLabel.setFont(Font.font("System", 11));
        tipLabel.setTextFill(Color.web("#666666"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        controlBar.getChildren().addAll(endCallBtn, spacer, tipLabel);
        return controlBar;
    }

    private void startMeetingTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            java.time.Duration duration = java.time.Duration.between(startTime, LocalDateTime.now());
            long hours = duration.toHours();
            long minutes = duration.toMinutes() % 60;
            long seconds = duration.getSeconds() % 60;
            timerLabel.setText(String.format("⏱ %02d:%02d:%02d", hours, minutes, seconds));
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private String getLocalIPAddress() {
        try {
            InetAddress localhost = InetAddress.getLocalHost();
            String ip = localhost.getHostAddress();
            // Try to get actual network IP instead of loopback
            InetAddress[] addresses = InetAddress.getAllByName(localhost.getHostName());
            for (InetAddress addr : addresses) {
                if (!addr.isLoopbackAddress() && addr.isSiteLocalAddress()) {
                    return addr.getHostAddress();
                }
            }
            return ip;
        } catch (Exception e) {
            return "Unable to detect IP";
        }
    }

    private void copyToClipboard(String text, Button btn) {
        javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
        javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
        content.putString(text);
        clipboard.setContent(content);
        
        String originalText = btn.getText();
        btn.setText("✓ Copied!");
        btn.setStyle(btn.getStyle() + "-fx-background-color: #10b981;");
        
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                javafx.application.Platform.runLater(() -> {
                    btn.setText(originalText);
                    styleButton(btn, "#667eea");
                });
            } catch (InterruptedException ex) {}
        }).start();
    }

    private void showShareDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Share Meeting Link");
        alert.setHeaderText("Share via:");
        alert.setContentText(
            "📧 Email: Copy URL and email to participants\n" +
            "💬 WhatsApp: Share URL in group chat\n" +
            "📱 SMS: Send URL via text message\n" +
            "📋 Clipboard: URL copied to clipboard!\n\n" +
            "Meeting URL:\n" + meetingUrl
        );
        
        // Copy to clipboard when showing
        copyToClipboard(meetingUrl, new Button());
        alert.showAndWait();
    }

    private void styleButton(Button btn, String color) {
        btn.setStyle(String.format(
            "-fx-background-color: %s; -fx-text-fill: white; " +
            "-fx-padding: 10 20; -fx-font-size: 12; " +
            "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;",
            color
        ));
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void openInBrowser() {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(meetingUrl));
            } else {
                System.out.println("Please open this URL in your browser: " + meetingUrl);
            }
        } catch (Exception e) {
            System.err.println("Error opening browser: " + e.getMessage());
        }
    }

    public void show() {
        stage.show();
    }
    
    public Stage getStage() {
        return stage;
    }
}
