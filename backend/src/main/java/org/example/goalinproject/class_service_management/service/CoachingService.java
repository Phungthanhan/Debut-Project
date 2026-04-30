package org.example.goalinproject.class_service_management.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.class_service_management.dto.request.CoachingCreateRequest;
import org.example.goalinproject.class_service_management.dto.request.CoachingScheduleRequest;
import org.example.goalinproject.class_service_management.dto.request.PayCoachingRequest;
import org.example.goalinproject.class_service_management.dto.response.CoachingResponse;
import org.example.goalinproject.class_service_management.dto.response.PageResponse;
import org.example.goalinproject.class_service_management.enums.ECoachingStatus;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.enrollment.dto.response.MyCoachingResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.entity.CoachingSession;

import java.util.List;

public interface CoachingService {
    PageResponse<CoachingResponse> getAllSessions(
            int page, int size, String search, String statusStr, String priceRange, List<String> dateRange,
            Long studentId, Long instructorId, Long operatorId, String sort
    );    CoachingResponse createSession(CoachingCreateRequest request);
    VnPayIpnResponse processVnPayIPN(HttpServletRequest request);
    void verifyPaymentReturn(HttpServletRequest request);
    CoachingResponse getSessionDetail(Long id);
    CoachingResponse updateSession(Long id, CoachingCreateRequest request);
    void deleteSession(Long id);
    CoachingResponse scheduleSession(Long id, CoachingScheduleRequest request);
    PaymentTransactionResponse payForCoaching(Long sessionId, Long userId, PayCoachingRequest request);;
    void changeStatus(Long id, ECoachingStatus status);
    void cancelSession(Long id, String reason);
    void handleOperatorDecision(Long sessionId, boolean isAccepted);
    List<CoachingResponse> getMyPendingPayments();
    List<MyCoachingResponse> getMyCoachingSchedule(Long userId);
}
