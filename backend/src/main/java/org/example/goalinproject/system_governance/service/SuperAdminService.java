package org.example.goalinproject.system_governance.service;


import org.example.goalinproject.common.response.ResponseObject;
import org.example.goalinproject.system_governance.model.request.*;

import java.util.List;

public interface SuperAdminService {
    // 1. Roles & Permission
    ResponseObject<?> getAllRoles();

    ResponseObject<?> getPermissionsByRole(Long roleId);

    ResponseObject<?> updateRolePermissions(Long roleId, UpdateRolePermissionRequest request);

    ResponseObject<?> getUserEffectivePermissions(Long userId);

    // 2. Feature Flags & Rules
    ResponseObject<?> getFeatureFlags(String environment);

    // 🔥 [MỚI] Hàm gửi OTP xác nhận
    void sendOtpToEmail(String email);

    // 🔥 [MỚI] Hàm Toggle Feature có xác thực OTP
    void toggleFeatureFlag(String key, boolean isEnabled, String otp, String email);

    ResponseObject<?> getSystemRules(String group);

    ResponseObject<?> updateSystemRule(String ruleKey, UpdateSystemRuleRequest request);

    // 3. Admin Management
    ResponseObject<?> inviteAdmin(InviteAdminRequest request);

    ResponseObject<?> getAdmins(String search, int page, int limit);

    ResponseObject<?> revokeAdmin(Long userId);

    ResponseObject<?> getAuditLogs(String search, String action, String fromDate, String toDate, int page, int limit);

    List<String> getAuditActions();

    // 5. Referral Management
    ResponseObject<?> getReferralCodes(String search, Boolean isActive, int page, int limit);

    ResponseObject<?> toggleReferralCode(Long id);

    ResponseObject<?> getCampaigns(Boolean isActive, int page, int limit);

    ResponseObject<?> createCampaign(CampaignRequest request);

    ResponseObject<?> updateCampaign(Long id, CampaignRequest request);
    // Thêm dòng này vào trong Interface
    ResponseObject<?> deleteCampaign(Long id);

    ResponseObject<?> getRewardRules(Long campaignId);

    ResponseObject<?> updateRewardRule(Long id, RewardRuleRequest request);

    // 6. Referral Reports (Quan trọng cho trang Dashboard)
    ResponseObject<?> getReferralRevenueSummary(String from, String to, String groupBy);

    ResponseObject<?> getTopReferrers(int limit, String period);

    ResponseObject<?> getConversionRate(String from, String to);
}