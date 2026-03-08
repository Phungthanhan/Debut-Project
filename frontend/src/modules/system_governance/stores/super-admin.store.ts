// frontend/src/modules/system_governance/stores/super-admin.store.ts
import { defineStore } from "pinia";
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";
import { superAdminService } from "../services/super-admin.service";

// --- INTERFACES (Giữ nguyên) ---
export interface Role {
  id: number;
  name: string;
  description: string;
  isSystemRole: boolean;
}
export interface PermissionDetail {
  id: number;
  code: string;
  name: string;
  isAssigned: boolean;
}
export interface PermissionGroup {
  group: string;
  permissions: PermissionDetail[];
}
export interface AdminUser {
  id: number;
  email: string;
  fullName: string;
  roles: string[];
  status: string;
  lastLogin?: string;
}
export interface AuditLog {
  createdAt: string;
  actorEmail: string;
  action: string;
  targetEntity: string;
  changes: any;
}
export interface Campaign {
  id: number;
  name: string;
  startAt: string;
  endAt: string;
  isActive: boolean;
  description?: string;
}

// 👇 Interface mới cho Referral
export interface ReferralCode {
  id: number;
  code: string;
  ownerEmail: string;
  usageCount: number;
  isActive: boolean;
}
export interface TopReferrer {
  rank: number;
  fullName: string;
  totalReferred: number;
  totalCommission: number;
}

export const useSuperAdminStore = defineStore("super-admin", {
  state: () => ({
    isLoading: false,

    actionTypes: [] as string[],

    roles: [] as Role[],
    permissionGroups: [] as PermissionGroup[],

    adminUsers: [] as AdminUser[],
    totalAdmins: 0,

    auditLogs: [] as AuditLog[],
    totalLogs: 0,

    systemRules: [] as any[],
    featureFlags: [] as any[],
    campaigns: [] as Campaign[],
    totalCampaigns: 0,

    referralCodes: [] as ReferralCode[],
    topReferrers: [] as TopReferrer[],
    revenueStats: {
      totalRevenue: 0,
      conversionRate: 0,
      totalCommission: 0,
    },
  }),

  actions: {
    // Trong actions:
    async fetchAuditActions() {
      try {
        const res: any = await request.get("/super-admin/audit-logs/actions");
        // Bóc tách dữ liệu tùy theo cấu trúc response của bạn
        const payload = res.result || res.data || res;
        if (Array.isArray(payload)) {
          this.actionTypes = payload;
        } else if (payload.data && Array.isArray(payload.data)) {
          this.actionTypes = payload.data;
        }
      } catch (e) {
        console.error("Lỗi lấy danh sách action:", e);
      }
    },

    // Helper kiểm tra thành công chung
    isSuccess(res: any) {
      return res && (res.code === 200 || res.code === 1000);
    },

    // 🔥 HÀM BÓC TÁCH DỮ LIỆU THÔNG MINH (KÈM LOG DEBUG)
    unwrapResponse(res: any, apiName: string = "Unknown API") {
      if (!res) return null;
      // Bóc lớp ApiResponse (code 1000) lấy result [cite: 407]
      let payload = res.result !== undefined ? res.result : res;

      // Nếu bên trong result lại là một ResponseObject (có field data) [cite: 468]
      if (payload && payload.data !== undefined) {
        payload = payload.data;
      }
      return payload;
    },
    // --- 1. ADMIN USERS ---
    async fetchAdmins(page = 1, limit = 20, search = "") {
      const TAG = "fetchAdmins";
      console.log(`🚀 [${TAG}] Start request...`);
      this.isLoading = true;
      try {
        const res: any = await request.get("/super-admin/admins", {
          params: { page, limit, search },
        });
        const payload = this.unwrapResponse(res, TAG);

        if (payload) {
          if (Array.isArray(payload.content)) {
            console.log(
              `✅ [${TAG}] Phát hiện dạng Page (content array). Số lượng: ${payload.content.length}`,
            );
            this.adminUsers = payload.content;
            this.totalAdmins = payload.totalElements || 0;
          } else if (Array.isArray(payload)) {
            console.log(
              `✅ [${TAG}] Phát hiện dạng List thường. Số lượng: ${payload.length}`,
            );
            this.adminUsers = payload;
            this.totalAdmins = payload.length;
          } else {
            console.warn(`⚠️ [${TAG}] Payload không phải mảng!`, payload);
          }
        }
      } catch (e) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
      } finally {
        this.isLoading = false;
      }
    },

    async inviteAdmin(email: string, roleIds: number[]) {
      const TAG = "inviteAdmin";
      console.log(`🚀 [${TAG}] Gửi mời tới: ${email}`);
      this.isLoading = true;
      try {
        const res: any = await request.post("/super-admin/admin-invitations", {
          email,
          roleIds,
        });
        console.log(`🔥 [${TAG}] Raw Response:`, res);

        if (this.isSuccess(res) || res.code === 201) {
          ElMessage.success("Gửi lời mời thành công");
          return true;
        }
        throw new Error(res.message || "Thất bại");
      } catch (e: any) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
        ElMessage.error(
          e.response?.data?.message || e.message || "Lỗi khi mời admin",
        );
        throw e;
      } finally {
        this.isLoading = false;
      }
    },

    async revokeAdmin(userId: number) {
      console.log(`🚀 [revokeAdmin] Xóa user ID: ${userId}`);
      try {
        const res: any = await request.delete(`/super-admin/admins/${userId}`);
        if (this.isSuccess(res)) {
          this.adminUsers = this.adminUsers.filter((u) => u.id !== userId);
          ElMessage.success("Đã xóa admin thành công");
        }
      } catch (e) {
        console.error(e);
        throw e;
      }
    },

    // --- 2. ROLES & PERMISSIONS ---
    async fetchRoles() {
    const TAG = "fetchRoles";
    try {
        // Sử dụng superAdminService thay vì gọi request trực tiếp [cite: 359, 489]
        const res = await superAdminService.getRoles(); 
        const payload = this.unwrapResponse(res, TAG);
        
        if (Array.isArray(payload)) {
            this.roles = payload; // Gán mảng roles cho Table [cite: 51, 491]
        }
    } catch (e) { 
        console.error(`❌ [${TAG}] Lỗi:`, e); 
    }
},

    async fetchPermissionsByRole(roleId: number) {
      const TAG = "fetchPermissionsByRole";
      console.log(`🚀 [${TAG}] Lấy quyền cho Role ID: ${roleId}`);
      this.isLoading = true;
      try {
        const res: any = await request.get(
          `/super-admin/roles/${roleId}/permissions`,
        );
        const payload = this.unwrapResponse(res, TAG);

        if (payload) {
          this.permissionGroups = payload;
          return payload;
        }
      } finally {
        this.isLoading = false;
      }
    },

    async updateRolePermissions(roleId: number, permissionIds: number[]) {
      console.log(
        `🚀 [updateRolePermissions] Role: ${roleId}, Permissions:`,
        permissionIds,
      );
      this.isLoading = true;
      try {
        const res: any = await request.patch(
          `/super-admin/roles/${roleId}/permissions`,
          { permissionIds },
        );
        if (this.isSuccess(res)) ElMessage.success("Cập nhật quyền thành công");
        else ElMessage.error("Lỗi cập nhật");
      } catch (e) {
        ElMessage.error("Lỗi hệ thống");
      } finally {
        this.isLoading = false;
      }
    },

    // --- 3. AUDIT LOGS ---
    async fetchAuditLogs(params: any = {}) {
      const TAG = "fetchAuditLogs";
      console.log(`🚀 [${TAG}] Start...`, params);
      this.isLoading = true;
      try {
        const res: any = await request.get("/super-admin/audit-logs", {
          params,
        });
        const payload = this.unwrapResponse(res, TAG);

        if (payload) {
          if (Array.isArray(payload.content)) {
            this.auditLogs = payload.content;
            this.totalLogs = payload.totalElements || 0;
            console.log(
              `✅ [${TAG}] Đã load ${payload.content.length} logs (Page).`,
            );
          } else if (Array.isArray(payload)) {
            this.auditLogs = payload;
            console.log(`✅ [${TAG}] Đã load ${payload.length} logs (List).`);
          }
        }
      } catch (e) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
      } finally {
        this.isLoading = false;
      }
    },

    // --- 4. REFERRAL CAMPAIGNS ---
    async fetchCampaigns() {
      const TAG = "fetchCampaigns";
      console.log(`🚀 [${TAG}] Start...`);
      this.isLoading = true;
      try {
        const res: any = await request.get("/super-admin/referral-campaigns");
        const payload = this.unwrapResponse(res, TAG);

        if (payload) {
          if (Array.isArray(payload.content)) {
            this.campaigns = payload.content;
            this.totalCampaigns = payload.totalElements || 0;
            console.log(
              `✅ [${TAG}] Load ${this.campaigns.length} campaigns (Page).`,
            );
          } else if (Array.isArray(payload)) {
            this.campaigns = payload;
            console.log(
              `✅ [${TAG}] Load ${this.campaigns.length} campaigns (List).`,
            );
          }
        }
      } catch (e) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
      } finally {
        this.isLoading = false;
      }
    },

    async createCampaign(data: any) {
      console.log("🚀 [createCampaign] Data:", data);
      return await request.post("/super-admin/referral-campaigns", data);
    },

    async updateCampaign(id: number, data: any) {
      console.log(`🚀 [updateCampaign] ID: ${id}, Data:`, data);
      return await request.patch(`/super-admin/referral-campaigns/${id}`, data);
    },

    // 👇 [NEW] Thêm hàm xóa campaign
    async deleteCampaign(id: number) {
      console.log(`🚀 [deleteCampaign] Delete ID: ${id}`);
      return await request.delete(`/super-admin/referral-campaigns/${id}`);
    },

    // --- 👇 PHẦN MỚI: REFERRAL CODES & REPORTS ---

    // 1. Lấy danh sách mã giới thiệu
    async fetchReferralCodes(search = "") {
      this.isLoading = true;
      try {
        const res: any = await request.get("/super-admin/referral-codes", {
          params: { search },
        });
        const payload = this.unwrapResponse(res, "fetchReferralCodes");
        if (payload) {
          this.referralCodes = Array.isArray(payload.content)
            ? payload.content
            : payload;
        }
      } catch (e) {
        console.error(e);
      } finally {
        this.isLoading = false;
      }
    },

    // 2. Toggle trạng thái mã
    async toggleReferralCode(id: number) {
      return await request.patch(`/super-admin/referral-codes/${id}/toggle`);
    },

    // 3. Lấy báo cáo doanh thu & Top referrers
    async fetchRevenueSummary() {
      try {
        // Gọi song song 2 API báo cáo
        const [resRev, resConv] = await Promise.all([
          request.get("/super-admin/referral/revenue-summary"),
          request.get("/super-admin/referral/conversion-rate"),
        ]);

        const revData = this.unwrapResponse(resRev, "Revenue");
        const convData = this.unwrapResponse(resConv, "Conversion");

        this.revenueStats = {
          totalRevenue: revData?.total_revenue || 0,
          totalCommission: revData?.total_commission || 0, // Nếu API có trả về
          conversionRate: convData?.conversion_rate || 0,
        };
      } catch (e) {
        console.error("Lỗi lấy báo cáo:", e);
      }
    },

    async fetchTopReferrers() {
      this.isLoading = true;
      try {
        const res: any = await request.get(
          "/super-admin/referral/top-referrers",
          { params: { limit: 10 } },
        );
        const payload = this.unwrapResponse(res, "fetchTopReferrers");
        if (payload) this.topReferrers = payload;
      } catch (e) {
        console.error(e);
      } finally {
        this.isLoading = false;
      }
    },

    // --- 5. SYSTEM CONFIG ---
    async fetchSystemRules() {
      const TAG = "fetchSystemRules";
      console.log(`🚀 [${TAG}] Start...`);
      try {
        const res: any = await request.get("/super-admin/system-rules");
        const payload = this.unwrapResponse(res, TAG);
        if (payload) {
          this.systemRules = payload;
          console.log(`✅ [${TAG}] Updated systemRules.`);
        }
      } catch (e) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
      }
    },

    // 🔥 [MỚI] 1. Yêu cầu gửi OTP
    // Trong actions của useSuperAdminStore
    async requestOtpForAction() {
      console.log("🚀 [requestOtp] Đang yêu cầu OTP...");
      // Gửi một object rỗng {} để đảm bảo có body, tránh lỗi 400 ở một số server config
      return await request.post("/super-admin/feature-flags/request-otp", {});
    },

    async toggleFeatureFlagWithOtp(
      key: string,
      isEnabled: boolean,
      otp: string,
    ) {
      console.log(
        `🚀 [toggleWithOtp] Key: ${key}, Enabled: ${isEnabled}, OTP: ${otp}`,
      );
      // Payload phải khớp với ToggleFeatureRequest bên Java
      return await request.patch(`/super-admin/feature-flags/${key}`, {
        isEnabled: isEnabled,
        otp: otp,
      });
    },

    async updateSystemRule(key: string, val: any) {
      console.log(`🚀 [updateSystemRule] ${key} -> ${val}`);
      return await request.patch(`/super-admin/system-rules/${key}`, {
        ruleValue: val,
      });
    },

    async fetchFeatureFlags() {
      const TAG = "fetchFeatureFlags";
      console.log(`🚀 [${TAG}] Start...`);
      try {
        const res: any = await request.get("/super-admin/feature-flags");
        const payload = this.unwrapResponse(res, TAG);
        if (payload) {
          this.featureFlags = payload;
          console.log(`✅ [${TAG}] Updated featureFlags.`);
        }
      } catch (e) {
        console.error(`❌ [${TAG}] Lỗi:`, e);
      }
    },

    async toggleFeatureFlag(key: string, enabled: boolean) {
      console.log(`🚀 [toggleFeatureFlag] ${key} -> ${enabled}`);
      return await request.patch(`/super-admin/feature-flags/${key}`, {
        isEnabled: enabled,
      });
    },
  },
});
