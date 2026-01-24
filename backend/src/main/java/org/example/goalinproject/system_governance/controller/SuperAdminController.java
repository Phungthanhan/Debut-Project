package org.example.goalinproject.system_governance.controller;

import lombok.RequiredArgsConstructor;

import org.example.goalinproject.common.exception.AppException;
import org.example.goalinproject.common.response.ApiResponse;
import org.example.goalinproject.system_governance.model.request.*;
import org.example.goalinproject.system_governance.service.SuperAdminService;
import org.example.goalinproject.utils.SecurityUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/super-admin") // Đã khớp với context-path /api/v1
@RequiredArgsConstructor
public class SuperAdminController {

    private final SuperAdminService superAdminService;

    // --- Helper: Bọc kết quả vào ApiResponse để khớp với Frontend ---
    private ResponseEntity<?> success(Object data) {
        return ResponseEntity.ok(ApiResponse.builder()
                .code(1000) // Code chuẩn App
                .message("Thành công")
                .result(data) // Dữ liệu nằm trong result
                .build());
    }

    // --- 1. ROLES & PERMISSIONS ---
    @GetMapping("/roles")
    public ResponseEntity<?> getAllRoles() {
        return success(superAdminService.getAllRoles());
    }

    @GetMapping("/roles/{id}/permissions")
    public ResponseEntity<?> getRolePermissions(@PathVariable Long id) {
        return success(superAdminService.getPermissionsByRole(id));
    }

    @PatchMapping("/roles/{id}/permissions")
    public ResponseEntity<?> updateRolePermissions(
            @PathVariable Long id,
            @RequestBody UpdateRolePermissionRequest request) {
        return success(superAdminService.updateRolePermissions(id, request));
    }

    @GetMapping("/users/{id}/permissions")
    public ResponseEntity<?> getUserPermissions(@PathVariable Long id) {
        return success(superAdminService.getUserEffectivePermissions(id));
    }

    // --- 2. ADMIN USERS ---
    @GetMapping("/admins")
    public ResponseEntity<?> getAdmins(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String search
    ) {
        // --- 🔍 DEBUG LOG ---
        System.out.println(">>> [DEBUG Controller] getAdmins Called");
        System.out.println("   + Page: " + page);
        System.out.println("   + Limit: " + limit);
        System.out.println("   + Search Raw: '" + search + "'");
        System.out.println("   + Search Type: " + (search == null ? "NULL" : search.getClass().getSimpleName()));
        // --------------------

        return success(superAdminService.getAdmins(search, page, limit));
    }

    @PostMapping("/admin-invitations")
    public ResponseEntity<?> inviteAdmin(@RequestBody InviteAdminRequest request) {
        return success(superAdminService.inviteAdmin(request));
    }

    @DeleteMapping("/admins/{userId}")
    public ResponseEntity<?> revokeAdmin(@PathVariable Long userId) {
        superAdminService.revokeAdmin(userId);
        return success("Đã thu hồi quyền admin thành công");
    }

    // --- 3. SYSTEM CONFIG ---
    @GetMapping("/feature-flags")
    public ResponseEntity<?> getFeatureFlags(@RequestParam(required = false) String environment) {
        return success(superAdminService.getFeatureFlags(environment));
    }


    @GetMapping("/system-rules")
    public ResponseEntity<?> getSystemRules(@RequestParam(required = false) String group) {
        return success(superAdminService.getSystemRules(group));
    }

    @PatchMapping("/system-rules/{ruleKey}")
    public ResponseEntity<?> updateSystemRule(
            @PathVariable String ruleKey,
            @RequestBody UpdateSystemRuleRequest request) {
        return success(superAdminService.updateSystemRule(ruleKey, request));
    }

    // --- 4. REFERRAL & CAMPAIGNS ---
    @GetMapping("/referral-codes")
    public ResponseEntity<?> getReferralCodes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String search,
            @RequestParam(name = "is_active", required = false) Boolean isActive
    ) {
        return success(superAdminService.getReferralCodes(search, isActive, page, limit));
    }

    @PatchMapping("/referral-codes/{id}/toggle")
    public ResponseEntity<?> toggleReferralCode(@PathVariable Long id) {
        return success(superAdminService.toggleReferralCode(id));
    }

    @GetMapping("/referral-campaigns")
    public ResponseEntity<?> getCampaigns(
            @RequestParam(name = "is_active", required = false) Boolean isActive,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return success(superAdminService.getCampaigns(isActive, page, limit));
    }

    @PostMapping("/referral-campaigns")
    public ResponseEntity<?> createCampaign(@RequestBody CampaignRequest request) {
        return success(superAdminService.createCampaign(request));
    }

    @PatchMapping("/referral-campaigns/{id}")
    public ResponseEntity<?> updateCampaign(
            @PathVariable Long id,
            @RequestBody CampaignRequest request
    ) {
        return success(superAdminService.updateCampaign(id, request));
    }

    @GetMapping("/referral-reward-rules")
    public ResponseEntity<?> getRewardRules(@RequestParam(name = "campaign_id", required = false) Long campaignId) {
        return success(superAdminService.getRewardRules(campaignId));
    }

    @PatchMapping("/referral-reward-rules/{id}")
    public ResponseEntity<?> updateRewardRule(
            @PathVariable Long id,
            @RequestBody RewardRuleRequest request
    ) {
        return success(superAdminService.updateRewardRule(id, request));
    }

    // --- 5. AUDIT LOGS & REPORTS ---
    // ... (Các đoạn code khác giữ nguyên)

    // ... (Các đoạn code khác giữ nguyên)

    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit,

            // 🔥 QUAN TRỌNG: Thêm 'required = false' cho tất cả tham số lọc bên dưới
            // Nếu không có 'required = false', Spring sẽ báo lỗi 400 khi Frontend không gửi dữ liệu này lên
            @RequestParam(required = false) String search,
            @RequestParam(name = "action", required = false) String actionType,
            @RequestParam(name = "from_date", required = false) String fromDate,
            @RequestParam(name = "to_date", required = false) String toDate
    ) {
        // Gọi Service (Lưu ý: Service phải nhận tham số String cho ngày tháng để tự parse)
        return success(superAdminService.getAuditLogs(search, actionType, fromDate, toDate, page, limit));
    }

    // File: src/main/java/.../core/superadmin/controller/SuperAdminController.java

    // ...

    // 🔥 THÊM API MỚI: Lấy danh sách Action cho Dropdown
    @GetMapping("/audit-logs/actions")
    public ResponseEntity<?> getAuditLogActions() {
        // Bạn có thể gọi trực tiếp auditLogService hoặc thông qua superAdminService tùy cấu trúc
        // Ở đây giả sử bạn đã thêm hàm getAuditActions vào SuperAdminService
        return success(superAdminService.getAuditActions());
    }

    // Lưu ý: Nhớ thêm hàm getAuditActions vào SuperAdminService gọi sang AuditLogService nhé!

    @GetMapping("/referral/revenue-summary")
    public ResponseEntity<?> getReferralRevenueSummary(
            // 🔥 QUAN TRỌNG: Thêm 'required = false' để tránh lỗi 400
            @RequestParam(name = "from_date", required = false) String fromDate,
            @RequestParam(name = "to_date", required = false) String toDate,
            @RequestParam(name = "group_by", defaultValue = "campaign") String groupBy
    ) {
        return success(superAdminService.getReferralRevenueSummary(fromDate, toDate, groupBy));
    }

    @GetMapping("/referral/conversion-rate")
    public ResponseEntity<?> getConversionRate(
            // 🔥 QUAN TRỌNG: Cũng thêm 'required = false' ở đây luôn
            @RequestParam(name = "from_date", required = false) String fromDate,
            @RequestParam(name = "to_date", required = false) String toDate
    ) {
        return success(superAdminService.getConversionRate(fromDate, toDate));
    }

    @GetMapping("/referral/top-referrers")
    public ResponseEntity<?> getTopReferrers(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "THIS_MONTH") String period
    ) {
        return success(superAdminService.getTopReferrers(limit, period));
    }

    // --- SA-021: Xóa Chiến dịch (MỚI THÊM) ---
    @DeleteMapping("/referral-campaigns/{id}")
    public ResponseEntity<?> deleteCampaign(@PathVariable Long id) {
        return success(superAdminService.deleteCampaign(id));
    }

    // --- 3. SYSTEM CONFIG & FEATURE FLAGS ---
    // 🔥 API 1: Yêu cầu gửi OTP (Mới)
    @PostMapping("/feature-flags/request-otp")
    public ResponseEntity<?> requestOtpForToggle() {
        String currentUserEmail = SecurityUtil.getCurrentUserEmail();

        System.out.println("DEBUG: Request OTP for user: " + currentUserEmail);

        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.builder()
                            .code(401)
                            .message("Phiên đăng nhập hết hạn hoặc không hợp lệ.")
                            .build());
        }

        superAdminService.sendOtpToEmail(currentUserEmail);
        return success("Mã OTP đã được gửi đến email: " + currentUserEmail);
    }

    @PatchMapping("/feature-flags/{key}")
    public ResponseEntity<?> toggleFeatureFlag(
            @PathVariable String key,
            @RequestBody ToggleFeatureRequest request
    ) {
        System.out.println("DEBUG: Key=" + key + ", Enabled=" + request.getIsEnabled() + ", OTP=" + request.getOtp());

        // 1. Check dữ liệu đầu vào
        if (request.getIsEnabled() == null) {
            return ResponseEntity.badRequest().body(ApiResponse.builder().code(400).message("Lỗi: isEnabled bị null (Kiểm tra lại @JsonProperty)").build());
        }

        String currentUserEmail = SecurityUtil.getCurrentUserEmail();
        if (currentUserEmail == null) throw new RuntimeException("User not found");

        try {
            // 2. Gọi Service
            superAdminService.toggleFeatureFlag(key, request.getIsEnabled(), request.getOtp(), currentUserEmail);
            return success("Cập nhật thành công!");
        } catch (AppException e) {
            // Lỗi do Logic (OTP sai, hết hạn...)
            e.printStackTrace(); // In lỗi ra console để xem
            return ResponseEntity.badRequest().body(ApiResponse.builder().code(400).message(e.getMessage()).build());
        } catch (Exception e) {
            // Lỗi hệ thống khác
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(ApiResponse.builder().code(500).message(e.getMessage()).build());
        }
    }
}