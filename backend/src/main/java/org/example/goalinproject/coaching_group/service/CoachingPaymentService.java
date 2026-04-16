package org.example.goalinproject.coaching_group.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.coaching_group.dto.request.OrderRequest;
import org.example.goalinproject.coaching_group.dto.response.CoachingPaymentResponse;
import org.example.goalinproject.coaching_group.dto.response.OrderResponse;
import org.example.goalinproject.enrollment.dto.response.VnPayIpnResponse;

public interface CoachingPaymentService {
    // 2. Xử lý Callback (User redirect)
    CoachingPaymentResponse handlePaymentCallback(HttpServletRequest request);

    // 3. Xử lý IPN (Server-to-Server)
    VnPayIpnResponse processIpn(HttpServletRequest request);
}
