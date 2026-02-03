package org.example.goalinproject.enrollment.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.enrollment.model.request.*;
import org.example.goalinproject.enrollment.model.response.*;
import org.example.goalinproject.entity.ConsultationRequest;
import org.springframework.data.domain.Page;

import java.util.Map;

public interface EnrollmentService {
    // Public APIs
    Page<PackageResponse> getPackages(int page, int limit, String typeCode, String search);
    PackageDetailResponse getPackageDetail(Long packageId);
    Page<ClassResponse> getClasses(Long serviceId, Long instructorId, String status, int page, int limit);
    ClassDetailResponse getClassDetail(Long classId);

    // Booking APIs
    BookingResponse createBooking(BookingRequest request, String clientIp);
    void handlePaymentCallback(HttpServletRequest request);
    Page<Object> getMyBookings(int page, int limit); // Object trả về Transaction info
    void cancelBooking(Long bookingId, String reason);

    // Learning APIs
    Page<MyClassResponse> getMyClasses(int page, int limit, String status);
    Map<String, Object> getJoinInfo(Long classId);

    // Consultation APIs
    void createConsultationRequest(ConsultationRequestModel request);
    Page<ConsultationRequest> getMyConsultationRequests(int page, int limit);
    VnPayIpnResponse processVnPayIPN(HttpServletRequest request);
}