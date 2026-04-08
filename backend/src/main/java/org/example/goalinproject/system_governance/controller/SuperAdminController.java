package org.example.goalinproject.system_governance.controller;

import lombok.RequiredArgsConstructor;
import org.example.goalinproject.common.annotation.CurrentUser;
import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.entity.User;
import org.example.goalinproject.system_governance.dto.request.*;
import org.example.goalinproject.system_governance.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/super-admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminController {

    private final AdminIamService iamService;
    private final SystemSettingService settingService;
    private final ReferralGovernanceService referralService;
    private final AuditLogService auditLogService;

    // --- 1. IAM (ROLES & ADMINS) ---
    @GetMapping("/roles")
    public ResponseEntity<?> getAllRoles() {
        return ResponseEntity.ok(iamService.getAllRoles());
    }

    @GetMapping("/roles/{id}/permissions")
    public ResponseEntity<?> getRolePermissions(@PathVariable Long id) {
        return ResponseEntity.ok(iamService.getPermissionsByRole(id));
    }

    @PatchMapping("/roles/{id}/permissions")
    public ResponseEntity<?> updateRolePermissions(@PathVariable Long id, @RequestBody UpdateRolePermissionRequest req) {
        return ResponseEntity.ok(iamService.updateRolePermissions(id, req));
    }

    @GetMapping("/users/{id}/permissions")
    public ResponseEntity<?> getUserPermissions(@PathVariable Long id) {
        return ResponseEntity.ok(iamService.getUserEffectivePermissions(id));
    }

    @GetMapping("/admins")
    public ResponseEntity<?> getAdmins(@RequestParam(required = false) String search,
                                       @RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(iamService.getAdmins(search, page, limit));
    }

    @PostMapping("/admin-invitations")
    public ResponseEntity<?> inviteAdmin(@RequestBody InviteAdminRequest req) {
        return ResponseEntity.ok(iamService.inviteAdmin(req));
    }

    @DeleteMapping("/admins/{userId}")
    public ResponseEntity<?> revokeAdmin(@PathVariable Long userId) {
        return ResponseEntity.ok(iamService.revokeAdmin(userId));
    }

    // --- 2. SYSTEM SETTINGS ---
    @GetMapping("/feature-flags")
    public ResponseEntity<?> getFeatureFlags(@RequestParam(required = false) String env) {
        return ResponseEntity.ok(settingService.getFeatureFlags(env));
    }

    @PostMapping("/feature-flags/request-otp")
    public ResponseEntity<?> requestOtp(@CurrentUser User currentUser) {
        settingService.sendOtpToEmail(currentUser.getEmail());
        return ResponseEntity.ok(new ResponseObject<>(null, 200, "OTP Sent"));
    }

    @PatchMapping("/feature-flags/{key}")
    public ResponseEntity<?> toggleFeature(@PathVariable String key,
                                           @RequestBody FeatureFlagToggleRequest req,
                                           @CurrentUser User currentUser) {
        settingService.toggleFeatureFlag(key, req.getIsEnabled(), req.getOtp(), currentUser.getEmail());
        return ResponseEntity.ok(new ResponseObject<>(null, 200, "Updated"));
    }

    @GetMapping("/system-rules")
    public ResponseEntity<?> getSystemRules(@RequestParam(required = false) String group) {
        return ResponseEntity.ok(settingService.getSystemRules(group));
    }

    @PatchMapping("/system-rules/{key}")
    public ResponseEntity<?> updateSystemRule(@PathVariable String key, @RequestBody UpdateSystemRuleRequest req) {
        return ResponseEntity.ok(settingService.updateSystemRule(key, req));
    }

    // --- 3. REFERRAL GOVERNANCE ---
    @GetMapping("/referral-codes")
    public ResponseEntity<?> getReferralCodes(@RequestParam(required = false) String search,
                                              @RequestParam(required = false) Boolean isActive,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(referralService.getReferralCodes(search, isActive, page, limit));
    }

    @PatchMapping("/referral-codes/{id}/toggle")
    public ResponseEntity<?> toggleReferralCode(@PathVariable Long id) {
        return ResponseEntity.ok(referralService.toggleReferralCode(id));
    }

    @GetMapping("/referral-campaigns")
    public ResponseEntity<?> getCampaigns(@RequestParam(required = false) Boolean isActive,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(referralService.getCampaigns(isActive, page, limit));
    }

    @PostMapping("/referral-campaigns")
    public ResponseEntity<?> createCampaign(@RequestBody CampaignRequest req) {
        return ResponseEntity.ok(referralService.createCampaign(req));
    }

    @PatchMapping("/referral-campaigns/{id}")
    public ResponseEntity<?> updateCampaign(@PathVariable Long id, @RequestBody CampaignRequest req) {
        return ResponseEntity.ok(referralService.updateCampaign(id, req));
    }

    @DeleteMapping("/referral-campaigns/{id}")
    public ResponseEntity<?> deleteCampaign(@PathVariable Long id) {
        return ResponseEntity.ok(referralService.deleteCampaign(id));
    }

    @GetMapping("/referral-reward-rules")
    public ResponseEntity<?> getRewardRules(@RequestParam Long campaignId) {
        return ResponseEntity.ok(referralService.getRewardRules(campaignId));
    }

    // --- 4. AUDIT & REPORTS ---
    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) String action,
                                          @RequestParam(required = false) String fromDate,
                                          @RequestParam(required = false) String toDate,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int limit) {
        LocalDate from = (fromDate != null) ? LocalDate.parse(fromDate) : null;
        LocalDate to = (toDate != null) ? LocalDate.parse(toDate) : null;
        return ResponseEntity.ok(auditLogService.getAuditLogs(search, action, from, to, page, limit));
    }

    @GetMapping("/referral/revenue-summary")
    public ResponseEntity<?> getRevenueSummary(@RequestParam(required = false) String from,
                                               @RequestParam(required = false) String to,
                                               @RequestParam(defaultValue = "campaign") String groupBy) {
        return ResponseEntity.ok(referralService.getRevenueSummary(from, to, groupBy));
    }

    @GetMapping("/referral/top-referrers")
    public ResponseEntity<?> getTopReferrers(@RequestParam(defaultValue = "10") int limit,
                                             @RequestParam(defaultValue = "month") String period) {
        return ResponseEntity.ok(referralService.getTopReferrers(limit, period));
    }

    @GetMapping("/referral/conversion-rate")
    public ResponseEntity<?> getConversionRate(@RequestParam(required = false) String from,
                                               @RequestParam(required = false) String to) {
        return ResponseEntity.ok(referralService.getConversionRate(from, to));
    }

    @PostMapping("/referral-reward-rules")
    public ResponseEntity<?> createRewardRule(@RequestBody RewardRuleRequest req) {
        return ResponseEntity.ok(referralService.createRewardRule(req));
    }

    @PatchMapping("/referral-reward-rules/{id}")
    public ResponseEntity<?> updateRewardRule(@PathVariable Long id, @RequestBody RewardRuleRequest req) {
        return ResponseEntity.ok(referralService.updateRewardRule(id, req));
    }

    @DeleteMapping("/referral-reward-rules/{id}")
    public ResponseEntity<?> deleteRewardRule(@PathVariable Long id) {
        return ResponseEntity.ok(referralService.deleteRewardRule(id));
    }
    @GetMapping("/referral/export-csv")
    public ResponseEntity<byte[]> exportReferralData(
            @RequestParam(required = false) String campaignId,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate) {

        // Gọi service tạo file CSV (trả về mảng byte)
        byte[] csvData = referralService.exportReferralCsv(campaignId, fromDate, toDate);

        HttpHeaders headers = new HttpHeaders();
        // Định dạng file tải về là CSV
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=referral_report.csv");
        headers.set(HttpHeaders.CONTENT_TYPE, "text/csv; charset=UTF-8");

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvData);
    }
}