package org.example.goalinproject.coaching_group.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.response.CoachingPaymentResponse;
import org.example.goalinproject.coaching_group.service.CoachingPaymentService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/coaching-payment")
@RequiredArgsConstructor
public class CoachingPaymentController {

    private final CoachingPaymentService coachingPaymentService;

    // Trình duyệt redirect về sau khi thanh toán xong
    @GetMapping("/vnpay-return")
    public ResponseEntity<ApiResponse<CoachingPaymentResponse>> handleCallback(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                coachingPaymentService.handlePaymentCallback(request)
        ));
    }

    // VNPAY Server gọi ngầm (Public API)
    @GetMapping("/vnpay-ipn")
    public VnPayIpnResponse handleIpn(HttpServletRequest request) {
        return coachingPaymentService.processIpn(request);
    }
}
