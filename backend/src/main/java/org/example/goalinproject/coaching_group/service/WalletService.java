package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.WithdrawRequest;
import org.example.goalinproject.coaching_group.dto.response.WalletBalanceResponse;
import org.example.goalinproject.coaching_group.dto.response.WalletTransactionResponse;
import org.example.goalinproject.coaching_group.dto.response.WithdrawResponse;
import org.example.goalinproject.entity.UserWallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface WalletService {
    WalletBalanceResponse getMyBalance(Long userId);

    // Hàm phụ trợ dùng chung cho các API nạp/rút sau này
    UserWallet getOrCreateWallet(Long userId);

    List<WalletTransactionResponse> getTransactionHistory(Long userId);

    WithdrawResponse requestWithdrawal(Long userId, WithdrawRequest request);

    void sendWithdrawalOtp(Long userId);
    void deductBalance(Long userId, BigDecimal amount, Long referenceId, String note);
    void refundToWallet(Long userId, BigDecimal amount, String note, Long referenceId);
    List<Map<String, Object>> getMyWithdrawalRequests(Long userId);
}
