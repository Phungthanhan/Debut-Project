package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.constant.PromotionPermissions; // Import Constant
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.dto.request.AdminValidateVoucherRequest;
import org.example.goalinproject.promotion.dto.request.ManualIssuanceRequest;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.VoucherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/vouchers")
@RequiredArgsConstructor
public class AdminVoucherController {

    private final VoucherService voucherService;

    // Tạo mới -> Cần quyền CREATE
    @PostMapping
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_CREATE + "')")
    public ResponseEntity<?> create(@RequestBody Voucher voucher) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(201).message("Tạo voucher thành công")
                .result(voucherService.createVoucher(voucher)).build());
    }

    // Danh sách -> Cần quyền VIEW
    @GetMapping
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_VIEW + "')")
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VoucherStatus status
    ) {
        return ResponseEntity.ok(ApiResponse.builder().code(200)
                .result(voucherService.getVouchers(keyword, status, page, limit)).build());
    }

    // Chi tiết -> Cần quyền VIEW
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_VIEW + "')")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().code(200)
                .result(voucherService.getVoucherDetail(id)).build());
    }

    // Cập nhật -> Cần quyền UPDATE
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_UPDATE + "')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Voucher voucher) {
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Cập nhật voucher thành công")
                .result(voucherService.updateVoucher(id, voucher)).build());
    }

    // Kích hoạt -> Cần quyền UPDATE
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_UPDATE + "')")
    public ResponseEntity<?> activate(@PathVariable Long id) {
        voucherService.changeStatus(id, VoucherStatus.ACTIVE);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã kích hoạt voucher").build());
    }

    // Tạm dừng -> Cần quyền UPDATE
    @PostMapping("/{id}/pause")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_UPDATE + "')")
    public ResponseEntity<?> pause(@PathVariable Long id) {
        voucherService.changeStatus(id, VoucherStatus.PAUSED);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã tạm dừng voucher").build());
    }

    // Khóa/Xóa -> Cần quyền DELETE
    @PostMapping("/{id}/disable")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_DELETE + "')")
    public ResponseEntity<?> disable(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã khóa voucher").build());
    }

    @GetMapping("/{id}/usages")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_VIEW + "')")
    public ResponseEntity<?> getUsages(@PathVariable Long id, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.builder().code(200).result(voucherService.getVoucherUsages(id, page, limit)).build());
    }

    @GetMapping("/{id}/stats")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_VIEW + "')")
    public ResponseEntity<?> getStats(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder().code(200).result(voucherService.getVoucherStats(id)).build());
    }

    // Cấp thủ công -> Cần quyền ISSUE
    @PostMapping("/voucher-issuances/manual")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_ISSUE + "')")
    public ResponseEntity<?> manualIssue(@RequestBody ManualIssuanceRequest req) {
        voucherService.manualIssueVoucher(req);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Cấp voucher thành công").build());
    }

    @PostMapping("/validate")
    @PreAuthorize("hasAuthority('" + PromotionPermissions.VOUCHER_VIEW + "')")
    public ResponseEntity<?> adminValidate(@RequestBody AdminValidateVoucherRequest req) {
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Valid").build());
    }
}