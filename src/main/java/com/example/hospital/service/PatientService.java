package com.example.hospital.service;

import com.example.hospital.dao.PatientDAO;
import com.example.hospital.dao.PatientDAOImpl;
import com.example.hospital.model.Patient;
import com.example.hospital.util.Logger;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PatientService {
    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAOImpl();
    }

    public Patient createPatient(Patient patient) {
        try {
            validatePatient(patient);
            Patient created = patientDAO.create(patient);
            Logger.info("Patient created: " + created.getFullName());
            return created;
        } catch (SQLException e) {
            Logger.logException("Error creating patient", e);
            return null;
        }
    }

    public Patient getPatient(Integer id) {
        try {
            return patientDAO.findById(id);
        } catch (SQLException e) {
            Logger.logException("Error fetching patient", e);
            return null;
        }
    }

    public List<Patient> getAllPatients() {
        try {
            return patientDAO.findAll();
        } catch (SQLException e) {
            Logger.logException("Error fetching patients", e);
            return new ArrayList<>();
        }
    }

    public List<Patient> searchPatients(String searchTerm) {
        try {
            return patientDAO.search(searchTerm);
        } catch (SQLException e) {
            Logger.logException("Error searching patients", e);
            return new ArrayList<>();
        }
    }

    public boolean updatePatient(Patient patient) {
        try {
            validatePatient(patient);
            return patientDAO.update(patient);
        } catch (SQLException e) {
            Logger.logException("Error updating patient", e);
            return false;
        }
    }

    public boolean deletePatient(Integer id) {
        try {
            return patientDAO.delete(id);
        } catch (SQLException e) {
            Logger.logException("Error deleting patient", e);
            return false;
        }
    }

    private void validatePatient(Patient patient) {
        if (patient.getFirstName() == null || patient.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name required");
        }
        if (patient.getLastName() == null || patient.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name required");
        }
    }
}
