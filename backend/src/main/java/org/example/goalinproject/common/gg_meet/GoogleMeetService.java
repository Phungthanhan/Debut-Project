package org.example.goalinproject.common.gg_meet;


import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;

import java.time.LocalDateTime;
import java.util.List;

public interface GoogleMeetService {
    MeetingInfoRequest createMeetingForAdmin(Long adminId, String classTitle, List<String> guestEmails, LocalDateTime startTime, LocalDateTime endTime) throws Exception ;
    void addAttendeeToEvent(Long adminId, String eventId, String attendeeEmail) throws Exception;
    String getRecordingUrlFromEvent(Long adminId, String eventId);
    List<String> getAllRecordingUrlsFromEvent(Long adminId, String eventId);
}