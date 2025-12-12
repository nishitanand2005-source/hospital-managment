# Hospital Management System - Complete Source Code Part 1
## DAO Layer and Service Layer

Copy each code block into the specified file path. Create directories as needed.

---

## DAO LAYER - Remaining Implementations

### File: `src/main/java/com/example/hospital/dao/AppointmentDAO.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Appointment;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentDAO {
    Appointment create(Appointment appointment) throws SQLException;
    Appointment findById(Integer id) throws SQLException;
    List<Appointment> findAll() throws SQLException;
    List<Appointment> findByDate(LocalDate date) throws SQLException;
    List<Appointment> findByPatient(Integer patientId) throws SQLException;
    List<Appointment> findByDoctor(Integer doctorId) throws SQLException;
    boolean update(Appointment appointment) throws SQLException;
    boolean delete(Integer id) throws SQLException;
    boolean hasConflict(Integer doctorId, LocalDate date, String time, Integer excludeAppointmentId) throws SQLException;
    int getTodayAppointmentCount() throws SQLException;
}
```

### File: `src/main/java/com/example/hospital/dao/AppointmentDAOImpl.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Appointment;
import com.example.hospital.model.Appointment.AppointmentStatus;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAOImpl implements AppointmentDAO {

    @Override
    public Appointment create(Appointment appointment) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, " +
                "duration_minutes, appointment_type, reason, status, notes, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setString(4, appointment.getAppointmentTime().toString());
            pstmt.setInt(5, appointment.getDurationMinutes());
            pstmt.setString(6, appointment.getAppointmentType());
            pstmt.setString(7, appointment.getReason());
            pstmt.setString(8, appointment.getStatus().name());
            pstmt.setString(9, appointment.getNotes());
            if (appointment.getCreatedBy() != null) {
                pstmt.setInt(10, appointment.getCreatedBy());
            } else {
                pstmt.setNull(10, Types.INTEGER);
            }

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                appointment.setAppointmentId(rs.getInt(1));
            }
        }

        return appointment;
    }

    @Override
    public Appointment findById(Integer id) throws SQLException {
        String sql = "SELECT a.*, " +
                "p.first_name || ' ' || p.last_name as patient_name, " +
                "u.full_name as doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "JOIN users u ON d.user_id = u.user_id " +
                "WHERE a.appointment_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractAppointmentFromResultSet(rs);
            }
        }

        return null;
    }

    @Override
    public List<Appointment> findAll() throws SQLException {
        String sql = "SELECT a.*, " +
                "p.first_name || ' ' || p.last_name as patient_name, " +
                "u.full_name as doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "JOIN users u ON d.user_id = u.user_id " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";

        return executeQuery(sql);
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT a.*, " +
                "p.first_name || ' ' || p.last_name as patient_name, " +
                "u.full_name as doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "JOIN users u ON d.user_id = u.user_id " +
                "WHERE a.appointment_date = ? " +
                "ORDER BY a.appointment_time";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();

            List<Appointment> appointments = new ArrayList<>();
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
            return appointments;
        }
    }

    @Override
    public List<Appointment> findByPatient(Integer patientId) throws SQLException {
        String sql = "SELECT a.*, " +
                "p.first_name || ' ' || p.last_name as patient_name, " +
                "u.full_name as doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "JOIN users u ON d.user_id = u.user_id " +
                "WHERE a.patient_id = ? " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();

            List<Appointment> appointments = new ArrayList<>();
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
            return appointments;
        }
    }

    @Override
    public List<Appointment> findByDoctor(Integer doctorId) throws SQLException {
        String sql = "SELECT a.*, " +
                "p.first_name || ' ' || p.last_name as patient_name, " +
                "u.full_name as doctor_name " +
                "FROM appointments a " +
                "JOIN patients p ON a.patient_id = p.patient_id " +
                "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                "JOIN users u ON d.user_id = u.user_id " +
                "WHERE a.doctor_id = ? " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();

            List<Appointment> appointments = new ArrayList<>();
            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
            return appointments;
        }
    }

    @Override
    public boolean update(Appointment appointment) throws SQLException {
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, " +
                "appointment_time = ?, duration_minutes = ?, appointment_type = ?, reason = ?, " +
                "status = ?, notes = ?, updated_at = CURRENT_TIMESTAMP " +
                "WHERE appointment_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, appointment.getPatientId());
            pstmt.setInt(2, appointment.getDoctorId());
            pstmt.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            pstmt.setString(4, appointment.getAppointmentTime().toString());
            pstmt.setInt(5, appointment.getDurationMinutes());
            pstmt.setString(6, appointment.getAppointmentType());
            pstmt.setString(7, appointment.getReason());
            pstmt.setString(8, appointment.getStatus().name());
            pstmt.setString(9, appointment.getNotes());
            pstmt.setInt(10, appointment.getAppointmentId());

            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        String sql = "UPDATE appointments SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP " +
                "WHERE appointment_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hasConflict(Integer doctorId, LocalDate date, String time, Integer excludeAppointmentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE doctor_id = ? AND appointment_date = ? AND appointment_time = ? " +
                "AND status NOT IN ('CANCELLED', 'NO_SHOW') " +
                "AND appointment_id != ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, doctorId);
            pstmt.setDate(2, Date.valueOf(date));
            pstmt.setString(3, time);
            pstmt.setInt(4, excludeAppointmentId == null ? -1 : excludeAppointmentId);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }

        return false;
    }

    @Override
    public int getTodayAppointmentCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments " +
                "WHERE appointment_date = date('now') AND status NOT IN ('CANCELLED', 'NO_SHOW')";

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    private List<Appointment> executeQuery(String sql) throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                appointments.add(extractAppointmentFromResultSet(rs));
            }
        }

        return appointments;
    }

    private Appointment extractAppointmentFromResultSet(ResultSet rs) throws SQLException {
        Appointment appointment = new Appointment();
        appointment.setAppointmentId(rs.getInt("appointment_id"));
        appointment.setPatientId(rs.getInt("patient_id"));
        appointment.setDoctorId(rs.getInt("doctor_id"));
        appointment.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        appointment.setAppointmentTime(LocalTime.parse(rs.getString("appointment_time")));
        appointment.setDurationMinutes(rs.getInt("duration_minutes"));
        appointment.setAppointmentType(rs.getString("appointment_type"));
        appointment.setReason(rs.getString("reason"));
        appointment.setStatus(AppointmentStatus.valueOf(rs.getString("status")));
        appointment.setNotes(rs.getString("notes"));
        
        int createdBy = rs.getInt("created_by");
        if (!rs.wasNull()) appointment.setCreatedBy(createdBy);

        appointment.setPatientName(rs.getString("patient_name"));
        appointment.setDoctorName(rs.getString("doctor_name"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) appointment.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) appointment.setUpdatedAt(updatedAt.toLocalDateTime());

        return appointment;
    }
}
```

### File: `src/main/java/com/example/hospital/dao/DoctorDAO.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Doctor;
import java.sql.SQLException;
import java.util.List;

public interface DoctorDAO {
    Doctor findById(Integer id) throws SQLException;
    List<Doctor> findAll() throws SQLException;
    List<Doctor> findByDepartment(Integer departmentId) throws SQLException;
    Doctor create(Doctor doctor) throws SQLException;
    boolean update(Doctor doctor) throws SQLException;
}
```

### File: `src/main/java/com/example/hospital/dao/DoctorDAOImpl.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Doctor;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAOImpl implements DoctorDAO {

    @Override
    public Doctor findById(Integer id) throws SQLException {
        String sql = "SELECT d.*, u.full_name as doctor_name, dep.department_name " +
                "FROM doctors d " +
                "LEFT JOIN users u ON d.user_id = u.user_id " +
                "LEFT JOIN departments dep ON d.department_id = dep.department_id " +
                "WHERE d.doctor_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractDoctorFromResultSet(rs);
            }
        }

        return null;
    }

    @Override
    public List<Doctor> findAll() throws SQLException {
        String sql = "SELECT d.*, u.full_name as doctor_name, dep.department_name " +
                "FROM doctors d " +
                "LEFT JOIN users u ON d.user_id = u.user_id " +
                "LEFT JOIN departments dep ON d.department_id = dep.department_id " +
                "WHERE d.is_active = 1 " +
                "ORDER BY u.full_name";

        return executeQuery(sql);
    }

    @Override
    public List<Doctor> findByDepartment(Integer departmentId) throws SQLException {
        String sql = "SELECT d.*, u.full_name as doctor_name, dep.department_name " +
                "FROM doctors d " +
                "LEFT JOIN users u ON d.user_id = u.user_id " +
                "LEFT JOIN departments dep ON d.department_id = dep.department_id " +
                "WHERE d.department_id = ? AND d.is_active = 1 " +
                "ORDER BY u.full_name";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, departmentId);
            ResultSet rs = pstmt.executeQuery();

            List<Doctor> doctors = new ArrayList<>();
            while (rs.next()) {
                doctors.add(extractDoctorFromResultSet(rs));
            }
            return doctors;
        }
    }

    @Override
    public Doctor create(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctors (user_id, license_number, specialization, department_id, " +
                "qualification, experience_years, consultation_fee, available_days, available_hours, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (doctor.getUserId() != null) {
                pstmt.setInt(1, doctor.getUserId());
            } else {
                pstmt.setNull(1, Types.INTEGER);
            }
            pstmt.setString(2, doctor.getLicenseNumber());
            pstmt.setString(3, doctor.getSpecialization());
            if (doctor.getDepartmentId() != null) {
                pstmt.setInt(4, doctor.getDepartmentId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }
            pstmt.setString(5, doctor.getQualification());
            if (doctor.getExperienceYears() != null) {
                pstmt.setInt(6, doctor.getExperienceYears());
            } else {
                pstmt.setNull(6, Types.INTEGER);
            }
            if (doctor.getConsultationFee() != null) {
                pstmt.setBigDecimal(7, doctor.getConsultationFee());
            } else {
                pstmt.setNull(7, Types.DECIMAL);
            }
            pstmt.setString(8, doctor.getAvailableDays());
            pstmt.setString(9, doctor.getAvailableHours());
            pstmt.setInt(10, doctor.isActive() ? 1 : 0);

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                doctor.setDoctorId(rs.getInt(1));
            }
        }

        return doctor;
    }

    @Override
    public boolean update(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctors SET license_number = ?, specialization = ?, department_id = ?, " +
                "qualification = ?, experience_years = ?, consultation_fee = ?, available_days = ?, " +
                "available_hours = ?, is_active = ? WHERE doctor_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, doctor.getLicenseNumber());
            pstmt.setString(2, doctor.getSpecialization());
            if (doctor.getDepartmentId() != null) {
                pstmt.setInt(3, doctor.getDepartmentId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setString(4, doctor.getQualification());
            if (doctor.getExperienceYears() != null) {
                pstmt.setInt(5, doctor.getExperienceYears());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            if (doctor.getConsultationFee() != null) {
                pstmt.setBigDecimal(6, doctor.getConsultationFee());
            } else {
                pstmt.setNull(6, Types.DECIMAL);
            }
            pstmt.setString(7, doctor.getAvailableDays());
            pstmt.setString(8, doctor.getAvailableHours());
            pstmt.setInt(9, doctor.isActive() ? 1 : 0);
            pstmt.setInt(10, doctor.getDoctorId());

            return pstmt.executeUpdate() > 0;
        }
    }

    private List<Doctor> executeQuery(String sql) throws SQLException {
        List<Doctor> doctors = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                doctors.add(extractDoctorFromResultSet(rs));
            }
        }

        return doctors;
    }

    private Doctor extractDoctorFromResultSet(ResultSet rs) throws SQLException {
        Doctor doctor = new Doctor();
        doctor.setDoctorId(rs.getInt("doctor_id"));
        
        int userId = rs.getInt("user_id");
        if (!rs.wasNull()) doctor.setUserId(userId);
        
        doctor.setLicenseNumber(rs.getString("license_number"));
        doctor.setSpecialization(rs.getString("specialization"));
        
        int deptId = rs.getInt("department_id");
        if (!rs.wasNull()) doctor.setDepartmentId(deptId);
        
        doctor.setQualification(rs.getString("qualification"));
        
        int expYears = rs.getInt("experience_years");
        if (!rs.wasNull()) doctor.setExperienceYears(expYears);
        
        doctor.setConsultationFee(rs.getBigDecimal("consultation_fee"));
        doctor.setAvailableDays(rs.getString("available_days"));
        doctor.setAvailableHours(rs.getString("available_hours"));
        doctor.setActive(rs.getInt("is_active") == 1);
        doctor.setDoctorName(rs.getString("doctor_name"));
        doctor.setDepartmentName(rs.getString("department_name"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) doctor.setCreatedAt(createdAt.toLocalDateTime());

        return doctor;
    }
}
```

Continue to Part 2...
