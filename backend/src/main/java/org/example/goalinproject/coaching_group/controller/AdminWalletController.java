package org.example.goalinproject.coaching_group.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.coaching_group.dto.request.ApproveWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.request.RejectWithdrawalRequest;
import org.example.goalinproject.coaching_group.dto.response.AdminUserWalletViewResponse;
import org.example.goalinproject.coaching_group.dto.response.AdminWithdrawalResponse;
import org.example.goalinproject.coaching_group.service.AdminWalletService;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.constant.CoachingGroupPermissions; // Import permission đã tạo ở phần 4
import org.example.goalinproject.common.media.service.FileStorageService;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.entity.AdminWalletLog;
import org.example.goalinproject.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/admin/wallet")
@RequiredArgsConstructor
public class AdminWalletController {

    private final AdminWalletService adminWalletService;
    private final FileStorageService fileStorageService;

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
    // API 1: Dành cho Kế toán viên (Maker) - Đề xuất lên Sếp hoặc Duyệt lệnh < 5M
    @PutMapping("/withdrawals/{withdraw_id}/approve")
    @PreAuthorize("hasAuthority('FINANCE_APPROVE')") // 🔥 Áp dụng quyền chuyên biệt
    public ApiResponse<Boolean> approveWithdrawal(
            @PathVariable("withdraw_id") Long withdrawId,
            @RequestBody ApproveWithdrawalRequest request,
            @CurrentUser User currentAdmin) {

        Boolean result = adminWalletService.approveWithdrawal(withdrawId, request, currentAdmin);
        return ApiResponse.<Boolean>builder().code(1000).result(result).build();
    }

    @PutMapping("/withdrawals/{withdraw_id}/manager-approve")
    @PreAuthorize("hasAuthority('FINANCE_APPROVE')") // 🔥 Áp dụng quyền chuyên biệt
    public ApiResponse<Boolean> approveByManager(
            @PathVariable("withdraw_id") Long withdrawId,
            @RequestBody ApproveWithdrawalRequest request,
            @CurrentUser User currentManager) {

        Boolean result = adminWalletService.approveByManager(withdrawId, request, currentManager);
        return ApiResponse.<Boolean>builder().code(1000).result(result).build();
    }

    // API 6.6: Kế toán từ chối yêu cầu rút tiền
    @PutMapping("/withdrawals/{withdraw_id}/reject")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_MANAGE + "')")
    public ApiResponse<Boolean> rejectWithdrawal(
            @PathVariable("withdraw_id") Long withdrawId,
            @RequestBody RejectWithdrawalRequest request,
            @CurrentUser User user) {

        Boolean result = adminWalletService.rejectWithdrawal(withdrawId, request, user);

        return ApiResponse.<Boolean>builder()
                .code(1000)
                .message("Đã từ chối")
                .result(result)
                .build();
    }

    // API 6.7: Admin soi lịch sử ví của một User cụ thể
    @GetMapping("/users/{userId}/history")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_VIEW + "')")
    public ApiResponse<AdminUserWalletViewResponse> getUserWalletHistory(@PathVariable Long userId) {

        AdminUserWalletViewResponse response = adminWalletService.getUserWalletView(userId);

        return ApiResponse.<AdminUserWalletViewResponse>builder()
                .code(1000)
                .message("Success")
                .result(response)
                .build();
    }

    @GetMapping("/withdrawals/export")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_VIEW + "')")
    public ResponseEntity<Resource> exportToExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        if (start.isAfter(end)) {
            return ResponseEntity.badRequest().build(); // Trả về 400 nếu ngày sai
        }
        ByteArrayInputStream in = adminWalletService.exportWithdrawalsToExcel(start, end);
        InputStreamResource file = new InputStreamResource(in);

        String filename = "Withdrawals_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".xlsx";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAuthority('" + CoachingGroupPermissions.COACHING_FINANCE_VIEW + "')")
    public ApiResponse<Page<AdminWalletLog>> getWalletLogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        // Sắp xếp mặc định: Mới nhất lên đầu
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<AdminWalletLog> result = adminWalletService.getWalletLogs(keyword, action, pageable);

        return ApiResponse.<Page<AdminWalletLog>>builder()
                .code(1000)
                .result(result)
                .build();
    }
    @PostMapping(value = "/upload-receipt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAuthority('FINANCE_APPROVE')")
    public ApiResponse<String> uploadReceipt(@RequestParam("file") MultipartFile file) {
        // Đẩy file lên Cloudinary, lưu vào thư mục "goalin/finance_receipts"
        String receiptUrl = fileStorageService.uploadFile(file, "goalin/finance_receipts");

        return ApiResponse.<String>builder()
                .code(1000)
                .message("Tải biên lai lên thành công")
                .result(receiptUrl) // Trả về link HTTPS của Cloudinary
                .build();
    }
}
