package com.example.hospital.dao;

import com.example.hospital.model.Appointment;
import java.util.List;

/**
 * Data Access Object interface for Appointment operations.
 */
public interface AppointmentDAO {
    
    /**
     * Create a new appointment
     */
    Integer createAppointment(Appointment appointment);
    
    /**
     * Get appointment by ID
     */
    Appointment getAppointmentById(Integer appointmentId);
    
    /**
     * Get all appointments for a patient
     */
    List<Appointment> getAppointmentsByPatientId(Integer patientId);
    
    /**
     * Get all appointments for a doctor
     */
    List<Appointment> getAppointmentsByDoctorId(Integer doctorId);
    
    /**
     * Get all appointments
     */
    List<Appointment> getAllAppointments();
    
    /**
     * Update appointment
     */
    boolean updateAppointment(Appointment appointment);
    
    /**
     * Delete appointment
     */
    boolean deleteAppointment(Integer appointmentId);
    
    /**
     * Get upcoming appointments
     */
    List<Appointment> getUpcomingAppointments();
}
