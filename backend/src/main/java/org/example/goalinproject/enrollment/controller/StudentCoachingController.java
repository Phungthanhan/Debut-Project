package org.example.goalinproject.enrollment.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.class_service_management.dto.response.CoachingResponse;
import org.example.goalinproject.class_service_management.service.CoachingService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.dto.response.MyCoachingResponse;
import org.example.goalinproject.enrollment.service.EnrollmentService;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/enrollment/coaching") // API dành cho phía Enrollment/Student
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentCoachingController {

    private final CoachingService coachingService;
    private final EnrollmentService enrollmentService;

    // API: Lấy danh sách các đơn Coaching chờ thanh toán
    // GET /enrollment/coaching/pending-payments
    @GetMapping("/pending-payments")
    public ApiResponse<List<CoachingResponse>> getMyPendingPayments() {
        return ApiResponse.<List<CoachingResponse>>builder()
                .result(coachingService.getMyPendingPayments())
                .build();
    }

    private String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }

    @PostMapping("/{sessionId}/pay")
    public ResponseEntity<?> payForSession(
            @PathVariable Long sessionId,
            @CurrentUser User currentUser,
            HttpServletRequest request
    ) {
        String clientIp = getClientIp(request); // Hàm helper lấy IP
        return ResponseEntity.ok(ApiResponse.success(
                enrollmentService.createCoachingPayment(sessionId, currentUser, clientIp)
        ));
    }

    @GetMapping("/my-schedule")
    public ApiResponse<List<MyCoachingResponse>> getMyCoachingSchedule(
            @CurrentUser User currentUser
    ) {
        // Truyền Id của User lấy từ JWT Token xuống tầng Service
        List<MyCoachingResponse> schedule = coachingService.getMyCoachingSchedule(currentUser.getId());

        return ApiResponse.<List<MyCoachingResponse>>builder()
                .code(200)
                .message("Lấy lịch Coaching thành công")
                .result(schedule)
                .build();
    }

    // Bạn có thể thêm API thanh toán riêng cho Coaching ở đây nếu cần logic khác biệt
    // Hoặc tái sử dụng API /enrollment/bookings chung (cần update logic bên đó để support Coaching)
}
