package org.example.goalinproject.coachinggroup.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coachinggroup.dto.request.CreateDepositRequest;
import org.example.goalinproject.coachinggroup.dto.request.CreateFinalizeRequest;
import org.example.goalinproject.coachinggroup.service.GroupCoachingPaymentService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/group-coaching/payments") // Prefix URL riêng cho phần payment
@RequiredArgsConstructor
public class GroupCoachingPaymentController {

    private final GroupCoachingPaymentService paymentService;

    // 1. Tạo Giao dịch Cọc (Deposit) -> Trả về URL VNPAY
    @PostMapping("/deposit")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> createDepositPayment(
            @CurrentUser User user,
            @RequestBody CreateDepositRequest request,
            HttpServletRequest httpServletRequest) {

        String clientIp = getClientIp(httpServletRequest);
        String paymentUrl = paymentService.createDepositUrl(user.getId(), request, clientIp);

        return ResponseEntity.ok(paymentUrl);
    }

    // 2. Callback từ VNPAY (User thanh toán xong -> VNPAY gọi về đây -> Redirect về FE)
    // Endpoint này KHÔNG cần login (Public) vì VNPAY gọi từ trình duyệt user
    @GetMapping("/callback")
    public void handleVnPayCallback(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Xử lý logic và lấy URL Redirect về Frontend
        String redirectUrl = paymentService.handleDepositCallback(request);

        // Thực hiện Redirect
        response.sendRedirect(redirectUrl);
    }

    // --- Helper Methods ---
    private String getClientIp(HttpServletRequest request) {
        String ipAddress = request.getHeader("X-Forwarded-For");
        if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
        }
        return ipAddress;
    }

    @PostMapping("/finalize")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<String> createFinalizePayment(
            @CurrentUser User user,
            @RequestBody CreateFinalizeRequest request,
            HttpServletRequest httpServletRequest) {

        String clientIp = getClientIp(httpServletRequest);
        String paymentUrl = paymentService.createFinalizeUrl(user.getId(), request, clientIp);

        return ResponseEntity.ok(paymentUrl);
    }
}
