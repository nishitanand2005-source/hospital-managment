package com.example.hospital.model;

import java.time.LocalTime;

public class DoctorSchedule {
    private Integer id;
    private Integer doctorId;
    private String doctorName;
    private String dayOfWeek; // Monday, Tuesday, etc.
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxPatients;
    private String status; // Available, On Leave, Emergency Only
    
    public DoctorSchedule() {}
    
    public DoctorSchedule(Integer doctorId, String dayOfWeek, LocalTime startTime, 
                         LocalTime endTime, Integer maxPatients) {
        this.doctorId = doctorId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxPatients = maxPatients;
        this.status = "Available";
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getDoctorId() { return doctorId; }
    public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }
    
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    
    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }
    
    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }
    
    public Integer getMaxPatients() { return maxPatients; }
    public void setMaxPatients(Integer maxPatients) { this.maxPatients = maxPatients; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    @Override
    public String toString() {
        return String.format("%s: %s - %s to %s (Max: %d patients) [%s]",
            dayOfWeek, doctorName, startTime, endTime, maxPatients, status);
    }
}
