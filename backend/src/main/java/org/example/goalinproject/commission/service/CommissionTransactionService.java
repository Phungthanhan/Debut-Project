package org.example.goalinproject.commission.service;

import org.example.goalinproject.commission.dto.response.AdminTransactionResponse;
import org.example.goalinproject.commission.dto.response.CommissionHistoryResponse;
import org.example.goalinproject.common.response.PagedResponse;

import java.util.List;

public interface CommissionTransactionService {
    List<CommissionHistoryResponse> getMyCommissions(Long userId);
    PagedResponse<AdminTransactionResponse> getAllTransactionsForAdmin(int page, int size);
    void settleTransaction(Long transactionId, Long adminId);
}