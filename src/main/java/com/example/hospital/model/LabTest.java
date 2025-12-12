package com.example.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LabTest {
    private Integer id;
    private Integer patientId;
    private String patientName;
    private String testName;
    private String testType; // Blood, Urine, X-Ray, MRI, CT Scan, etc.
    private String status; // Pending, Completed, Cancelled
    private LocalDate testDate;
    private String results;
    private String notes;
    private BigDecimal cost;
    
    public LabTest() {}
    
    public LabTest(Integer patientId, String testName, String testType, LocalDate testDate, BigDecimal cost) {
        this.patientId = patientId;
        this.testName = testName;
        this.testType = testType;
        this.testDate = testDate;
        this.cost = cost;
        this.status = "Pending";
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }
    
    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    
    public String getResults() { return results; }
    public void setResults(String results) { this.results = results; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public java.math.BigDecimal getCost() { return cost; }
    public void setCost(java.math.BigDecimal cost) { this.cost = cost; }
    
    @Override
    public String toString() {
        return String.format("Test #%d - %s (%s) | Patient: %s | Date: %s | Status: %s",
            id, testName, testType, patientName, testDate, status);
    }
}
