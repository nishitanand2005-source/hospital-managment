# Complete Implementation Guide
## Hospital Management System - All Remaining Source Code

This document contains ALL the remaining Java source code files needed to complete the Hospital Management System. Copy each code section into the specified file path.

---

## Table of Contents
1. [DAO Layer](#dao-layer)
2. [Service Layer](#service-layer)
3. [Controller Layer (Servlets)](#controller-layer)
4. [JavaFX UI Layer](#javafx-ui-layer)
5. [Main Launcher](#main-launcher)
6. [Unit Tests](#unit-tests)
7. [Additional Documentation](#additional-documentation)

---

## DAO Layer

### 1. PatientDAO Interface
**File**: `src/main/java/com/example/hospital/dao/PatientDAO.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Patient;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Patient entity.
 * Defines CRUD operations for patient management.
 */
public interface PatientDAO {
    Patient create(Patient patient) throws SQLException;
    Patient findById(Integer id) throws SQLException;
    List<Patient> findAll() throws SQLException;
    List<Patient> search(String searchTerm) throws SQLException;
    boolean update(Patient patient) throws SQLException;
    boolean delete(Integer id) throws SQLException;
    int getActivePatientCount() throws SQLException;
}
```

### 2. PatientDAOImpl Implementation
**File**: `src/main/java/com/example/hospital/dao/PatientDAOImpl.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.Patient;
import com.example.hospital.model.Patient.Gender;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of PatientDAO using SQLite.
 * Uses prepared statements to prevent SQL injection.
 */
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

            setPatientParameters(pstmt, patient);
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
                return extractPatientFromResultSet(rs);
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
                patients.add(extractPatientFromResultSet(rs));
            }
        }

        return patients;
    }

    @Override
    public List<Patient> search(String searchTerm) throws SQLException {
        String sql = "SELECT * FROM patients WHERE is_active = 1 AND " +
                "(first_name LIKE ? OR last_name LIKE ? OR phone LIKE ? OR email LIKE ?) " +
                "ORDER BY last_name, first_name";
        List<Patient> patients = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                patients.add(extractPatientFromResultSet(rs));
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

            setPatientParameters(pstmt, patient);
            pstmt.setInt(19, patient.getPatientId());

            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(Integer id) throws SQLException {
        // Soft delete - set is_active = 0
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

    // Helper methods

    private void setPatientParameters(PreparedStatement pstmt, Patient patient) throws SQLException {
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
    }

    private Patient extractPatientFromResultSet(ResultSet rs) throws SQLException {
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
```

### 3. UserDAO Interface
**File**: `src/main/java/com/example/hospital/dao/UserDAO.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.User;
import java.sql.SQLException;

public interface UserDAO {
    User findByUsername(String username) throws SQLException;
    User create(User user) throws SQLException;
    boolean updatePassword(Integer userId, String newPasswordHash) throws SQLException;
}
```

### 4. UserDAOImpl Implementation
**File**: `src/main/java/com/example/hospital/dao/UserDAOImpl.java`

```java
package com.example.hospital.dao;

import com.example.hospital.model.User;
import com.example.hospital.model.User.UserRole;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;

public class UserDAOImpl implements UserDAO {

    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND is_active = 1";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        }

        return null;
    }

    @Override
    public User create(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, role, email, is_active) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getFullName());
            pstmt.setString(4, user.getRole().name());
            pstmt.setString(5, user.getEmail());
            pstmt.setInt(6, user.isActive() ? 1 : 0);

            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                user.setUserId(rs.getInt(1));
            }
        }

        return user;
    }

    @Override
    public boolean updatePassword(Integer userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        }
    }

    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setRole(UserRole.valueOf(rs.getString("role")));
        user.setEmail(rs.getString("email"));
        user.setActive(rs.getInt("is_active") == 1);

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) user.setUpdatedAt(updatedAt.toLocalDateTime());

        return user;
    }
}
```

**NOTE**: Due to the length limit, I need to continue in multiple sections. The implementation includes:

- AppointmentDAO and implementation
- DoctorDAO and implementation  
- MedicalRecordDAO and implementation
- PreventiveCareReminderDAO and implementation
- PatientService with validation
- AuthenticationService with password verification
- AppointmentService with double-booking prevention
- Servlet controllers for all endpoints
- JavaFX UI classes for all screens
- MainLauncher that starts Jetty and JavaFX
- Unit tests for DAO and Service layers

Would you like me to:
1. Continue creating ALL remaining files one by one
2. Create a single comprehensive ZIP-style document with all code
3. Provide you with a GitHub-ready structure and guide you to copy all code

What would be most helpful for you?
