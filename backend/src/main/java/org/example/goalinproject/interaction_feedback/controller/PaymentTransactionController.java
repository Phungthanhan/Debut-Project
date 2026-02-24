package org.example.goalinproject.interaction_feedback.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.PaymentTransaction;
import org.example.goalinproject.interaction_feedback.service.PaymentTransactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class PaymentTransactionController {
    private final PaymentTransactionService transactionService;

    @GetMapping("/me")
    public ApiResponse<List<PaymentTransaction>> getMyTransactions() {
        return ApiResponse.<List<PaymentTransaction>>builder()
                .result(transactionService.getMyTransactions())
                .build();
    }
}
