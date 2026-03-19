package org.example.goalinproject.class_preparation.service;

import org.example.goalinproject.class_preparation.dto.request.AIAdvisorRequest;
import org.example.goalinproject.class_preparation.dto.request.CreateNoteRequest;
import org.example.goalinproject.class_preparation.dto.response.*;

import java.time.LocalDate;
import java.util.List;

public interface ClassPreparationService {
    ClassInsightResponse getClassInsights(Long classId, Long currentUserId);

    ClassInsightResponse getCoachingInsights(Long coachingSessionId, Long currentUserId);

    List<StudentCardResponse> getClassParticipants(Long classId, Long currentUserId);

    AIAdvisorResponse getAIAdvice(Long classId, Long coachingSessionId, AIAdvisorRequest request, Long currentUserId);

    OrientationProfileResponse getOrientationProfile(Long classId, Long coachingSessionId, Long studentId, Long currentUserId);
    // Trong ClassPreparationService
    void createStudentNote(Long classId, Long coachingSessionId, Long studentId, CreateNoteRequest request, Long currentUserId);

    List<TeachingSlotResponse> getInstructorSchedule(Long instructorId, LocalDate fromDate, LocalDate toDate);

    List<StudentCardResponse> getCoachingParticipants(Long sessionId, Long currentUserId);

    void completeClassSchedule(Long scheduleId, Long instructorId);

    Boolean completeSchedule(Long scheduleId, Long instructorId);
}
