package com.example.hospital.dao;

import com.example.hospital.model.VideoMeeting;
import com.example.hospital.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of VideoMeetingDAO using JDBC.
 */
public class VideoMeetingDAOImpl implements VideoMeetingDAO {

    @Override
    public Integer createMeeting(VideoMeeting meeting) {
        String sql = "INSERT INTO video_meetings (room_name, patient_id, doctor_id, appointment_id, " +
                    "scheduled_time, duration_minutes, status, meeting_url, meeting_password, " +
                    "purpose, created_by, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, meeting.getRoomName());
            stmt.setInt(2, meeting.getPatientId());
            stmt.setInt(3, meeting.getDoctorId());
            stmt.setObject(4, meeting.getAppointmentId());
            stmt.setString(5, meeting.getScheduledTime().toString());
            stmt.setInt(6, meeting.getDurationMinutes());
            stmt.setString(7, meeting.getStatus().name());
            stmt.setString(8, meeting.getMeetingUrl());
            stmt.setString(9, meeting.getMeetingPassword());
            stmt.setString(10, meeting.getPurpose());
            stmt.setObject(11, meeting.getCreatedBy());
            stmt.setString(12, LocalDateTime.now().toString());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                // SQLite-compatible way to get last inserted ID
                try (PreparedStatement idStmt = conn.prepareStatement("SELECT last_insert_rowid()");
                     ResultSet rs = idStmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public VideoMeeting getMeetingById(Integer meetingId) {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "WHERE m.id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, meetingId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractMeetingFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public VideoMeeting getMeetingByRoomName(String roomName) {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "WHERE m.room_name = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomName);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractMeetingFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<VideoMeeting> getMeetingsByPatientId(Integer patientId) {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "WHERE m.patient_id = ? ORDER BY m.scheduled_time DESC";
        
        List<VideoMeeting> meetings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, patientId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                meetings.add(extractMeetingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return meetings;
    }

    @Override
    public List<VideoMeeting> getMeetingsByDoctorId(Integer doctorId) {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "WHERE m.doctor_id = ? ORDER BY m.scheduled_time DESC";
        
        List<VideoMeeting> meetings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, doctorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                meetings.add(extractMeetingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return meetings;
    }

    @Override
    public List<VideoMeeting> getScheduledMeetings() {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "WHERE m.status = 'SCHEDULED' ORDER BY m.scheduled_time ASC";
        
        List<VideoMeeting> meetings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                meetings.add(extractMeetingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return meetings;
    }

    @Override
    public List<VideoMeeting> getAllMeetings() {
        String sql = "SELECT m.* " +
                    "FROM video_meetings m " +
                    "ORDER BY m.scheduled_time DESC";
        
        List<VideoMeeting> meetings = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                meetings.add(extractMeetingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return meetings;
    }

    @Override
    public boolean updateMeeting(VideoMeeting meeting) {
        String sql = "UPDATE video_meetings SET scheduled_time = ?, duration_minutes = ?, " +
                    "status = ?, purpose = ?, started_at = ?, ended_at = ?, updated_at = ? " +
                    "WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, meeting.getScheduledTime().toString());
            stmt.setInt(2, meeting.getDurationMinutes());
            stmt.setString(3, meeting.getStatus().name());
            stmt.setString(4, meeting.getPurpose());
            stmt.setString(5, meeting.getStartedAt() != null ? meeting.getStartedAt().toString() : null);
            stmt.setString(6, meeting.getEndedAt() != null ? meeting.getEndedAt().toString() : null);
            stmt.setString(7, LocalDateTime.now().toString());
            stmt.setInt(8, meeting.getMeetingId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean deleteMeeting(Integer meetingId) {
        String sql = "DELETE FROM video_meetings WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, meetingId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private VideoMeeting extractMeetingFromResultSet(ResultSet rs) throws SQLException {
        VideoMeeting meeting = new VideoMeeting();
        meeting.setMeetingId(rs.getInt("id"));
        meeting.setRoomName(rs.getString("room_name"));
        meeting.setPatientId(rs.getInt("patient_id"));
        meeting.setDoctorId(rs.getInt("doctor_id"));
        
        // Handle appointment_id which can be NULL
        Object appointmentIdObj = rs.getObject("appointment_id");
        if (appointmentIdObj != null && !rs.wasNull()) {
            meeting.setAppointmentId(((Number) appointmentIdObj).intValue());
        } else {
            meeting.setAppointmentId(null);
        }
        
        meeting.setScheduledTime(LocalDateTime.parse(rs.getString("scheduled_time")));
        meeting.setDurationMinutes(rs.getInt("duration_minutes"));
        
        String status = rs.getString("status");
        if (status != null) {
            meeting.setStatus(VideoMeeting.MeetingStatus.valueOf(status));
        }
        
        meeting.setMeetingUrl(rs.getString("meeting_url"));
        meeting.setMeetingPassword(rs.getString("meeting_password"));
        meeting.setPurpose(rs.getString("purpose"));
        
        String startedAt = rs.getString("started_at");
        if (startedAt != null) {
            meeting.setStartedAt(LocalDateTime.parse(startedAt));
        }
        
        String endedAt = rs.getString("ended_at");
        if (endedAt != null) {
            meeting.setEndedAt(LocalDateTime.parse(endedAt));
        }
        
        // Handle created_by which can be NULL
        Object createdByObj = rs.getObject("created_by");
        if (createdByObj != null && !rs.wasNull()) {
            meeting.setCreatedBy(((Number) createdByObj).intValue());
        } else {
            meeting.setCreatedBy(null);
        }
        
        String createdAt = rs.getString("created_at");
        if (createdAt != null) {
            meeting.setCreatedAt(LocalDateTime.parse(createdAt));
        }
        
        String updatedAt = rs.getString("updated_at");
        if (updatedAt != null) {
            meeting.setUpdatedAt(LocalDateTime.parse(updatedAt));
        }
        
        // Patient and doctor names would require additional queries
        // or can be fetched separately when needed
        
        return meeting;
    }
}
