package com.example.hospital.dao;

import com.example.hospital.model.Appointment;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of AppointmentDAO using JDBC.
 */
public class AppointmentDAOImpl implements AppointmentDAO {

    @Override
    public Integer createAppointment(Appointment appointment) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, " +
                    "appointment_time, reason, status, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, appointment.getPatientId());
            stmt.setInt(2, appointment.getDoctorId());
            stmt.setString(3, appointment.getAppointmentDate().toString());
            stmt.setString(4, appointment.getAppointmentTime() != null ? appointment.getAppointmentTime().toString() : null);
            stmt.setString(5, appointment.getReason());
            stmt.setString(6, appointment.getStatus().name());
            stmt.setString(7, LocalDateTime.now().toString());
            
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
    public Appointment getAppointmentById(Integer appointmentId) {
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM appointments a " +
                    "LEFT JOIN patients p ON a.patient_id = p.id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractAppointmentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Appointment> getAppointmentsByPatientId(Integer patientId) {
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM appointments a " +
                    "LEFT JOIN patients p ON a.patient_id = p.id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.patient_id = ? ORDER BY a.appointment_date DESC";
        
        List<Appointment> appointments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    @Override
    public List<Appointment> getAppointmentsByDoctorId(Integer doctorId) {
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM appointments a " +
                    "LEFT JOIN patients p ON a.patient_id = p.id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC";
        
        List<Appointment> appointments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM appointments a " +
                    "LEFT JOIN patients p ON a.patient_id = p.id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                    "ORDER BY a.appointment_date DESC";
        
        List<Appointment> appointments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    @Override
    public boolean updateAppointment(Appointment appointment) {
        String sql = "UPDATE appointments SET appointment_date = ?, appointment_time = ?, " +
                    "reason = ?, status = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, appointment.getAppointmentDate().toString());
            stmt.setString(2, appointment.getAppointmentTime() != null ? appointment.getAppointmentTime().toString() : null);
            stmt.setString(3, appointment.getReason());
            stmt.setString(4, appointment.getStatus().name());
            stmt.setInt(5, appointment.getAppointmentId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteAppointment(Integer appointmentId) {
        String sql = "DELETE FROM appointments WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, appointmentId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Appointment> getUpcomingAppointments() {
        String sql = "SELECT a.*, p.name as patient_name, d.name as doctor_name " +
                    "FROM appointments a " +
                    "LEFT JOIN patients p ON a.patient_id = p.id " +
                    "LEFT JOIN doctors d ON a.doctor_id = d.id " +
                    "WHERE a.appointment_date >= ? AND a.status IN ('SCHEDULED', 'CONFIRMED') " +
                    "ORDER BY a.appointment_date ASC";
        
        List<Appointment> appointments = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, LocalDate.now().toString());
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return appointments;
    }

    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(rs.getInt("id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setAppointmentDate(LocalDate.parse(rs.getString("appointment_date")));
        
        String time = rs.getString("appointment_time");
        if (time != null && !time.isEmpty()) {
            appointment.setAppointmentTime(LocalTime.parse(time));
        }
        
        appointment.setReason(rs.getString("reason"));
        
        String status = rs.getString("status");
        if (status != null) {
            try {
                appointment.setStatus(Appointment.AppointmentStatus.valueOf(status.toUpperCase()));
            } catch (IllegalArgumentException e) {
                appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);
            }
        }
        
        appointment.setPatientName(rs.getString("patient_name"));
        appointment.setDoctorName(rs.getString("doctor_name"));
        
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            appointment.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        
        return appointment;
    }
}
