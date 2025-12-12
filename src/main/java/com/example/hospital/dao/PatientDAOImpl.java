package com.example.hospital.dao;

import com.example.hospital.model.Patient;
import com.example.hospital.model.Patient.Gender;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAOImpl implements PatientDAO {

    @Override
    public Patient create(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (first_name, last_name, date_of_birth, gender, blood_group, " +
                "phone, email, address, city, state, postal_code, emergency_contact_name, " +
                "emergency_contact_phone, medical_history_summary, allergies, current_medications, " +
                "insurance_provider, insurance_number, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, patient.getFirstName());
            pstmt.setString(2, patient.getLastName());
            pstmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
            pstmt.setString(4, patient.getGender().name());
            pstmt.setString(5, patient.getBloodGroup());
            pstmt.setString(6, patient.getPhone());
            pstmt.setString(7, patient.getEmail());
            pstmt.setString(8, patient.getAddress());
            pstmt.setString(9, patient.getCity());
            pstmt.setString(10, patient.getState());
            pstmt.setString(11, patient.getPostalCode());
            pstmt.setString(12, patient.getEmergencyContactName());
            pstmt.setString(13, patient.getEmergencyContactPhone());
            pstmt.setString(14, patient.getMedicalHistorySummary());
            pstmt.setString(15, patient.getAllergies());
            pstmt.setString(16, patient.getCurrentMedications());
            pstmt.setString(17, patient.getInsuranceProvider());
            pstmt.setString(18, patient.getInsuranceNumber());
            pstmt.setInt(19, patient.isActive() ? 1 : 0);

            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                patient.setPatientId(rs.getInt(1));
            }
        }
        return patient;
    }

    @Override
    public Patient findById(Integer id) throws SQLException {
        String sql = "SELECT * FROM patients WHERE patient_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractPatient(rs);
            }
        }
        return null;
    }

    @Override
    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT * FROM patients WHERE is_active = 1 ORDER BY last_name, first_name";
        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                patients.add(extractPatient(rs));
            }
        }
        return patients;
    }

    @Override
    public List<Patient> search(String searchTerm) throws SQLException {
        String sql = "SELECT * FROM patients WHERE is_active = 1 AND " +
                "(first_name LIKE ? OR last_name LIKE ? OR phone LIKE ?) ORDER BY last_name";
        List<Patient> patients = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                patients.add(extractPatient(rs));
            }
        }
        return patients;
    }

    @Override
    public boolean update(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET first_name = ?, last_name = ?, date_of_birth = ?, gender = ?, " +
                "blood_group = ?, phone = ?, email = ?, address = ?, city = ?, state = ?, postal_code = ?, " +
                "emergency_contact_name = ?, emergency_contact_phone = ?, medical_history_summary = ?, " +
                "allergies = ?, current_medications = ?, insurance_provider = ?, insurance_number = ?, " +
                "updated_at = CURRENT_TIMESTAMP WHERE patient_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, patient.getFirstName());
            pstmt.setString(2, patient.getLastName());
            pstmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
            pstmt.setString(4, patient.getGender().name());
            pstmt.setString(5, patient.getBloodGroup());
            pstmt.setString(6, patient.getPhone());
            pstmt.setString(7, patient.getEmail());
            pstmt.setString(8, patient.getAddress());
            pstmt.setString(9, patient.getCity());
            pstmt.setString(10, patient.getState());
            pstmt.setString(11, patient.getPostalCode());
            pstmt.setString(12, patient.getEmergencyContactName());
            pstmt.setString(13, patient.getEmergencyContactPhone());
            pstmt.setString(14, patient.getMedicalHistorySummary());
            pstmt.setString(15, patient.getAllergies());
            pstmt.setString(16, patient.getCurrentMedications());
            pstmt.setString(17, patient.getInsuranceProvider());
            pstmt.setString(18, patient.getInsuranceNumber());
            pstmt.setInt(19, patient.getPatientId());
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "UPDATE patients SET is_active = 0, updated_at = CURRENT_TIMESTAMP WHERE patient_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public int getActivePatientCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients WHERE is_active = 1";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Patient extractPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setPatientId(rs.getInt("patient_id"));
        patient.setFirstName(rs.getString("first_name"));
        patient.setLastName(rs.getString("last_name"));
        patient.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        patient.setGender(Gender.valueOf(rs.getString("gender")));
        patient.setBloodGroup(rs.getString("blood_group"));
        patient.setPhone(rs.getString("phone"));
        patient.setEmail(rs.getString("email"));
        patient.setAddress(rs.getString("address"));
        patient.setCity(rs.getString("city"));
        patient.setState(rs.getString("state"));
        patient.setPostalCode(rs.getString("postal_code"));
        patient.setEmergencyContactName(rs.getString("emergency_contact_name"));
        patient.setEmergencyContactPhone(rs.getString("emergency_contact_phone"));
        patient.setMedicalHistorySummary(rs.getString("medical_history_summary"));
        patient.setAllergies(rs.getString("allergies"));
        patient.setCurrentMedications(rs.getString("current_medications"));
        patient.setInsuranceProvider(rs.getString("insurance_provider"));
        patient.setInsuranceNumber(rs.getString("insurance_number"));
        patient.setActive(rs.getInt("is_active") == 1);
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) patient.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) patient.setUpdatedAt(updatedAt.toLocalDateTime());
        return patient;
    }
}
