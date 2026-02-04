package org.example.goalinproject.disc.test.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.disc.test.dto.response.PaymentStatusResponse;
import org.example.goalinproject.disc.test.dto.response.PaymentTransactionResponse;
import org.example.goalinproject.disc.test.service.impl.PaymentServiceImpl;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/disc/results")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentServiceImpl paymentService;

    // API 19: Giả lập mua hàng
    @PostMapping("/{resultId}/purchase")
    public ApiResponse<PaymentTransactionResponse> createPurchase(
            @PathVariable Long resultId,
            @CurrentUser User user
    ) {
        var result = paymentService.createMockPurchase(user.getId(), resultId);
        return ApiResponse.<PaymentTransactionResponse>builder().result(result).build();
    }

    // API 20: Polling trạng thái (Client gọi mỗi 3 giây)
    @GetMapping("/{resultId}/payment-status")
    public ApiResponse<PaymentStatusResponse> checkStatus(
            @PathVariable Long resultId,
            @CurrentUser User user
    ) {
        var result = paymentService.checkPaymentStatus(user.getId(), resultId);
        return ApiResponse.<PaymentStatusResponse>builder().result(result).build();
    }
}
