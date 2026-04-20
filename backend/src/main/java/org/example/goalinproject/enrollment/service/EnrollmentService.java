package org.example.goalinproject.enrollment.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.enrollment.dto.request.*;
import org.example.goalinproject.enrollment.dto.response.*;
import org.example.goalinproject.entity.ConsultationRequest;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;

public interface EnrollmentService {
    Page<PackageResponse> getPackages(int page, int limit, String typeCode, String search);
    PackageDetailResponse getPackageDetail(Long packageId);
    Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String status, int page, int limit);
    ClassDetailResponse getClassDetail(Long classId);
    BookingResponse createBooking(BookingRequest request, User currentUser, String clientIp);
    void handlePaymentCallback(HttpServletRequest request);
    Page<Object> getMyBookings(int page, int limit);
    void cancelBooking(Long bookingId, String reason, User currentUser);
    Page<MyClassResponse> getMyClasses(int page, int limit, String status, User currentUser);
    Map<String, Object> getJoinInfo(Long classId, User currentUser);
    void createConsultationRequest(ConsultationRequestModel request, User currentUser);
    List<ClassResponse> getAvailableClassesForReschedule(Long participationId, User currentUser);
    Page<ConsultationRequest> getMyConsultationRequests(int page, int limit);
    VnPayIpnResponse processVnPayIPN(HttpServletRequest request);
    WorkshopEnrollmentResponse getWorkshopDetailForEnrollment(Long packageId);
    BookingResponse createCoachingPayment(Long sessionId, User currentUser, String clientIp);
    Map<String, Object> registerFreeClass(Long classId, User currentUser);
    void registerWaitlist(Long classId, User currentUser);
    void rescheduleClass(Long participationId, Long newClassId, User currentUser);
}