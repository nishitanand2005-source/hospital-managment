package com.example.hospital.service;

import com.example.hospital.dao.VideoMeetingDAO;
import com.example.hospital.dao.VideoMeetingDAOImpl;
import com.example.hospital.dao.PatientDAO;
import com.example.hospital.dao.PatientDAOImpl;
import com.example.hospital.model.VideoMeeting;
import com.example.hospital.model.Patient;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for video meeting operations.
 * Handles Jitsi meeting creation and management.
 * Email notifications available when configured.
 */
public class VideoMeetingService {
    private final VideoMeetingDAO meetingDAO;
    private final PatientDAO patientDAO;
    private final String jitsiDomain;

    public VideoMeetingService() {
        this.meetingDAO = new VideoMeetingDAOImpl();
        this.patientDAO = new PatientDAOImpl();
        this.jitsiDomain = "meet.jit.si"; // Default Jitsi server
    }

    public VideoMeetingService(VideoMeetingDAO meetingDAO, String jitsiDomain) {
        this.meetingDAO = meetingDAO;
        this.patientDAO = new PatientDAOImpl();
        this.jitsiDomain = jitsiDomain;
    }

    /**
     * Create a new video meeting with auto-generated Jitsi URL
     * Displays meeting details that can be shared with patient
     */
    public Integer createMeeting(VideoMeeting meeting) {
        // Generate Jitsi meeting URL
        meeting.generateMeetingUrl(jitsiDomain);
        
        // Set default status if not set
        if (meeting.getStatus() == null) {
            meeting.setStatus(VideoMeeting.MeetingStatus.SCHEDULED);
        }
        
        // Save meeting to database
        Integer meetingId = meetingDAO.createMeeting(meeting);
        
        // Set the generated ID back to the meeting object
        if (meetingId != null) {
            meeting.setMeetingId(meetingId);
            printMeetingInvitation(meetingId);
        }
        
        return meetingId;
    }
    
    /**
     * Print meeting invitation details that can be shared with patient
     * TODO: Enable email notifications by adding JavaMail library
     */
    private void printMeetingInvitation(Integer meetingId) {
        try {
            VideoMeeting meeting = meetingDAO.getMeetingById(meetingId);
            if (meeting == null) return;
            
            Patient patient = patientDAO.findById(meeting.getPatientId());
            if (patient == null) return;
            
            String patientName = patient.getFirstName() + " " + patient.getLastName();
            String patientEmail = patient.getEmail() != null ? patient.getEmail() : "[No email]";
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("📧 VIDEO CONSULTATION - MEETING DETAILS");
            System.out.println("=".repeat(60));
            System.out.println("Patient: " + patientName);
            System.out.println("Email: " + patientEmail);
            System.out.println("Meeting ID: " + meetingId);
            System.out.println("Room: " + meeting.getRoomName());
            System.out.println("\n🔗 Meeting Link:");
            System.out.println(meeting.getMeetingUrl());
            System.out.println("\n📅 Scheduled: " + meeting.getScheduledTime());
            System.out.println("⏱ Duration: " + meeting.getDurationMinutes() + " minutes");
            System.out.println("🎯 Purpose: " + (meeting.getPurpose() != null ? meeting.getPurpose() : "General Consultation"));
            System.out.println("\n💡 Share this link with the patient via:");
            System.out.println("   • Email, WhatsApp, SMS, or any messaging app");
            System.out.println("   • Patient can join directly from any browser");
            System.out.println("   • No installation required!");
            System.out.println("\n📧 EMAIL FEATURE:");
            System.out.println("   ⚠ Email notifications disabled (JavaMail not configured)");
            System.out.println("   ✓ To enable: See EMAIL_SETUP_GUIDE.md");
            System.out.println("=".repeat(60) + "\n");
            
        } catch (Exception e) {
            System.err.println("Error printing meeting details: " + e.getMessage());
        }
    }

    /**
     * Get meeting by ID
     */
    public VideoMeeting getMeetingById(Integer meetingId) {
        return meetingDAO.getMeetingById(meetingId);
    }

    /**
     * Get meeting by room name
     */
    public VideoMeeting getMeetingByRoomName(String roomName) {
        return meetingDAO.getMeetingByRoomName(roomName);
    }

    /**
     * Get all meetings for a patient
     */
    public List<VideoMeeting> getMeetingsByPatientId(Integer patientId) {
        return meetingDAO.getMeetingsByPatientId(patientId);
    }

    /**
     * Get all meetings for a doctor
     */
    public List<VideoMeeting> getMeetingsByDoctorId(Integer doctorId) {
        return meetingDAO.getMeetingsByDoctorId(doctorId);
    }

    /**
     * Get all scheduled meetings
     */
    public List<VideoMeeting> getScheduledMeetings() {
        return meetingDAO.getScheduledMeetings();
    }

    /**
     * Get all meetings
     */
    public List<VideoMeeting> getAllMeetings() {
        return meetingDAO.getAllMeetings();
    }

    /**
     * Update meeting
     */
    public boolean updateMeeting(VideoMeeting meeting) {
        return meetingDAO.updateMeeting(meeting);
    }

    /**
     * Delete meeting
     */
    public boolean deleteMeeting(Integer meetingId) {
        return meetingDAO.deleteMeeting(meetingId);
    }

    /**
     * Start a meeting
     */
    public boolean startMeeting(Integer meetingId) {
        VideoMeeting meeting = meetingDAO.getMeetingById(meetingId);
        if (meeting == null) {
            return false;
        }

        meeting.setStatus(VideoMeeting.MeetingStatus.ACTIVE);
        meeting.setStartedAt(LocalDateTime.now());
        
        return meetingDAO.updateMeeting(meeting);
    }

    /**
     * End a meeting
     */
    public boolean endMeeting(Integer meetingId) {
        VideoMeeting meeting = meetingDAO.getMeetingById(meetingId);
        if (meeting == null) {
            return false;
        }

        meeting.setStatus(VideoMeeting.MeetingStatus.COMPLETED);
        meeting.setEndedAt(LocalDateTime.now());
        
        return meetingDAO.updateMeeting(meeting);
    }

    /**
     * Cancel a meeting
     */
    public boolean cancelMeeting(Integer meetingId) {
        VideoMeeting meeting = meetingDAO.getMeetingById(meetingId);
        if (meeting == null) {
            return false;
        }

        meeting.setStatus(VideoMeeting.MeetingStatus.CANCELLED);
        
        return meetingDAO.updateMeeting(meeting);
    }
}
