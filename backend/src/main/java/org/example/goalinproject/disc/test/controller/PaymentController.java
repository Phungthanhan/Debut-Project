package org.example.goalinproject.disc.test.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.service.impl.PaymentServiceImpl;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;
import org.example.goalinproject.entity.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/disc/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentServiceImpl paymentService;

    @PostMapping("/create-url")
    public ResponseEntity<?> createUrl(@RequestParam Long resultId,
                                       @CurrentUser User user,
                                       HttpServletRequest request) {
        // Lấy IP client
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null) ip = request.getRemoteAddr();

        return ResponseEntity.ok(ApiResponse.success(
                paymentService.createDiscPaymentUrl(user.getId(), resultId, ip)
        ));
    }

    @GetMapping("/vnpay-return")
    public ResponseEntity<?> callback(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.handleDiscPaymentCallback(request)
        ));
    }

    // Trong PaymentController.java

    // API dành riêng cho VNPAY gọi (Không cần Token, Public API)
    @GetMapping("/vnpay-ipn")
    public VnPayIpnResponse vnpayIpn(HttpServletRequest request) {
        return paymentService.processDiscIpn(request);
    }
}