package org.example.goalinproject.enrollment.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.model.request.BookingRequest;
import org.example.goalinproject.enrollment.model.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/enrollment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    // API-032: Lấy danh sách gói
    @GetMapping("/packages")
    public ResponseEntity<?> getPackages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false, name = "type_code") String typeCode,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Success")
                .result(enrollmentService.getPackages(page, limit, typeCode, search))
                .build());
    }

    // API-036: Booking Class -> Trả về Link VNPAY
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(
            @RequestBody BookingRequest request,
            HttpServletRequest httpServletRequest // Để lấy IP
    ) {
        String clientIp = getClientIp(httpServletRequest);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(201)
                .message("Booking Initialized")
                .result(enrollmentService.createBooking(request, clientIp))
                .build());
    }

    // API Callback từ VNPAY (Server to Server)
    @GetMapping("/vnpay-return")
    public ResponseEntity<?> vnPayReturn(HttpServletRequest request) {
        enrollmentService.handlePaymentCallback(request);

        // Trả về trang kết quả (Hoặc Redirect về Frontend)
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Payment Processed Successfully")
                .build());
    }

    // Helper lấy IP chuẩn
    private String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }
    @GetMapping("/packages/{packageId}")
    public ResponseEntity<?> getPackageDetail(@PathVariable Long packageId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getPackageDetail(packageId)));
    }

    // API-034: Danh sách lớp
    @GetMapping("/classes")
    public ResponseEntity<?> getClasses(
            @RequestParam(required = false) Long service_id,
            @RequestParam(required = false) Long instructor_id,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                enrollmentService.getClasses(service_id, instructor_id, status, page, limit)
        ));
    }

    // API-035: Chi tiết lớp
    @GetMapping("/classes/{classId}")
    public ResponseEntity<?> getClassDetail(@PathVariable Long classId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getClassDetail(classId)));
    }

    // API-038: Hủy Booking
    @DeleteMapping("/class-bookings/{bookingId}")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long bookingId,
            @RequestBody(required = false) Map<String, String> body
    ) {
        String reason = body != null ? body.get("reason") : "";
        enrollmentService.cancelBooking(bookingId, reason);
        return ResponseEntity.ok(ApiResponse.success("Cancelled successfully"));
    }

    // API-042: Lớp học của tôi
    @GetMapping("/my/classes")
    public ResponseEntity<?> getMyClasses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String status
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                enrollmentService.getMyClasses(page, limit, status)
        ));
    }

    // API-043: Lấy link vào học
    @GetMapping("/classes/{classId}/join-info")
    public ResponseEntity<?> getJoinInfo(@PathVariable Long classId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getJoinInfo(classId)));
    }

    // API-044: Gửi yêu cầu tư vấn
    @PostMapping("/consultation-requests")
    public ResponseEntity<?> createConsultation(@RequestBody ConsultationRequestModel req) {
        enrollmentService.createConsultationRequest(req);
        return ResponseEntity.ok(ApiResponse.created("Request submitted"));
    }
}