package com.example.hospital.dao;

import com.example.hospital.model.PatientHistoryRecord;
import java.util.List;

/**
 * Data Access Object interface for PatientHistoryRecord operations.
 */
public interface PatientHistoryDAO {
    
    /**
     * Create a new patient history record
     */
    Integer createHistoryRecord(PatientHistoryRecord record);
    
    /**
     * Get history record by ID
     */
    PatientHistoryRecord getHistoryRecordById(Integer recordId);
    
    /**
     * Get all history records for a patient
     */
    List<PatientHistoryRecord> getHistoryByPatientId(Integer patientId);
    
    /**
     * Get all history records
     */
    List<PatientHistoryRecord> getAllHistoryRecords();
    
    /**
     * Update history record
     */
    boolean updateHistoryRecord(PatientHistoryRecord record);
    
    /**
     * Delete history record
     */
    boolean deleteHistoryRecord(Integer recordId);
}
