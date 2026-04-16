// frontend/src/modules/system_governance/services/super-admin.service.ts
import request from "@/shared/services/request";
import type {
  CreateCampaignDto,
  UpdateRewardRuleDto,
} from "../models/referral.model";

// Base path chung
const BASE_URL = "/super-admin";

class SuperAdminService {
  // ==========================================
  // 1. ADMIN IAM (Quản lý Admin & Phân quyền)
  // ==========================================
  async getAdmins(params: { page?: number; limit?: number; search?: string }) {
    return await request.get<any>(`${BASE_URL}/admins`, { params });
  }

  async inviteAdmin(data: { email: string; roleIds: number[] }) {
    return await request.post(`${BASE_URL}/admin-invitations`, data);
  }

  async revokeAdmin(userId: number) {
    return await request.delete(`${BASE_URL}/admins/${userId}`);
  }

  async getRoles() {
    return await request.get<any>(`${BASE_URL}/roles`);
  }

  async getPermissionsByRole(roleId: number) {
    return await request.get<any>(`${BASE_URL}/roles/${roleId}/permissions`);
  }

  async updateRolePermissions(roleId: number, permissionIds: number[]) {
    return await request.patch(`${BASE_URL}/roles/${roleId}/permissions`, {
      permissionIds,
    });
  }

  // ==========================================
  // 2. SYSTEM SETTING (Cấu hình & Feature Flag)
  // ==========================================
  async getFeatureFlags() {
    return await request.get<any>(`${BASE_URL}/feature-flags`);
  }

  async requestOtp() {
    return await request.post(`${BASE_URL}/feature-flags/request-otp`, {});
  }

  async toggleFeatureFlag(
    key: string,
    data: { isEnabled: boolean; otp: string },
  ) {
    return await request.patch(`${BASE_URL}/feature-flags/${key}`, data);
  }

  async getSystemRules() {
    return await request.get<any>(`${BASE_URL}/system-rules`);
  }

  async updateSystemRule(key: string, ruleValue: any) {
    return await request.patch(`${BASE_URL}/system-rules/${key}`, {
      ruleValue,
    });
  }

  // ==========================================
  // 3. REFERRAL GOVERNANCE (Quản lý giới thiệu)
  // ==========================================

  // Campaigns
  async getCampaigns(params: {
    isActive?: boolean;
    page?: number;
    limit?: number;
  }) {
    return await request.get<any>(`${BASE_URL}/referral-campaigns`, { params });
  }

  async createCampaign(data: CreateCampaignDto) {
    return await request.post(`${BASE_URL}/referral-campaigns`, data);
  }

  async updateCampaign(id: number, data: CreateCampaignDto) {
    return await request.patch(`${BASE_URL}/referral-campaigns/${id}`, data);
  }

  async deleteCampaign(id: number) {
    return await request.delete(`${BASE_URL}/referral-campaigns/${id}`);
  }

  // Reward Rules
  async getRewardRules(campaignId: number) {
    return await request.get<any>(`${BASE_URL}/referral-reward-rules`, {
      params: { campaignId },
    });
  }

  async updateRewardRule(id: number, data: UpdateRewardRuleDto) {
    return await request.patch(`${BASE_URL}/referral-reward-rules/${id}`, data);
  }

  // Referral Codes
  async getReferralCodes(params: {
    search?: string;
    isActive?: boolean;
    page?: number;
    limit?: number;
  }) {
    return await request.get<any>(`${BASE_URL}/referral-codes`, { params });
  }

  async toggleReferralCode(id: number) {
    return await request.patch(`${BASE_URL}/referral-codes/${id}/toggle`);
  }

  // Reports
  async getRevenueSummary(params: {
    from?: string;
    to?: string;
    groupBy?: string;
  }) {
    return await request.get<any>(`${BASE_URL}/referral/revenue-summary`, {
      params,
    });
  }

  async getConversionRate(params: { from?: string; to?: string }) {
    return await request.get<any>(`${BASE_URL}/referral/conversion-rate`, {
      params,
    });
  }

  async getTopReferrers(params: { limit?: number; period?: string }) {
    return await request.get<any>(`${BASE_URL}/referral/top-referrers`, {
      params,
    });
  }

  // ==========================================
  // 4. AUDIT LOGS (Nhật ký hệ thống)
  // ==========================================
  async getAuditActions() {
    return await request.get<any>(`${BASE_URL}/audit-logs/actions`);
  }

  async getAuditLogs(params: any) {
    return await request.get<any>(`${BASE_URL}/audit-logs`, { params });
  }
  // Thêm vào class SuperAdminService trong file super-admin.service.ts
  async triggerAccessAlert() {
    return await request.get(`${BASE_URL}/recovery/access-alert`);
  }

  async executeRecovery(data: { key: string; email: string }) {
    // API thực hiện "đảo chính" và nhận Key mới
    return await request.post(`${BASE_URL}/recovery/execute`, data);
  }
}

export const superAdminService = new SuperAdminService();
