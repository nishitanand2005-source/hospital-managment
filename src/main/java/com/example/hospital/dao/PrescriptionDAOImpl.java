package com.example.hospital.dao;

import com.example.hospital.model.Prescription;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAOImpl implements PrescriptionDAO {
    
    @Override
    public boolean addPrescription(Prescription prescription) {
        String sql = "INSERT INTO prescriptions (patient_id, doctor_id, medicines, dosage, frequency, duration, instructions, prescription_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, prescription.getPatientId());
            pstmt.setInt(2, prescription.getDoctorId());
            pstmt.setString(3, prescription.getMedicines());
            pstmt.setString(4, prescription.getDosage());
            pstmt.setString(5, prescription.getFrequency());
            pstmt.setInt(6, prescription.getDuration());
            pstmt.setString(7, prescription.getInstructions());
            pstmt.setString(8, prescription.getPrescriptionDate().toString());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public Prescription getPrescriptionById(int id) {
        String sql = "SELECT p.*, pat.name as patient_name, d.name as doctor_name " +
                    "FROM prescriptions p " +
                    "LEFT JOIN patients pat ON p.patient_id = pat.id " +
                    "LEFT JOIN doctors d ON p.doctor_id = d.id " +
                    "WHERE p.id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractPrescription(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    @Override
    public List<Prescription> getAllPrescriptions() {
        List<Prescription> prescriptions = new ArrayList<>();
        String sql = "SELECT p.*, pat.name as patient_name, d.name as doctor_name " +
                    "FROM prescriptions p " +
                    "LEFT JOIN patients pat ON p.patient_id = pat.id " +
                    "LEFT JOIN doctors d ON p.doctor_id = d.id " +
                    "ORDER BY p.prescription_date DESC";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                prescriptions.add(extractPrescription(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prescriptions;
    }
    
    @Override
    public List<Prescription> getPrescriptionsByPatient(int patientId) {
        List<Prescription> prescriptions = new ArrayList<>();
        String sql = "SELECT p.*, pat.name as patient_name, d.name as doctor_name " +
                    "FROM prescriptions p " +
                    "LEFT JOIN patients pat ON p.patient_id = pat.id " +
                    "LEFT JOIN doctors d ON p.doctor_id = d.id " +
                    "WHERE p.patient_id = ? " +
                    "ORDER BY p.prescription_date DESC";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                prescriptions.add(extractPrescription(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prescriptions;
    }
    
    @Override
    public List<Prescription> getPrescriptionsByDoctor(int doctorId) {
        List<Prescription> prescriptions = new ArrayList<>();
        String sql = "SELECT p.*, pat.name as patient_name, d.name as doctor_name " +
                    "FROM prescriptions p " +
                    "LEFT JOIN patients pat ON p.patient_id = pat.id " +
                    "LEFT JOIN doctors d ON p.doctor_id = d.id " +
                    "WHERE p.doctor_id = ? " +
                    "ORDER BY p.prescription_date DESC";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                prescriptions.add(extractPrescription(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return prescriptions;
    }
    
    @Override
    public boolean updatePrescription(Prescription prescription) {
        String sql = "UPDATE prescriptions SET medicines=?, dosage=?, frequency=?, duration=?, instructions=? WHERE id=?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, prescription.getMedicines());
            pstmt.setString(2, prescription.getDosage());
            pstmt.setString(3, prescription.getFrequency());
            pstmt.setInt(4, prescription.getDuration());
            pstmt.setString(5, prescription.getInstructions());
            pstmt.setInt(6, prescription.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deletePrescription(int id) {
        String sql = "DELETE FROM prescriptions WHERE id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hospital.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private Prescription extractPrescription(ResultSet rs) throws SQLException {
        Prescription prescription = new Prescription();
        prescription.setId(rs.getInt("id"));
        prescription.setPatientId(rs.getInt("patient_id"));
        prescription.setDoctorId(rs.getInt("doctor_id"));
        prescription.setPatientName(rs.getString("patient_name"));
        prescription.setDoctorName(rs.getString("doctor_name"));
        prescription.setMedicines(rs.getString("medicines"));
        prescription.setDosage(rs.getString("dosage"));
        prescription.setFrequency(rs.getString("frequency"));
        prescription.setDuration(rs.getInt("duration"));
        prescription.setInstructions(rs.getString("instructions"));
        prescription.setPrescriptionDate(LocalDate.parse(rs.getString("prescription_date")));
        return prescription;
    }
}
