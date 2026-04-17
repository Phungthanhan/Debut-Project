package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.WithdrawRequest;
import org.example.goalinproject.coaching_group.dto.response.WalletBalanceResponse;
import org.example.goalinproject.coaching_group.dto.response.WalletTransactionResponse;
import org.example.goalinproject.coaching_group.dto.response.WithdrawResponse;
import org.example.goalinproject.coaching_group.service.WalletService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    // API 6.1: Xem số dư ví
    @GetMapping("/balance")
    public ApiResponse<WalletBalanceResponse> getBalance(@CurrentUser User currentUser) {

        WalletBalanceResponse response = walletService.getMyBalance(currentUser.getId());

        return ApiResponse.<WalletBalanceResponse>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    @GetMapping("/transactions")
    public ApiResponse<List<WalletTransactionResponse>> getTransactions(@CurrentUser User currentUser) {

        List<WalletTransactionResponse> response = walletService.getTransactionHistory(currentUser.getId());

        return ApiResponse.<List<WalletTransactionResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    @PostMapping("/withdraw")
    public ApiResponse<WithdrawResponse> requestWithdrawal(
            @RequestBody WithdrawRequest request,
            @CurrentUser User currentUser) {

        WithdrawResponse response = walletService.requestWithdrawal(currentUser.getId(), request);

        return ApiResponse.<WithdrawResponse>builder()
                .code(1000)
                .message("Đã gửi yêu cầu rút tiền")
                .result(response)
                .build();
    }

    // 🔥 API MỚI: YÊU CẦU GỬI MÃ OTP
    @PostMapping("/send-otp")
    public ApiResponse<Void> sendWithdrawalOtp(@CurrentUser User currentUser) {
        walletService.sendWithdrawalOtp(currentUser.getId());
        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã gửi mã OTP thành công")
                .build();
    }
    @GetMapping("/withdrawals")
    public ApiResponse<List<Map<String, Object>>> getMyWithdrawals(@CurrentUser User currentUser) {
        List<Map<String, Object>> response = walletService.getMyWithdrawalRequests(currentUser.getId());
        return ApiResponse.<java.util.List<java.util.Map<String, Object>>>builder()
                .code(1000)
                .message("Lấy danh sách lệnh rút tiền thành công")
                .result(response)
                .build();
    }
}
