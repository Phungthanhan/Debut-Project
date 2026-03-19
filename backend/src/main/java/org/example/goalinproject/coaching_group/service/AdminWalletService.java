package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import java.util.List;

public interface AdminWalletService {
    List<AdminWithdrawalResponse> getWithdrawalRequests(String status);

    Boolean approveWithdrawal(Long withdrawId, ApproveWithdrawalRequest request);

    Boolean rejectWithdrawal(Long withdrawId, RejectWithdrawalRequest request);
}
