package org.example.goalinproject.coachinggroup.service;


import org.example.goalinproject.coachinggroup.dto.ai.AiGroupSuggestion;
import org.example.goalinproject.coachinggroup.dto.request.*;
import org.example.goalinproject.coachinggroup.dto.response.*;
import org.example.goalinproject.entity.GroupCoachingRequest;
import org.example.goalinproject.entity.InstructorProfile;
import org.example.goalinproject.entity.User;

import java.util.List;

public interface GroupCoachingService {
    CoachingConfigResponse getConfigMetadata();

    // Thêm method này vào interface cũ
    SubmitResponseDTO createRequest(Long userId, SubmitRequestDTO requestDTO);

    MyRequestStatusResponse getMyRequestStatus(Long userId);

    SubmitResponseDTO updateRequest(Long userId, Long requestId, SubmitRequestDTO requestDTO);

    SubmitResponseDTO cancelRequest(Long userId, Long requestId, CancelRequestDTO dto);

    List<AdminRequestResponse> getRequestsForAdmin(String status, String topic);

    MatchingResultResponse triggerMatching(TriggerMatchingRequest request);

    List<MatchingSuggestionResponse> getMatchingSuggestions();

    void approveClass(ApproveClassRequest request);

    void rejectSuggestion(RejectSuggestionRequest request);

    void addMemberToClass(Long classId, AddMemberRequest request);

    void removeMemberFromClass(Long classId, Long userId, RemoveMemberRequest request, Long adminId);

    List<CoachClassResponse> getMyClassesForCoach(Long coachId);

    List<SessionParticipantResponse> getClassParticipants(Long classId, Long scheduleId, Long coachId);

    void submitAttendance(Long classId, Long sessionId, Long coachId, SubmitAttendanceRequest request);

    void processAiCallbackResult(List<AiGroupSuggestion> suggestions);

    CronJobResponse processDailyJobs();

    MyClassResponse getMyClassDetails(Long userId);

    List<InstructorQuickInfoDTO> searchInstructors(String keyword);

}
