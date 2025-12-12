package com.example.hospital.model;

public class EmergencyContact {
    private Integer id;
    private Integer patientId;
    private String patientName;
    private String contactName;
    private String relationship;
    private String phone;
    private String email;
    private String address;
    private boolean isPrimary;
    
    public EmergencyContact() {}
    
    public EmergencyContact(Integer patientId, String contactName, String relationship, 
                           String phone, String email, boolean isPrimary) {
        this.patientId = patientId;
        this.contactName = contactName;
        this.relationship = relationship;
        this.phone = phone;
        this.email = email;
        this.isPrimary = isPrimary;
    }
    
    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public boolean isPrimary() { return isPrimary; }
    public void setPrimary(boolean primary) { isPrimary = primary; }
    
    @Override
    public String toString() {
        return String.format("%s (%s) - %s | Phone: %s%s",
            contactName, relationship, patientName, phone, isPrimary ? " [PRIMARY]" : "");
    }
}
