package com.example.hospital.dao;

import com.example.hospital.model.Prescription;
import java.util.List;

public interface PrescriptionDAO {
    boolean addPrescription(Prescription prescription);
    Prescription getPrescriptionById(int id);
    List<Prescription> getAllPrescriptions();
    List<Prescription> getPrescriptionsByPatient(int patientId);
    List<Prescription> getPrescriptionsByDoctor(int doctorId);
    boolean updatePrescription(Prescription prescription);
    boolean deletePrescription(int id);
}
