package org.example.goalinproject.enrollment.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.request.PayCoachingRequest;
import org.example.goalinproject.class_service_management.service.ClassLifecycleService;
import org.example.goalinproject.class_service_management.service.CoachingService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.dto.request.BookingRequest;
import org.example.goalinproject.enrollment.dto.request.ConsultationRequestModel;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/enrollment")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final ClassLifecycleService classService;
    private final CoachingService coachingService;
    // API-032: Lấy danh sách gói (Public - Không cần User)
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

    // API-036: Booking Class -> Trả về Link VNPAY (Cần User)
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(
            @RequestBody BookingRequest request,
            @CurrentUser User currentUser, // 🔥 Inject User từ Token
            HttpServletRequest httpServletRequest
    ) {
        String clientIp = getClientIp(httpServletRequest);
        return ResponseEntity.ok(ApiResponse.builder()
                .code(201)
                .message("Booking Initialized")
                .result(enrollmentService.createBooking(request, currentUser, clientIp)) // 🔥 Truyền User xuống
                .build());
    }

    // API Callback từ VNPAY (Server to Server - Public)
    @GetMapping("/vnpay-return")
    public ResponseEntity<?> vnPayReturn(HttpServletRequest request) {
        String txnRef = request.getParameter("vnp_TxnRef");

        if (txnRef != null && txnRef.startsWith("COACHING_")) {
            coachingService.verifyPaymentReturn(request);
        } else {
            enrollmentService.handlePaymentCallback(request);
        }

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

    // API-034: Danh sách lớp (Public)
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

    // API-035: Chi tiết lớp (Public)
    @GetMapping("/classes/{classId}")
    public ResponseEntity<?> getClassDetail(@PathVariable Long classId) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getClassDetail(classId)));
    }

    // API-038: Hủy Booking (Cần User)
    @DeleteMapping("/class-bookings/{bookingId}")
    public ResponseEntity<?> cancelBooking(
            @PathVariable Long bookingId,
            @RequestBody(required = false) Map<String, String> body,
            @CurrentUser User currentUser // 🔥 Inject User
    ) {
        String reason = body != null ? body.get("reason") : "";
        enrollmentService.cancelBooking(bookingId, reason, currentUser); // 🔥 Truyền User
        return ResponseEntity.ok(ApiResponse.success("Cancelled successfully"));
    }

    // API-042: Lớp học của tôi (Cần User)
    @GetMapping("/my/classes")
    public ResponseEntity<?> getMyClasses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String status,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                enrollmentService.getMyClasses(page, limit, status, currentUser)
        ));
    }

    // API-043: Lấy link vào học (Cần User)
    @GetMapping("/classes/{classId}/join-info")
    public ResponseEntity<?> getJoinInfo(
            @PathVariable Long classId,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.success(enrollmentService.getJoinInfo(classId, currentUser)));
    }

    // API-044: Gửi yêu cầu tư vấn (User Optional - Nếu login thì lấy, không thì thôi)
    @PostMapping("/consultation-requests")
    public ResponseEntity<?> createConsultation(
            @RequestBody ConsultationRequestModel req,
            @CurrentUser User currentUser
    ) {
        enrollmentService.createConsultationRequest(req, currentUser);
        return ResponseEntity.ok(ApiResponse.created("Request submitted"));
    }

    // API MỚI: Dành riêng cho trang chi tiết Workshop
    @GetMapping("/workshops/{packageId}/detail")
    public ResponseEntity<?> getWorkshopEnrollmentDetail(@PathVariable Long packageId) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Success")
                .result(enrollmentService.getWorkshopDetailForEnrollment(packageId))
                .build());
    }

    // API MỚI: Đăng ký tham gia lớp học trực tiếp (Dành cho Workshop Miễn phí)
    @PostMapping("/classes/{classId}/register")
    public ResponseEntity<?> registerFreeClass(
            @PathVariable Long classId,
            @CurrentUser User currentUser
    ) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Đăng ký thành công")
                .result(enrollmentService.registerFreeClass(classId, currentUser))
                .build());
    }
    // ==========================================
    // 2.1 XỬ LÝ QUYẾT ĐỊNH CỦA HỌC VIÊN KHI LỚP BỊ HỦY/XÓA
    // ==========================================

    @PostMapping("/participations/{participationId}/resolve-refund")
    @PreAuthorize("isAuthenticated()") // Hoặc quyền khác phù hợp
    public ResponseEntity<ApiResponse> resolveRefund(@PathVariable Long participationId) {

        classService.resolveWithRefund(participationId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Đã thực hiện hoàn tiền vào ví thành công")
                .build());
    }

    @PostMapping("/participations/{participationId}/resolve-transfer")
    @PreAuthorize("isAuthenticated()") // Hoặc quyền khác phù hợp
    public ResponseEntity<ApiResponse> resolveTransfer(
            @PathVariable Long participationId,
            @RequestParam Long newClassId) {

        classService.resolveWithTransfer(participationId, newClassId);

        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000)
                .message("Đã chuyển học viên sang lớp mới thành công")
                .build());
    }
    // API Lấy danh sách lớp có thể đổi lịch (Cùng Package, chưa bắt đầu, còn chỗ)
    @GetMapping("/participations/{participationId}/available-classes-for-reschedule")
    public ResponseEntity<?> getAvailableClassesForReschedule(
            @PathVariable Long participationId,
            @CurrentUser User currentUser) {
        return ResponseEntity.ok(ApiResponse.success(
                enrollmentService.getAvailableClassesForReschedule(participationId, currentUser)
        ));
    }

    // API Thực hiện đổi lịch
    @PostMapping("/participations/{participationId}/reschedule")
    public ResponseEntity<?> rescheduleClass(
            @PathVariable Long participationId,
            @RequestParam Long newClassId,
            @CurrentUser User currentUser) {
        enrollmentService.rescheduleClass(participationId, newClassId, currentUser);
        return ResponseEntity.ok(ApiResponse.success("Đổi lịch học thành công!"));
    }
}