package com.example.hospital.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * VideoMeeting entity for scheduling and managing Jitsi video consultations.
 */
public class VideoMeeting {
    private Integer meetingId;
    private String roomName; // Unique Jitsi room name
    private Integer patientId;
    private Integer doctorId;
    private Integer appointmentId;
    private LocalDateTime scheduledTime;
    private Integer durationMinutes;
    private MeetingStatus status;
    private String meetingUrl;
    private String meetingPassword;
    private String purpose;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Integer createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For joined queries
    private String patientName;
    private String doctorName;

    public enum MeetingStatus {
        SCHEDULED, ACTIVE, COMPLETED, CANCELLED, NO_SHOW
    }

    public VideoMeeting() {
        this.status = MeetingStatus.SCHEDULED;
        this.durationMinutes = 30;
        this.roomName = generateRoomName();
    }

    // Getters and Setters
    
    public Integer getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(Integer meetingId) {
        this.meetingId = meetingId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Integer getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Integer doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Integer appointmentId) {
        this.appointmentId = appointmentId;
    }

    public LocalDateTime getScheduledTime() {
        return scheduledTime;
    }

    public void setScheduledTime(LocalDateTime scheduledTime) {
        this.scheduledTime = scheduledTime;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public MeetingStatus getStatus() {
        return status;
    }

    public void setStatus(MeetingStatus status) {
        this.status = status;
    }

    public String getMeetingUrl() {
        return meetingUrl;
    }

    public void setMeetingUrl(String meetingUrl) {
        this.meetingUrl = meetingUrl;
    }

    public String getMeetingPassword() {
        return meetingPassword;
    }

    public void setMeetingPassword(String meetingPassword) {
        this.meetingPassword = meetingPassword;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(LocalDateTime endedAt) {
        this.endedAt = endedAt;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    // Business logic methods
    
    /**
     * Generate a unique room name for Jitsi meeting
     */
    private String generateRoomName() {
        return "hospital-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * Generate Jitsi Meet URL
     */
    public void generateMeetingUrl(String jitsiDomain) {
        if (jitsiDomain == null || jitsiDomain.isEmpty()) {
            jitsiDomain = "meet.jit.si";
        }
        this.meetingUrl = "https://" + jitsiDomain + "/" + this.roomName;
    }

    @Override
    public String toString() {
        return "VideoMeeting{" +
                "meetingId=" + meetingId +
                ", roomName='" + roomName + '\'' +
                ", scheduledTime=" + scheduledTime +
                ", status=" + status +
                '}';
    }
}
