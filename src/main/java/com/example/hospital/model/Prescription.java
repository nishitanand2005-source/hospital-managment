package com.example.hospital.model;

import java.time.LocalDate;

public class Prescription {
    private Integer id;
    private Integer patientId;
    private Integer doctorId;
    private String patientName;
    private String doctorName;
    private String medicines;
    private String dosage;
    private String frequency;
    private Integer duration; // in days
    private String instructions;
    private LocalDate prescriptionDate;
    
    public Prescription() {}
    
    public Prescription(Integer patientId, Integer doctorId, String medicines, 
                       String dosage, String frequency, Integer duration, String instructions) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medicines = medicines;
        this.dosage = dosage;
        this.frequency = frequency;
        this.duration = duration;
        this.instructions = instructions;
        this.prescriptionDate = LocalDate.now();
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    
    public Integer getDoctorId() { return doctorId; }
    public void setDoctorId(Integer doctorId) { this.doctorId = doctorId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    
    public String getMedicines() { return medicines; }
    public void setMedicines(String medicines) { this.medicines = medicines; }
    
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    
    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }
    
    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }
    
    @Override
    public String toString() {
        return String.format("Prescription #%d - Patient: %s | Doctor: %s | Medicines: %s | Date: %s",
            id, patientName, doctorName, medicines, prescriptionDate);
    }
}
