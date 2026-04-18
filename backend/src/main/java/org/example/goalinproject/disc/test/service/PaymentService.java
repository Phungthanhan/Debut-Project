package org.example.goalinproject.disc.test.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.disc.test.dto.request.CreatePaymentRequest;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.dto.response.PriceCalculationResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;

public interface PaymentService {

    // [MỚI] Tính toán giá tiền (Xem trước khi áp dụng voucher)
    PriceCalculationResponse previewPrice(Long userId, Long attemptId, String voucherCode);

    // [SỬA] Tạo URL thanh toán (Nhận Request Object chứa voucherCode)
    // Trả về String (URL) thay vì Object phức tạp để Controller redirect nhanh
    String createDiscPaymentUrl(Long userId, CreatePaymentRequest request, String clientIp);

    // Xử lý khi user quay lại từ VNPAY
    PaymentTransactionResponse handleDiscPaymentCallback(HttpServletRequest request);

    // Xử lý IPN (Server gọi Server)
    VnPayIpnResponse processDiscIpn(HttpServletRequest request);

    String processWalletPayment(Long userId, CreatePaymentRequest request);
}