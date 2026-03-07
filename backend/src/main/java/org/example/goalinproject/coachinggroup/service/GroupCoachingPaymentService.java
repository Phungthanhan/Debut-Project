package org.example.goalinproject.coachinggroup.service;

import jakarta.servlet.http.HttpServletRequest;
import org.example.goalinproject.coachinggroup.dto.request.CreateDepositRequest;
import org.example.goalinproject.coachinggroup.dto.request.CreateFinalizeRequest;

public interface GroupCoachingPaymentService {
    String createDepositUrl(Long userId, CreateDepositRequest request, String clientIp);

    // 2. Xử lý Callback khi user thanh toán xong (Redirect về FE)
    // Sẽ trả về URL FE kèm params kết quả
    String handleDepositCallback(HttpServletRequest request);

    String createFinalizeUrl(Long userId, CreateFinalizeRequest request, String clientIp);
}
