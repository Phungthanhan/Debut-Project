package org.example.goalinproject.common.gg_meet;


import org.example.goalinproject.class_service_management.dto.request.MeetingInfoRequest;

import java.util.List;

public interface GoogleMeetService {
    String getAuthorizationUrl(String email) throws Exception;
    void saveTokenFromCode(String code, String email) throws Exception;
    MeetingInfoRequest createMeetingForAdmin(Long adminId, String classTitle) throws Exception;
    void addAttendeeToEvent(Long adminId, String eventId, String attendeeEmail) throws Exception;
    String getRecordingUrlFromEvent(Long adminId, String eventId);
    // Lấy TẤT CẢ các link record đang có trong 1 Event
    List<String> getAllRecordingUrlsFromEvent(Long adminId, String eventId);
}