package org.example.goalinproject.commission.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.commission.dto.response.CommissionHistoryResponse;
import org.example.goalinproject.commission.service.CommissionTransactionService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/commissions")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionTransactionService transactionService;

    // API 4.4: Lịch sử hoa hồng cá nhân
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<List<CommissionHistoryResponse>> getMyCommissions(@CurrentUser User user) {
        return ApiResponse.<List<CommissionHistoryResponse>>builder()
                .code(1000)
                .message("Success")
                .result(transactionService.getMyCommissions(user.getId()))
                .build();
    }
}
