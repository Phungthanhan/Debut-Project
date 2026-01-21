import { defineStore } from "pinia";
import request from "@/shared/services/request"; // Hoặc đường dẫn request của bạn
import type { ApiResponse } from "@/modules/auth/stores/auth.store";

export const useAdminStore = defineStore("admin", {
  state: () => ({
    users: [] as any[], // Thêm state users
    userDetail: null as any,
    auditLogs: [] as any[],
    roles: [] as any[],
    isLoading: false,
  }),

  actions: {
    // 1. Lấy danh sách Users (BỔ SUNG)
    async fetchUsers() {
      this.isLoading = true;
      try {
        const res = await request.get<any, ApiResponse<any[]>>("/admin/users");
        if (res.code === 1000) {
          this.users = res.result;
        }
      } catch (error) {
        console.error("Lỗi lấy danh sách user:", error);
      } finally {
        this.isLoading = false;
      }
    },

    // 2. Lấy chi tiết User
    async fetchUserDetail(id: number) {
      this.isLoading = true;
      try {
        const res = await request.get<any, ApiResponse<any>>(`/admin/users/${id}`);
        if (res.code === 1000) {
          this.userDetail = res.result;
        }
      } catch (error) {
        console.error("Lỗi lấy chi tiết user:", error);
      } finally {
        this.isLoading = false;
      }
    },

    // 3. Lấy Audit Logs (ĐÃ SỬA URL)
    async fetchAuditLogs(userId: number) {
      this.isLoading = true;
      try {
        // ✅ FIX: Bỏ /api/v1 dư thừa, dùng đúng endpoint BE
        const res = await request.get<any, ApiResponse<any>>(
          `/admin/users/${userId}/audit-logs`
        );

        if (res.code === 1000) {
          this.auditLogs = res.result;
        }
      } catch (error) {
        console.error(error);
      } finally {
        this.isLoading = false;
      }
    },

    // 4. Khóa/Mở User (Status)
    async updateUserStatus(id: number, status: "active" | "suspended") {
      await request.patch<any, ApiResponse<any>>(`/admin/users/${id}/status`, {
        status, // Gửi 'active' hoặc 'suspended' (chữ thường)
      });
      await this.fetchUserDetail(id); // Reload lại để thấy thay đổi
      // Lưu lại log ngay (nếu muốn reload log luôn)
      await this.fetchAuditLogs(id);
    },

    // 5. Lấy danh sách Roles
    async fetchRoles() {
      const res = await request.get<any, ApiResponse<any[]>>("/admin/roles");
      if (res.code === 1000) {
        this.roles = res.result;
      }
    },

    // 6. Gán Role
    async assignRole(id: number, roleCode: string) {
      await request.put<any, ApiResponse<any>>(`/admin/users/${id}/roles`, {
        roleCode,
      });
      // Reload cả thông tin user lẫn log
      await Promise.all([
        this.fetchUserDetail(id),
        this.fetchAuditLogs(id),
      ]);
      // Reload cả danh sách user tổng bên ngoài nếu cần
      await this.fetchUsers();
    },

    // 7. Tạo Office Admin
    async createOfficeAdmin(email: string) {
      return await request.post<any, ApiResponse<any>>("/admin/admins", {
        email,
        status: "active" // Mặc định active chữ thường
      });
    },

    // 8. Thu hồi quyền Admin
    async revokeAdmin(id: number) {
      await request.patch<any, ApiResponse<any>>(`/admin/admins/${id}/revoke`);
    }
  },
});