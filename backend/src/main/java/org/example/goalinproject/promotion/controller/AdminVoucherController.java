package org.example.goalinproject.promotion.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.Voucher;
import org.example.goalinproject.promotion.dto.request.AdminValidateVoucherRequest;
import org.example.goalinproject.promotion.dto.request.ManualIssuanceRequest;
import org.example.goalinproject.promotion.enums.VoucherStatus;
import org.example.goalinproject.promotion.service.VoucherService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/vouchers")
@RequiredArgsConstructor
// @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')") // Uncomment nếu dùng Security
public class AdminVoucherController {

    private final VoucherService voucherService;

    // API-180: Tạo mới
    @PostMapping
    public ResponseEntity<?> create(@RequestBody Voucher voucher) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(201)
                .message("Tạo voucher thành công")
                .result(voucherService.createVoucher(voucher))
                .build());
    }

    // API-181: Danh sách & Tìm kiếm
    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) VoucherStatus status
    ) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .result(voucherService.getVouchers(keyword, status, page, limit))
                .build());
    }

    // API-182: Chi tiết
    @GetMapping("/{id}")
    public ResponseEntity<?> detail(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .result(voucherService.getVoucherDetail(id))
                .build());
    }

    // API-183: Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Voucher voucher) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .message("Cập nhật voucher thành công")
                .result(voucherService.updateVoucher(id, voucher))
                .build());
    }

    // API-184: Kích hoạt nhanh
    @PostMapping("/{id}/activate")
    public ResponseEntity<?> activate(@PathVariable Long id) {
        voucherService.changeStatus(id, VoucherStatus.ACTIVE);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã kích hoạt voucher").build());
    }

    // API-185: Tạm dừng
    @PostMapping("/{id}/pause")
    public ResponseEntity<?> pause(@PathVariable Long id) {
        voucherService.changeStatus(id, VoucherStatus.PAUSED);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã tạm dừng voucher").build());
    }

    // API-186: Khóa vĩnh viễn (Soft Delete)
    @PostMapping("/{id}/disable")
    public ResponseEntity<?> disable(@PathVariable Long id) {
        voucherService.deleteVoucher(id);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Đã khóa voucher").build());
    }
    @GetMapping("/{id}/usages")
    public ResponseEntity<?> getUsages(@PathVariable Long id,
                                       @RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .result(voucherService.getVoucherUsages(id, page, limit)).build());
    }

    // API-188: Thống kê
    @GetMapping("/{id}/stats")
    public ResponseEntity<?> getStats(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(200)
                .result(voucherService.getVoucherStats(id)).build());
    }

    // API-190: Cấp thủ công
    @PostMapping("/voucher-issuances/manual")
    public ResponseEntity<?> manualIssue(@RequestBody ManualIssuanceRequest req) {
        voucherService.manualIssueVoucher(req);
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Cấp voucher thành công").build());
    }

    // API-193: Admin Validate (Dùng chung service với user nhưng bỏ qua check user nếu cần)
    @PostMapping("/validate")
    public ResponseEntity<?> adminValidate(@RequestBody AdminValidateVoucherRequest req) {
        // Gọi lại service validate nhưng logic lỏng hơn hoặc giả lập user
        return ResponseEntity.ok(ApiResponse.builder().code(200).message("Valid").build());
    }
}