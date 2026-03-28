package org.example.goalinproject.commission.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.goalinproject.commission.dto.request.SavePolicyRequest;
import org.example.goalinproject.commission.dto.response.AdminTransactionResponse;
import org.example.goalinproject.commission.dto.response.PolicyResponse;
import org.example.goalinproject.commission.dto.response.SavePolicyResponse;
import org.example.goalinproject.commission.dto.response.TierResponse;
import org.example.goalinproject.commission.service.CommissionConfigService;
import org.example.goalinproject.commission.service.CommissionTransactionService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.AffiliatePermissions;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.common.response.PagedResponse;
import org.example.goalinproject.entity.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/commissions")
@RequiredArgsConstructor
public class CommissionAdminController {

    private final CommissionConfigService configService;
    private final CommissionTransactionService transactionService;

    // API 4.1: Danh sách Chính sách
    @GetMapping("/policies")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.COMMISSION_POLICY_VIEW + "')")
    public ApiResponse<List<PolicyResponse>> getAllPolicies() {
        return ApiResponse.<List<PolicyResponse>>builder()
                .code(1000)
                .message("Success")
                .result(configService.getAllPolicies())
                .build();
    }

    // API 4.2: Tạo/Sửa Chính sách
    @PostMapping("/policies")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.COMMISSION_POLICY_UPDATE + "')")
    public ApiResponse<SavePolicyResponse> savePolicy(@Valid @RequestBody SavePolicyRequest request) {
        return ApiResponse.<SavePolicyResponse>builder()
                .code(1000)
                .message("Success")
                .result(configService.savePolicy(request))
                .build();
    }

    // API 4.3: Cấu hình phần trăm theo Tầng
    @GetMapping("/policies/{id}/tiers")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.COMMISSION_POLICY_VIEW + "')")
    public ApiResponse<List<TierResponse>> getPolicyTiers(@PathVariable("id") Long policyId) {
        return ApiResponse.<List<TierResponse>>builder()
                .code(1000)
                .message("Success")
                .result(configService.getPolicyTiers(policyId))
                .build();
    }

    // =========================================================
    // API 4.5: Sổ cái toàn hệ thống
    // =========================================================
    @GetMapping("/transactions")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.COMMISSION_LEDGER_VIEW + "')")
    public ApiResponse<PagedResponse<AdminTransactionResponse>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        return ApiResponse.<PagedResponse<AdminTransactionResponse>>builder()
                .code(1000)
                .message("Success")
                .result(transactionService.getAllTransactionsForAdmin(page, size))
                .build();
    }

    // =========================================================
    // API 4.6: Duyệt trả tiền vào ví
    // =========================================================
    @PostMapping("/transactions/{id}/settle")
    @PreAuthorize("hasAuthority('" + AffiliatePermissions.COMMISSION_SETTLE + "')") // Cực kỳ quan trọng: Quyền xuất tiền
    public ApiResponse<Void> settleTransaction(
            @PathVariable("id") Long id,
            @CurrentUser User admin) {

        transactionService.settleTransaction(id, admin.getId());

        return ApiResponse.<Void>builder()
                .code(1000)
                .message("Đã cộng tiền vào ví CTV")
                .build();
    }
}
