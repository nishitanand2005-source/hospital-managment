package com.example.hospital.dao;

import com.example.hospital.model.Patient;
import java.sql.SQLException;
import java.util.List;

public interface PatientDAO {
    Patient create(Patient patient) throws SQLException;
    Patient findById(Integer id) throws SQLException;
    List<Patient> findAll() throws SQLException;
    List<Patient> search(String searchTerm) throws SQLException;
    boolean update(Patient patient) throws SQLException;
    boolean delete(Integer id) throws SQLException;
    int getActivePatientCount() throws SQLException;
}
