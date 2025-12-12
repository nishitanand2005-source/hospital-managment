package com.example.hospital.service;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/**
 * Email Service for sending meeting invitations and notifications
 * Supports Gmail SMTP by default
 */
public class EmailService {
    
    private final String smtpHost;
    private final String smtpPort;
    private final String fromEmail;
    private final String fromPassword;
    private final boolean useSSL;
    
    /**
     * Default constructor with Gmail SMTP settings
     */
    public EmailService() {
        this.smtpHost = "smtp.gmail.com";
        this.smtpPort = "587"; // TLS port
        this.fromEmail = "nprhosp@gmail.com"; // Configure this
        this.fromPassword = "your-app-password"; // Configure this
        this.useSSL = false; // Using TLS
    }
    
    /**
     * Custom SMTP configuration
     */
    public EmailService(String smtpHost, String smtpPort, String fromEmail, String fromPassword, boolean useSSL) {
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.fromEmail = fromEmail;
        this.fromPassword = fromPassword;
        this.useSSL = useSSL;
    }
    
    /**
     * Send video meeting invitation to patient
     */
    public boolean sendMeetingInvitation(String toEmail, String patientName, String doctorName, 
                                         String meetingUrl, String roomName, LocalDateTime scheduledTime, 
                                         int durationMinutes, String purpose) {
        try {
            // Create email properties
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            
            if (useSSL) {
                props.put("mail.smtp.ssl.enable", "true");
                props.put("mail.smtp.socketFactory.port", smtpPort);
                props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            }
            
            // Create session with authentication
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(fromEmail, fromPassword);
                }
            });
            
            // Create email message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "NPR Hospital Management"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("🎥 Video Consultation Invitation - NPR Hospital");
            
            // Format date and time
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
            String formattedDate = scheduledTime.format(dateFormatter);
            String formattedTime = scheduledTime.format(timeFormatter);
            
            // Create HTML email body
            String htmlContent = createEmailTemplate(patientName, doctorName, meetingUrl, roomName, 
                                                     formattedDate, formattedTime, durationMinutes, purpose);
            
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            // Send email
            Transport.send(message);
            
            System.out.println("✅ Email sent successfully to: " + toEmail);
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ Error sending email: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Create professional HTML email template
     */
    private String createEmailTemplate(String patientName, String doctorName, String meetingUrl, 
                                       String roomName, String date, String time, int duration, String purpose) {
        return String.format("""
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body style="margin: 0; padding: 0; font-family: 'Segoe UI', Arial, sans-serif; background-color: #f5f7fa;">
    <table width="100%%" cellpadding="0" cellspacing="0" style="background-color: #f5f7fa; padding: 20px;">
        <tr>
            <td align="center">
                <!-- Main Container -->
                <table width="600" cellpadding="0" cellspacing="0" style="background-color: white; border-radius: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.1); overflow: hidden;">
                    
                    <!-- Header -->
                    <tr>
                        <td style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; text-align: center;">
                            <h1 style="color: white; margin: 0; font-size: 28px;">🎥 Video Consultation</h1>
                            <p style="color: #e0e0e0; margin: 10px 0 0 0; font-size: 14px;">NPR Hospital Management System</p>
                        </td>
                    </tr>
                    
                    <!-- Greeting -->
                    <tr>
                        <td style="padding: 30px 40px 20px 40px;">
                            <h2 style="color: #2c3e50; margin: 0 0 15px 0; font-size: 22px;">Dear %s,</h2>
                            <p style="color: #666; font-size: 16px; line-height: 1.6; margin: 0;">
                                You have a scheduled video consultation with <strong style="color: #667eea;">Dr. %s</strong>.
                            </p>
                        </td>
                    </tr>
                    
                    <!-- Meeting Details Card -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px;">
                            <table width="100%%" cellpadding="0" cellspacing="0" style="background-color: #f8f9fa; border-radius: 8px; border-left: 4px solid #667eea;">
                                <tr>
                                    <td style="padding: 20px;">
                                        <h3 style="color: #667eea; margin: 0 0 15px 0; font-size: 18px;">📅 Meeting Details</h3>
                                        
                                        <table width="100%%" cellpadding="8" cellspacing="0">
                                            <tr>
                                                <td style="color: #666; font-size: 14px; padding: 8px 0;"><strong>📆 Date:</strong></td>
                                                <td style="color: #2c3e50; font-size: 14px; padding: 8px 0;">%s</td>
                                            </tr>
                                            <tr>
                                                <td style="color: #666; font-size: 14px; padding: 8px 0;"><strong>🕐 Time:</strong></td>
                                                <td style="color: #2c3e50; font-size: 14px; padding: 8px 0;">%s</td>
                                            </tr>
                                            <tr>
                                                <td style="color: #666; font-size: 14px; padding: 8px 0;"><strong>⏱ Duration:</strong></td>
                                                <td style="color: #2c3e50; font-size: 14px; padding: 8px 0;">%d minutes</td>
                                            </tr>
                                            <tr>
                                                <td style="color: #666; font-size: 14px; padding: 8px 0;"><strong>🎯 Purpose:</strong></td>
                                                <td style="color: #2c3e50; font-size: 14px; padding: 8px 0;">%s</td>
                                            </tr>
                                            <tr>
                                                <td style="color: #666; font-size: 14px; padding: 8px 0;"><strong>🚪 Room:</strong></td>
                                                <td style="color: #2c3e50; font-size: 14px; padding: 8px 0; font-family: monospace;">%s</td>
                                            </tr>
                                        </table>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                    
                    <!-- Meeting URL -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px;">
                            <p style="color: #666; font-size: 14px; margin: 0 0 10px 0;"><strong>🔗 Meeting Link:</strong></p>
                            <div style="background-color: #fffbeb; border: 2px solid #fbbf24; border-radius: 6px; padding: 15px; word-wrap: break-word;">
                                <a href="%s" style="color: #667eea; text-decoration: none; font-size: 13px; word-break: break-all;">%s</a>
                            </div>
                        </td>
                    </tr>
                    
                    <!-- Join Button -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px; text-align: center;">
                            <a href="%s" style="display: inline-block; background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; text-decoration: none; padding: 15px 40px; border-radius: 8px; font-size: 16px; font-weight: bold; box-shadow: 0 4px 6px rgba(102, 126, 234, 0.4);">
                                🎥 Join Video Call
                            </a>
                        </td>
                    </tr>
                    
                    <!-- Instructions -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px;">
                            <div style="background-color: #f0fdf4; border-left: 4px solid #10b981; padding: 20px; border-radius: 6px;">
                                <h4 style="color: #10b981; margin: 0 0 10px 0; font-size: 16px;">📖 How to Join:</h4>
                                <ol style="color: #666; font-size: 14px; line-height: 1.8; margin: 0; padding-left: 20px;">
                                    <li>Click the "Join Video Call" button above 5 minutes before scheduled time</li>
                                    <li>Allow camera and microphone permissions when prompted</li>
                                    <li>Wait in the virtual waiting room for the doctor to join</li>
                                    <li>Ensure you are in a quiet, well-lit environment</li>
                                </ol>
                            </div>
                        </td>
                    </tr>
                    
                    <!-- Technical Requirements -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px;">
                            <div style="background-color: #eff6ff; border-left: 4px solid #3b82f6; padding: 20px; border-radius: 6px;">
                                <h4 style="color: #3b82f6; margin: 0 0 10px 0; font-size: 16px;">💻 Technical Requirements:</h4>
                                <ul style="color: #666; font-size: 14px; line-height: 1.8; margin: 0; padding-left: 20px;">
                                    <li>Stable internet connection (minimum 2 Mbps)</li>
                                    <li>Web browser: Chrome, Firefox, Safari, or Edge</li>
                                    <li>Working camera and microphone</li>
                                    <li>Mobile users: Can use Jitsi Meet app from app store</li>
                                </ul>
                            </div>
                        </td>
                    </tr>
                    
                    <!-- Support -->
                    <tr>
                        <td style="padding: 0 40px 30px 40px;">
                            <p style="color: #666; font-size: 14px; line-height: 1.6; margin: 0;">
                                <strong>Need Help?</strong><br>
                                If you face any technical issues, please contact our support team or arrive 10 minutes early for assistance.
                            </p>
                        </td>
                    </tr>
                    
                    <!-- Footer -->
                    <tr>
                        <td style="background-color: #f8f9fa; padding: 25px 40px; text-align: center; border-top: 1px solid #e5e7eb;">
                            <p style="color: #666; font-size: 13px; margin: 0 0 10px 0;">
                                This is an automated message from NPR Hospital Management System
                            </p>
                            <p style="color: #999; font-size: 12px; margin: 0;">
                                Developed by: NISHIT | PAYAL | RIYA
                            </p>
                            <p style="color: #999; font-size: 11px; margin: 10px 0 0 0;">
                                © 2025 NPR Hospital. All rights reserved.
                            </p>
                        </td>
                    </tr>
                    
                </table>
            </td>
        </tr>
    </table>
</body>
</html>
""", 
            patientName, doctorName, date, time, duration, purpose, roomName, 
            meetingUrl, meetingUrl, meetingUrl
        );
    }
    
    /**
     * Send meeting reminder (1 day before)
     */
    public boolean sendMeetingReminder(String toEmail, String patientName, String doctorName, 
                                       LocalDateTime scheduledTime, String meetingUrl) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(fromEmail, fromPassword);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "NPR Hospital"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("⏰ Reminder: Video Consultation Tomorrow");
            
            String htmlContent = String.format("""
                <html>
                <body style="font-family: Arial, sans-serif;">
                    <h2 style="color: #667eea;">🔔 Appointment Reminder</h2>
                    <p>Dear %s,</p>
                    <p>This is a reminder that you have a video consultation with <strong>Dr. %s</strong> tomorrow at %s.</p>
                    <p><a href="%s" style="background-color: #667eea; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px;">Join Meeting</a></p>
                    <p>Best regards,<br>NPR Hospital Team</p>
                </body>
                </html>
                """, patientName, doctorName, scheduledTime.format(DateTimeFormatter.ofPattern("hh:mm a")), meetingUrl);
            
            message.setContent(htmlContent, "text/html; charset=utf-8");
            Transport.send(message);
            
            return true;
        } catch (Exception e) {
            System.err.println("Error sending reminder: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Test email configuration
     */
    public boolean testEmailConfiguration(String testToEmail) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(fromEmail, fromPassword);
                }
            });
            
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail, "NPR Hospital"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(testToEmail));
            message.setSubject("✅ NPR Hospital - Email Configuration Test");
            message.setText("This is a test email from NPR Hospital Management System. Email service is working correctly!");
            
            Transport.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("Email test failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
