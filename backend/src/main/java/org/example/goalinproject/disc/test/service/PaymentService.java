package org.example.goalinproject.disc.test.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;

public interface PaymentService {
    PaymentTransactionResponse createDiscPaymentUrl(Long userId, Long resultId, String clientIp);
    PaymentTransactionResponse handleDiscPaymentCallback(HttpServletRequest request);
    VnPayIpnResponse processDiscIpn(HttpServletRequest request);
}
