# 📧 Email Notification Setup Guide - NPR Hospital System

## ✅ Feature Overview

**Automatic Email Invitations** have been integrated into the video consultation system!

### What Happens Now:
1. Doctor schedules a video meeting ✅
2. Meeting saved to database ✅
3. **Jitsi link automatically sent to patient's email** ✅
4. Patient receives beautiful HTML email with all details ✅
5. Patient can join directly from email link ✅

---

## 📋 What's Been Implemented

### 1. **EmailService.java** ✅
**Location**: `src/main/java/com/example/hospital/service/EmailService.java`

**Features**:
- ✅ Professional HTML email templates
- ✅ Automatic meeting invitation sending
- ✅ Meeting reminder functionality
- ✅ Email configuration testing
- ✅ Support for Gmail SMTP
- ✅ Custom SMTP server support

### 2. **VideoMeetingService.java** (Enhanced) ✅
**Changes Made**:
- ✅ Integrated EmailService
- ✅ Added PatientDAO and DoctorDAO
- ✅ Automatic email sending on meeting creation
- ✅ Background email sending (non-blocking)
- ✅ Error handling and logging

### 3. **pom.xml** (Updated) ✅
**New Dependency Added**:
```xml
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>javax.mail</artifactId>
    <version>1.6.2</version>
</dependency>
```

---

## 🔧 Email Configuration Setup

### **Step 1: Download JavaMail Dependency**

Run this command to download the JavaMail library:

```bash
mvn dependency:copy-dependencies -DoutputDirectory=portable/lib
```

Or manually download:
- **javax.mail-1.6.2.jar** from Maven Central
- **activation-1.1.jar** (required by JavaMail)

Place in: `portable/lib/`

### **Step 2: Configure Email Settings**

Open: `src/main/java/com/example/hospital/service/EmailService.java`

Find these lines (around line 19-23):
```java
this.smtpHost = "smtp.gmail.com";
this.smtpPort = "587"; // TLS port
this.fromEmail = "nprhosp@gmail.com"; // ⚠️ CHANGE THIS
this.fromPassword = "your-app-password"; // ⚠️ CHANGE THIS
```

**Replace with your actual email credentials:**
```java
this.fromEmail = "your-hospital-email@gmail.com";
this.fromPassword = "your-gmail-app-password";
```

---

## 📧 Gmail Setup (Recommended)

### **Option 1: Using Gmail (Easy Setup)**

#### Step 1: Create/Use Gmail Account
```
Email: nprhosp@gmail.com (example)
Use any Gmail account you control
```

#### Step 2: Enable 2-Factor Authentication
1. Go to: https://myaccount.google.com/security
2. Click "2-Step Verification"
3. Follow the setup wizard

#### Step 3: Generate App Password
1. Go to: https://myaccount.google.com/apppasswords
2. Select app: **Mail**
3. Select device: **Windows Computer**
4. Click "Generate"
5. **Copy the 16-character password** (e.g., `abcd efgh ijkl mnop`)

#### Step 4: Update EmailService.java
```java
this.fromEmail = "nprhosp@gmail.com";
this.fromPassword = "abcdefghijklmnop"; // No spaces!
```

### **Gmail Settings Summary**:
```
SMTP Host: smtp.gmail.com
Port: 587 (TLS)
Auth: true
StartTLS: true
```

---

## 🔐 Other Email Providers

### **Option 2: Microsoft Outlook/Office 365**

```java
this.smtpHost = "smtp-mail.outlook.com";
this.smtpPort = "587";
this.fromEmail = "yourname@outlook.com";
this.fromPassword = "your-password";
```

### **Option 3: Yahoo Mail**

```java
this.smtpHost = "smtp.mail.yahoo.com";
this.smtpPort = "587";
this.fromEmail = "yourname@yahoo.com";
this.fromPassword = "yahoo-app-password"; // Generate from Yahoo
```

### **Option 4: Custom SMTP Server**

```java
EmailService emailService = new EmailService(
    "smtp.yourdomain.com",  // SMTP host
    "587",                  // Port
    "noreply@hospital.com", // From email
    "password123",          // Password
    false                   // Use SSL? (false = TLS)
);
```

---

## ✉️ Email Template Preview

When a meeting is scheduled, patients receive this beautiful email:

```
┌─────────────────────────────────────────┐
│  🎥 Video Consultation                  │
│  NPR Hospital Management System         │
├─────────────────────────────────────────┤
│                                         │
│  Dear [Patient Name],                   │
│                                         │
│  You have a scheduled video            │
│  consultation with Dr. [Doctor Name]   │
│                                         │
│  ┌─────────────────────────────────┐   │
│  │ 📅 Meeting Details              │   │
│  │                                 │   │
│  │ 📆 Date: Monday, Dec 15, 2025  │   │
│  │ 🕐 Time: 02:30 PM              │   │
│  │ ⏱ Duration: 30 minutes         │   │
│  │ 🎯 Purpose: Follow-up checkup   │   │
│  │ 🚪 Room: ROOM-12345            │   │
│  └─────────────────────────────────┘   │
│                                         │
│  🔗 Meeting Link:                       │
│  https://meet.jit.si/ROOM-12345        │
│                                         │
│  [🎥 Join Video Call] ← Big Button     │
│                                         │
│  📖 How to Join:                        │
│  1. Click button 5 min before time     │
│  2. Allow camera/mic permissions       │
│  3. Wait for doctor in virtual room    │
│  4. Ensure quiet, well-lit area        │
│                                         │
│  💻 Requirements:                       │
│  • Stable internet (2+ Mbps)           │
│  • Chrome/Firefox/Safari/Edge          │
│  • Working camera & microphone         │
│  • Jitsi Meet app (for mobile)         │
│                                         │
└─────────────────────────────────────────┘
```

**Features of Email Template**:
- ✅ Gradient purple header (NPR branding)
- ✅ Patient name personalization
- ✅ Doctor name displayed
- ✅ Complete meeting details card
- ✅ Clickable Jitsi Meet link
- ✅ Large "Join Video Call" button
- ✅ Step-by-step joining instructions
- ✅ Technical requirements list
- ✅ Professional footer with NPR credits
- ✅ Mobile-responsive HTML design

---

## 🧪 Testing Email Configuration

### **Step 1: Test Email Service**

Create a test file: `TestEmail.java`

```java
package com.example.hospital.service;

public class TestEmail {
    public static void main(String[] args) {
        EmailService emailService = new EmailService();
        
        // Test email configuration
        boolean success = emailService.testEmailConfiguration(
            "your-test-email@gmail.com" // ⚠️ Your email
        );
        
        if (success) {
            System.out.println("✅ Email service working!");
        } else {
            System.out.println("❌ Email service failed. Check configuration.");
        }
    }
}
```

Compile and run:
```bash
javac -cp "portable/lib/*" src/main/java/com/example/hospital/service/TestEmail.java
java -cp "portable/lib/*;src/main/java" com.example.hospital.service.TestEmail
```

### **Step 2: Test Meeting Invitation**

In NPR app:
1. Go to "Video Calls"
2. Schedule a meeting with a test patient
3. **Make sure patient has email in database**
4. Check console for: `✅ Email sent successfully to: patient@email.com`
5. Check patient's inbox (may be in spam folder)

---

## 🔍 Troubleshooting

### **Problem 1: "Authentication failed"**
**Cause**: Wrong email or password

**Solution**:
```
✅ Check email address is correct
✅ Use App Password, not regular password
✅ No spaces in app password
✅ 2FA enabled for Gmail
```

### **Problem 2: "Connection timeout"**
**Cause**: Firewall or port blocked

**Solution**:
```
✅ Check internet connection
✅ Allow port 587 in firewall
✅ Try port 465 (SSL) instead
✅ Check antivirus settings
```

### **Problem 3: "Email not received"**
**Cause**: Wrong recipient email or spam folder

**Solution**:
```
✅ Check patient email in database
✅ Check spam/junk folder
✅ Whitelist sender email
✅ Check email service logs in console
```

### **Problem 4: "ClassNotFoundException: javax.mail"**
**Cause**: JavaMail JAR not in classpath

**Solution**:
```bash
# Download dependencies
mvn dependency:copy-dependencies

# Or manually download:
# javax.mail-1.6.2.jar
# activation-1.1.jar
# Place in: portable/lib/
```

### **Problem 5: "Patient email not found"**
**Cause**: Patient record missing email

**Solution**:
```
1. Go to "Patients" in NPR app
2. Edit patient record
3. Add valid email address
4. Save and retry scheduling
```

---

## 🎯 How It Works (Technical Flow)

### **1. Doctor Schedules Meeting**
```
User Action: Doctor fills meeting form and clicks "Schedule"
↓
HospitalAppEnhanced.java → scheduleBtn.setOnAction()
↓
VideoMeeting object created with:
  - Patient ID
  - Doctor ID
  - Scheduled time
  - Duration
  - Purpose
```

### **2. Meeting Saved to Database**
```
VideoMeetingService.createMeeting(meeting)
↓
meeting.generateMeetingUrl("meet.jit.si")
  - Creates unique room name (ROOM-12345)
  - Generates full URL (https://meet.jit.si/ROOM-12345)
↓
meetingDAO.createMeeting(meeting)
  - Inserts into video_meetings table
  - Returns meeting ID
```

### **3. Email Sent Automatically**
```
if (meetingId != null && emailEnabled) {
    sendMeetingInvitationEmail(meetingId);
}
↓
Fetch patient, doctor details from database
↓
EmailService.sendMeetingInvitation(
    patient.email,
    patient.name,
    doctor.name,
    meeting.meetingUrl,
    meeting.roomName,
    meeting.scheduledTime,
    meeting.durationMinutes,
    meeting.purpose
)
↓
Send email in background thread (non-blocking)
↓
Console log: "✅ Email sent successfully to: patient@email.com"
```

### **4. Patient Receives Email**
```
Patient's inbox receives HTML email
↓
Clicks "Join Video Call" button
↓
Opens Jitsi Meet in browser
↓
Joins the scheduled room
↓
Doctor and patient connect!
```

---

## 📱 Mobile Support

**Patients can receive emails on**:
- ✅ Gmail app (Android/iOS)
- ✅ Outlook app
- ✅ Apple Mail (iPhone/iPad)
- ✅ Samsung Email
- ✅ Any email client

**Clicking "Join Video Call" button**:
- **Desktop**: Opens in default browser
- **Mobile**: Can open in browser or Jitsi Meet app
- **All platforms**: Works seamlessly

---

## 🔒 Security Best Practices

### **1. Protect Email Credentials**
```java
// ❌ DON'T commit passwords to Git
this.fromPassword = "abcd1234"; // Visible in code

// ✅ DO use environment variables
this.fromPassword = System.getenv("EMAIL_PASSWORD");

// ✅ Or use config file (not in Git)
Properties config = loadConfig("email-config.properties");
this.fromPassword = config.getProperty("password");
```

### **2. Use App Passwords**
- ✅ Never use your main Gmail password
- ✅ Generate app-specific passwords
- ✅ Revoke if compromised
- ✅ Use different password per app

### **3. Email Validation**
```java
// Validate email format before sending
if (!patient.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
    System.err.println("Invalid email format");
    return;
}
```

### **4. Rate Limiting**
```java
// Prevent spam (send max 100 emails/hour)
// Add throttling logic if needed
```

---

## 📊 Email Logs & Monitoring

### **Console Output**:
```
✅ Email sent successfully to: john.doe@email.com
✅ Meeting invitation sent to: jane.smith@gmail.com
⚠ Patient email not found for patient ID: 15
❌ Error sending email: Authentication failed
```

### **What to Monitor**:
1. **Success rate**: How many emails sent successfully
2. **Failed emails**: Check patient email validity
3. **Delivery time**: Should be < 5 seconds
4. **Bounce rate**: Invalid email addresses

---

## 🚀 Advanced Features (Optional)

### **1. Email Templates in Files**
```java
// Load HTML template from file
String template = new String(Files.readAllBytes(
    Paths.get("templates/meeting-invitation.html")
));
```

### **2. Attachment Support**
```java
// Attach PDF meeting agenda
MimeBodyPart attachment = new MimeBodyPart();
attachment.attachFile("meeting-agenda.pdf");
```

### **3. CC/BCC Support**
```java
// Copy doctor on patient email
message.addRecipient(Message.RecipientType.CC, 
    new InternetAddress(doctor.getEmail()));
```

### **4. Meeting Reminders**
```java
// Send reminder 1 day before
LocalDateTime reminderTime = scheduledTime.minusDays(1);
// Schedule task to send reminder
```

### **5. Email Templates for Different Events**
- Meeting scheduled
- Meeting reminder (24h before)
- Meeting started
- Meeting completed
- Meeting cancelled
- Meeting rescheduled

---

## ✅ Quick Start Checklist

- [ ] 1. Download JavaMail JAR (`javax.mail-1.6.2.jar`)
- [ ] 2. Download Activation JAR (`activation-1.1.jar`)
- [ ] 3. Place JARs in `portable/lib/`
- [ ] 4. Create/use Gmail account
- [ ] 5. Enable 2-Factor Authentication
- [ ] 6. Generate App Password
- [ ] 7. Update `EmailService.java` with email & password
- [ ] 8. Add email to patient records
- [ ] 9. Compile: `javac -cp "portable/lib/*" EmailService.java`
- [ ] 10. Test with `testEmailConfiguration()`
- [ ] 11. Schedule test meeting
- [ ] 12. Verify email received
- [ ] 13. Check spam folder if needed
- [ ] 14. Click "Join Video Call" to test
- [ ] 15. Production ready! ✅

---

## 📞 Support

### **Email Issues**:
- Check Gmail App Password settings
- Verify firewall allows port 587
- Test with `testEmailConfiguration()`
- Check console logs for errors

### **Jitsi Issues**:
- Meeting link works in any browser
- No account required
- Free and unlimited
- Enterprise: Use own Jitsi server

### **Patient Not Receiving Emails**:
1. Verify email in patient record
2. Check spam/junk folder
3. Whitelist sender address
4. Check email format is valid
5. Check console for send errors

---

## 🎉 Summary

### **What's Working**:
✅ Automatic email sending on meeting creation  
✅ Beautiful HTML email templates  
✅ Professional NPR branding  
✅ Jitsi Meet link included  
✅ One-click join button  
✅ Complete meeting details  
✅ Mobile-responsive design  
✅ Background email sending (non-blocking)  
✅ Error handling and logging  
✅ Support for multiple email providers  

### **Next Steps**:
1. Configure Gmail App Password
2. Download JavaMail dependencies
3. Update EmailService.java
4. Add emails to patient records
5. Test with real meeting
6. Deploy and enjoy! 🎉

---

**Developed by**: NISHIT, PAYAL, RIYA  
**Feature**: Automatic Email Notifications  
**Status**: ✅ Ready for Configuration  
**Version**: NPR Hospital System v2.5
