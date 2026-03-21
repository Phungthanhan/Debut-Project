package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import org.example.goalinproject.coaching_group.service.AdminWalletService;
import org.example.goalinproject.common.constant.CoachingGroupPermissions; // Import permission đã tạo ở phần 4
import org.example.goalinproject.common.response.ApiResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/wallet")
@RequiredArgsConstructor
public class AdminWalletController {

    private final AdminWalletService adminWalletService;

    // API 6.4: Kế toán/Admin xem danh sách yêu cầu rút tiền
    @GetMapping("/withdrawals")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_VIEW + "')")
    public ApiResponse<List<AdminWithdrawalResponse>> getWithdrawalRequests(
            @RequestParam(required = false) String status) {

        List<AdminWithdrawalResponse> response = adminWalletService.getWithdrawalRequests(status);

        return ApiResponse.<List<AdminWithdrawalResponse>>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    // API 6.5: Kế toán duyệt yêu cầu rút tiền (Đã CK thành công)
    @PutMapping("/withdrawals/{withdraw_id}/approve")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_MANAGE + "')")
    public ApiResponse<Boolean> approveWithdrawal(
            @PathVariable("withdraw_id") Long withdrawId,
            @RequestBody ApproveWithdrawalRequest request) {

        Boolean result = adminWalletService.approveWithdrawal(withdrawId, request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã duyệt và ghi nhận giao dịch thành công")
                .result(result)
                .build();
    }

    // API 6.6: Kế toán từ chối yêu cầu rút tiền
    @PutMapping("/withdrawals/{withdraw_id}/reject")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_MANAGE + "')")
    public ApiResponse<Boolean> rejectWithdrawal(
            @PathVariable("withdraw_id") Long withdrawId,
            @RequestBody RejectWithdrawalRequest request) {

        Boolean result = adminWalletService.rejectWithdrawal(withdrawId, request);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã từ chối")
                .result(result)
                .build();
    }
}
