package com.example.hospital.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * SDG-3 specific feature: Preventive Care Reminders
 * Helps track preventive healthcare activities like vaccinations and screenings
 */
public class PreventiveCareReminder {
    private Integer reminderId;
    private Integer patientId;
    private String reminderType;
    private String description;
    private LocalDate dueDate;
    private ReminderPriority priority;
    private ReminderStatus status;
    private LocalDate completedDate;
    private String notes;
    private Integer createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // For joined queries
    private String patientName;

    public enum ReminderPriority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum ReminderStatus {
        PENDING, COMPLETED, OVERDUE, CANCELLED
    }

    public PreventiveCareReminder() {
        this.priority = ReminderPriority.MEDIUM;
        this.status = ReminderStatus.PENDING;
    }

    public Integer getReminderId() {
        return reminderId;
    }

    public void setReminderId(Integer reminderId) {
        this.reminderId = reminderId;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public String getReminderType() {
        return reminderType;
    }

    public void setReminderType(String reminderType) {
        this.reminderType = reminderType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public ReminderPriority getPriority() {
        return priority;
    }

    public void setPriority(ReminderPriority priority) {
        this.priority = priority;
    }

    public ReminderStatus getStatus() {
        return status;
    }

    public void setStatus(ReminderStatus status) {
        this.status = status;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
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

    @Override
    public String toString() {
        return "PreventiveCareReminder{" +
                "reminderId=" + reminderId +
                ", patient='" + patientName + '\'' +
                ", type='" + reminderType + '\'' +
                ", dueDate=" + dueDate +
                ", status=" + status +
                '}';
    }
}
