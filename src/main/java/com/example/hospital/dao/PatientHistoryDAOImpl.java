package com.example.hospital.dao;

import com.example.hospital.model.PatientHistoryRecord;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of PatientHistoryDAO using JDBC.
 */
public class PatientHistoryDAOImpl implements PatientHistoryDAO {

    @Override
    public Integer createHistoryRecord(PatientHistoryRecord record) {
        String sql = "INSERT INTO patient_history (patient_id, doctor_id, appointment_id, visit_date, " +
                    "chief_complaint, diagnosis, treatment, prescription, lab_results, vital_signs, " +
                    "notes, follow_up_instructions, next_visit_date, created_by, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, record.getPatientId());
            stmt.setObject(2, record.getDoctorId());
            stmt.setObject(3, record.getAppointmentId());
            stmt.setString(4, record.getVisitDate().toString());
            stmt.setString(5, record.getChiefComplaint());
            stmt.setString(6, record.getDiagnosis());
            stmt.setString(7, record.getTreatment());
            stmt.setString(8, record.getPrescription());
            stmt.setString(9, record.getLabResults());
            stmt.setString(10, record.getVitalSigns());
            stmt.setString(11, record.getNotes());
            stmt.setString(12, record.getFollowUpInstructions());
            stmt.setString(13, record.getNextVisitDate() != null ? record.getNextVisitDate().toString() : null);
            stmt.setObject(14, record.getCreatedBy());
            stmt.setString(15, LocalDateTime.now().toString());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public PatientHistoryRecord getHistoryRecordById(Integer recordId) {
        String sql = "SELECT h.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM patient_history h " +
                    "LEFT JOIN patients p ON h.patient_id = p.id " +
                    "LEFT JOIN doctors d ON h.doctor_id = d.id " +
                    "WHERE h.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, recordId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractRecordFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<PatientHistoryRecord> getHistoryByPatientId(Integer patientId) {
        String sql = "SELECT h.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM patient_history h " +
                    "LEFT JOIN patients p ON h.patient_id = p.id " +
                    "LEFT JOIN doctors d ON h.doctor_id = d.id " +
                    "WHERE h.patient_id = ? ORDER BY h.visit_date DESC";
        
        List<PatientHistoryRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                records.add(extractRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    @Override
    public List<PatientHistoryRecord> getAllHistoryRecords() {
        String sql = "SELECT h.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM patient_history h " +
                    "LEFT JOIN patients p ON h.patient_id = p.id " +
                    "LEFT JOIN doctors d ON h.doctor_id = d.id " +
                    "ORDER BY h.visit_date DESC";
        
        List<PatientHistoryRecord> records = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                records.add(extractRecordFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }

    @Override
    public boolean updateHistoryRecord(PatientHistoryRecord record) {
        String sql = "UPDATE patient_history SET patient_id = ?, doctor_id = ?, visit_date = ?, " +
                    "chief_complaint = ?, diagnosis = ?, treatment = ?, prescription = ?, " +
                    "lab_results = ?, vital_signs = ?, notes = ?, follow_up_instructions = ?, " +
                    "next_visit_date = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, record.getPatientId());
            stmt.setObject(2, record.getDoctorId());
            stmt.setString(3, record.getVisitDate().toString());
            stmt.setString(4, record.getChiefComplaint());
            stmt.setString(5, record.getDiagnosis());
            stmt.setString(6, record.getTreatment());
            stmt.setString(7, record.getPrescription());
            stmt.setString(8, record.getLabResults());
            stmt.setString(9, record.getVitalSigns());
            stmt.setString(10, record.getNotes());
            stmt.setString(11, record.getFollowUpInstructions());
            stmt.setString(12, record.getNextVisitDate() != null ? record.getNextVisitDate().toString() : null);
            stmt.setString(13, LocalDateTime.now().toString());
            stmt.setInt(14, record.getRecordId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteHistoryRecord(Integer recordId) {
        String sql = "DELETE FROM patient_history WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, recordId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private PatientHistoryRecord extractRecordFromResultSet(ResultSet rs) throws SQLException {
        PatientHistoryRecord record = new PatientHistoryRecord();
        record.setRecordId(rs.getInt("id"));
        record.setPatientId(rs.getInt("patient_id"));
        
        Integer doctorId = rs.getObject("doctor_id", Integer.class);
        record.setDoctorId(doctorId);
        
        Integer appointmentId = rs.getObject("appointment_id", Integer.class);
        record.setAppointmentId(appointmentId);
        
        record.setVisitDate(LocalDate.parse(rs.getString("visit_date")));
        record.setChiefComplaint(rs.getString("chief_complaint"));
        record.setDiagnosis(rs.getString("diagnosis"));
        record.setTreatment(rs.getString("treatment"));
        record.setPrescription(rs.getString("prescription"));
        record.setLabResults(rs.getString("lab_results"));
        record.setVitalSigns(rs.getString("vital_signs"));
        record.setNotes(rs.getString("notes"));
        record.setFollowUpInstructions(rs.getString("follow_up_instructions"));
        
        String nextVisitDate = rs.getString("next_visit_date");
        if (nextVisitDate != null) {
            record.setNextVisitDate(LocalDate.parse(nextVisitDate));
        }
        
        Integer createdBy = rs.getObject("created_by", Integer.class);
        record.setCreatedBy(createdBy);
        
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            record.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            record.setUpdatedAt(LocalDateTime.parse(updatedAt));
        }
        
        record.setPatientName(rs.getString("patient_name"));
        record.setDoctorName(rs.getString("doctor_name"));
        
        return record;
    }
}
