import { defineStore } from "pinia";
import request from "@/shared/services/request";
import { ElMessage } from "element-plus";

export const useAdminStore = defineStore("admin", {
  state: () => ({
    users: [] as any[],
    totalUsers: 0,
    userDetail: null as any,
    auditLogs: [] as any[],
    roles: [] as any[],
    isLoading: false,
  }),

  actions: {
    // 1. Lấy danh sách Users
    async fetchUsers() {
      this.isLoading = true;
      try {
        const res: any = await request.get("/admin/users");
        const data = res?.data?.result || res?.result || res?.data || res;

        if (data && Array.isArray(data.content)) {
          this.users = data.content;
          this.totalUsers = data.totalElements;
        } else {
          this.users = data || [];
          this.totalUsers = this.users.length;
        }
        this.users.sort((a, b) => (a.userId || a.id) - (b.userId || b.id));
      } catch (error) {
        console.error("Lỗi lấy danh sách user:", error);
        this.users = [];
      } finally {
        this.isLoading = false;
      }
    },

    // 2. Lấy chi tiết User
    async fetchUserDetail(id: number) {
      this.isLoading = true;
      try {
        const res: any = await request.get(`/admin/users/${id}`);
        this.userDetail = res?.data?.result || res?.result || res?.data || res;
      } catch (error) {
        ElMessage.error("Không tìm thấy người dùng");
        this.userDetail = null;
      } finally {
        this.isLoading = false;
      }
    },

    // 3. Lấy Audit Log
    async fetchAuditLogs(userId: number) {
      try {
        const res: any = await request.get(`/admin/users/${userId}/audit-logs`);
        this.auditLogs =
          res?.data?.result || res?.result || res?.data || res || [];
      } catch (error) {
        this.auditLogs = [];
      }
    },

    // 4. Khóa/Mở User
    async updateUserStatus(
      id: number,
      status: "ACTIVE" | "SUSPENDED" | string,
    ) {
      try {
        const statusToSend = status.toUpperCase();
        await request.patch(`/admin/users/${id}/status`, {
          status: statusToSend,
        });
        ElMessage.success(
          statusToSend === "ACTIVE"
            ? "Đã mở khóa tài khoản"
            : "Đã khóa tài khoản",
        );

        if (
          this.userDetail &&
          (this.userDetail.userId === id || this.userDetail.id === id)
        ) {
          this.userDetail.status = statusToSend;
        }
        await this.fetchUsers();
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi cập nhật trạng thái");
      }
    },

    // 5. Lấy danh sách Roles
    async fetchRoles() {
      try {
        const res: any = await request.get("/admin/roles");
        this.roles = res?.data?.result || res?.result || res?.data || res || [];
      } catch (e) {
        console.error(e);
      }
    },

    // 6. Gán Role
    async assignRole(userId: number, roleCodes: string[]) {
      try {
        await request.post(`/admin/users/${userId}/assign-role`, { roleCodes });
        ElMessage.success("Cập nhật quyền thành công!");
        await this.fetchUserDetail(userId);
        await this.fetchUsers();
        return true;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || "Lỗi phân quyền");
        return false;
      }
    },

    // 7. Tạo Office Admin (Dùng cho modal CreateAdmin)
    async createOfficeAdmin(email: string) {
      try {
        await request.post("/admin/admins", { email });
        ElMessage.success("Đã thiết lập Admin mới thành công!");
        await this.fetchUsers();
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi tạo Admin");
        return false;
      }
    },
  },
});
