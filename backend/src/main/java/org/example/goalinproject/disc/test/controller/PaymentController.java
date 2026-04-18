package org.example.goalinproject.disc.test.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.request.CreatePaymentRequest;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.dto.response.PriceCalculationResponse;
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

    @PostMapping("/check-voucher")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> checkVoucher(
            @RequestBody CreatePaymentRequest request,
            @CurrentUser User user) {

        PriceCalculationResponse response = paymentService.previewPrice(
                user.getId(),
                request.getDiscAttemptId(),
                request.getVoucherCode()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/create-url")
    public ResponseEntity<ApiResponse<String>> createUrl(
            @RequestBody CreatePaymentRequest requestPayload,
            @CurrentUser User user,
            HttpServletRequest request) {

        // Lấy IP client và lọc triệt để nhiều IP
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // VNPAY chỉ chấp nhận 1 IP duy nhất
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        String paymentUrl = paymentService.createDiscPaymentUrl(
                user.getId(),
                requestPayload,
                ip
        );

        return ResponseEntity.ok(ApiResponse.success(paymentUrl));
    }

    @GetMapping("/vnpay-return")
    public ResponseEntity<?> callback(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                paymentService.handleDiscPaymentCallback(request)
        ));
    }

    @GetMapping("/vnpay-ipn")
    public VnPayIpnResponse vnpayIpn(HttpServletRequest request) {
        return paymentService.processDiscIpn(request);
    }

    @GetMapping("/info/{attemptId}")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> getPaymentInfo(
            @PathVariable Long attemptId,
            @CurrentUser User user) {

        PriceCalculationResponse response = paymentService.previewPrice(
                user.getId(),
                attemptId,
                null
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/pay-with-wallet")
    public ResponseEntity<ApiResponse<String>> payWithWallet(
            @RequestBody CreatePaymentRequest requestPayload,
            @CurrentUser User user) {

        String resultUrl = paymentService.processWalletPayment(user.getId(), requestPayload);
        return ResponseEntity.ok(ApiResponse.success(resultUrl));
    }
}