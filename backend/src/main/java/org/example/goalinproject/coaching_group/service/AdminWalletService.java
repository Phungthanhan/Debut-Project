package org.example.goalinproject.coaching_group.service;

import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.response.AdminUserWalletViewResponse;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import org.example.goalinproject.entity.AdminWalletLog;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.List;

public interface AdminWalletService {
    List<AdminWithdrawalResponse> getWithdrawalRequests(String status);

    Boolean approveWithdrawal(Long withdrawId, ApproveWithdrawalRequest request, User currentAdmin);

    Boolean rejectWithdrawal(Long withdrawId, RejectWithdrawalRequest request, User currentAdmin);
    AdminUserWalletViewResponse getUserWalletView(Long userId);
    ByteArrayInputStream exportWithdrawalsToExcel(LocalDateTime start, LocalDateTime end);
    List<AdminWalletLog> getAllWalletLogs();
    // Thêm tham số phân trang và lọc
    Page<AdminWalletLog> getWalletLogs(String adminName, String action, Pageable pageable);
    Boolean approveByManager(Long withdrawId, ApproveWithdrawalRequest request, User manager);
}
