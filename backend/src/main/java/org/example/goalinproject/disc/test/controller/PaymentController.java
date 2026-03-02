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

    // --- [MỚI] API 1: Kiểm tra Voucher & Tính giá (Preview) ---
    // Frontend gọi cái này khi bấm nút "Áp dụng"
    @PostMapping("/check-voucher")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> checkVoucher(
            @RequestBody CreatePaymentRequest request,
            @CurrentUser User user) {

        // Gọi Service tính toán (Không tạo transaction, chỉ tính xem giá bao nhiêu)
        PriceCalculationResponse response = paymentService.previewPrice(
                user.getId(),
                request.getDiscAttemptId(),
                request.getVoucherCode()
        );

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    // --- [SỬA] API 2: Tạo URL Thanh toán (Chốt đơn) ---
    // Frontend gọi cái này khi bấm "Thanh toán ngay"
    @PostMapping("/create-url")
    public ResponseEntity<ApiResponse<String>> createUrl(
            @RequestBody CreatePaymentRequest requestPayload, // [SỬA] Dùng @RequestBody thay vì @RequestParam
            @CurrentUser User user,
            HttpServletRequest request) {

        // Lấy IP client (Quan trọng cho VNPAY)
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }

        // Gọi Service: Tính lại giá lần cuối -> Tạo Transaction -> Trả về URL
        String paymentUrl = paymentService.createDiscPaymentUrl(
                user.getId(),
                requestPayload, // Truyền cả object chứa voucherCode vào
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

    // Trong PaymentController.java

    // API dành riêng cho VNPAY gọi (Không cần Token, Public API)
    @GetMapping("/vnpay-ipn")
    public VnPayIpnResponse vnpayIpn(HttpServletRequest request) {
        return paymentService.processDiscIpn(request);
    }

    // --- [MỚI] API 5: Lấy thông tin thanh toán cơ bản (Giá gốc, tên gói) ---
    // Frontend gọi khi vừa vào trang thanh toán
    @GetMapping("/info/{attemptId}")
    public ResponseEntity<ApiResponse<PriceCalculationResponse>> getPaymentInfo(
            @PathVariable Long attemptId,
            @CurrentUser User user) {

        // Gọi hàm preview nhưng không truyền voucher code -> Trả về giá gốc
        PriceCalculationResponse response = paymentService.previewPrice(
                user.getId(),
                attemptId,
                null
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}