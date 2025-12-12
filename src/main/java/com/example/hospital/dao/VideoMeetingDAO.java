package com.example.hospital.dao;

import com.example.hospital.model.VideoMeeting;
import java.util.List;

/**
 * Data Access Object interface for VideoMeeting operations.
 */
public interface VideoMeetingDAO {
    
    /**
     * Create a new video meeting
     */
    Integer createMeeting(VideoMeeting meeting);
    
    /**
     * Get meeting by ID
     */
    VideoMeeting getMeetingById(Integer meetingId);
    
    /**
     * Get meeting by room name
     */
    VideoMeeting getMeetingByRoomName(String roomName);
    
    /**
     * Get all meetings for a patient
     */
    List<VideoMeeting> getMeetingsByPatientId(Integer patientId);
    
    /**
     * Get all meetings for a doctor
     */
    List<VideoMeeting> getMeetingsByDoctorId(Integer doctorId);
    
    /**
     * Get all scheduled meetings
     */
    List<VideoMeeting> getScheduledMeetings();
    
    /**
     * Get all meetings
     */
    List<VideoMeeting> getAllMeetings();
    
    /**
     * Update meeting
     */
    boolean updateMeeting(VideoMeeting meeting);
    
    /**
     * Delete meeting
     */
    boolean deleteMeeting(Integer meetingId);
}
