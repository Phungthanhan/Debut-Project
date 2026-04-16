package org.example.goalinproject.operating.service;

import org.example.goalinproject.entity.CoachingSession;
import org.example.goalinproject.operating.dto.request.AttendanceUpdateRequest;
import org.example.goalinproject.operating.dto.request.CreateIncidentRequest;
import org.example.goalinproject.operating.dto.request.PublishRecapRequest;
import org.example.goalinproject.operating.dto.request.SaveRecapRequest;
import org.example.goalinproject.operating.dto.response.*;

import java.time.LocalDate;
import java.util.List;

public interface OperatingService {
    // Cập nhật signature của hàm
    List<MyScheduleResponse> getMySchedules(Long operatorId, LocalDate fromDate, LocalDate toDate, String status, String keyword);
    void updateOperatorStatus(Long id, String type, String status, Long currentUserId);

    ScheduleDetailResponse getScheduleDetail(Long id, String type);

    List<AttendanceParticipantResponse> getAttendanceParticipants(Long scheduleId, String type);

    // Thêm hàm này vào interface
    void updateMeetingLink(Long id, String type, String newLink, Long currentUserId);

    void reportIncident(Long scheduleId, String type, CreateIncidentRequest request, Long reporterId);

    // Thêm vào Interface
    void updateRecordingUrl(Long id, String type, String recordingUrl, Long currentUserId);

    // Thêm hàm này vào interface
    RecapResponse getRecapContent(Long id, String type);

    // Thêm hàm này vào interface
    void saveRecapDraft(Long id, String type, SaveRecapRequest request, Long currentUserId);

    PublishRecapResponse publishRecap(Long id, String type, PublishRecapRequest request, Long currentUserId);

    AcceptSessionResponse acceptCoachingSession(Long sessionId, Long operatorId);

    void submitBulkAttendance(Long scheduleId, String type, List<AttendanceUpdateRequest> requests, Long operatorId);

    List<IncidentResponse> getIncidents(Long scheduleId, String type);

    // Trong OperatingService.java
    void rejectCoachingSession(Long sessionId, Long operatorId, String reason);
    String generateMeetingLink(Long id, String type, Long currentUserId);

}
