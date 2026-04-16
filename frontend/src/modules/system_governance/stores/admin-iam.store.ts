// frontend/src/modules/system_governance/stores/admin-iam.store.ts
import { defineStore } from 'pinia';
import { superAdminService } from '../services/super-admin.service'; // 🔥 Import Service Chung
import { ElMessage } from 'element-plus';

// Interfaces (Bạn có thể tách ra file model riêng nếu muốn)
export interface Role { id: number; name: string; description: string; isSystemRole: boolean; }
export interface PermissionDetail { id: number; code: string; name: string; isAssigned: boolean; }
export interface PermissionGroup { group: string; permissions: PermissionDetail[]; }
export interface AdminUser { id: number; email: string; fullName: string; roles: string[]; status: string; lastLogin?: string; }

export const useAdminIamStore = defineStore('admin-iam', {
  state: () => ({
    isLoading: false,
    roles: [] as Role[],
    permissionGroups: [] as PermissionGroup[],
    adminUsers: [] as AdminUser[],
    totalAdmins: 0,
  }),

  actions: {
    unwrap(res: any) { return res.result || res.data || res; },

    // Trong file super-admin.store.ts (phần actions)

async fetchAdmins(page: number = 1, limit: number = 20, search: string = '', role: string = '') {
    this.isLoading = true;
    try {
      // Gom các tham số lại
      const params: any = { page, limit };
      if (search) params.search = search;
      if (role) params.role = role; // <--- Thêm role vào để truyền xuống Backend

      // Truyền params vào API
      const res = await superAdminService.getAdmins(params);
      
      const payload = this.unwrap(res);
      if (payload?.content) {
          this.adminUsers = payload.content;
          this.totalAdmins = payload.page?.totalElements || payload.totalElements || 0;
      }
    } catch (e) { 
      console.error(e); 
    } finally { 
      this.isLoading = false; 
    }
  },

    async inviteAdmin(email: string, roleIds: number[]) {
      this.isLoading = true;
      try {
        const res: any = await superAdminService.inviteAdmin({ email, roleIds });
        if (res.code === 201 || res.code === 200) {
            ElMessage.success('Đã gửi lời mời thành công');
            return true;
        }
      } catch (e: any) { 
          ElMessage.error(e.response?.data?.message || 'Lỗi mời admin');
          throw e;
      } finally { this.isLoading = false; }
    },

    async revokeAdmin(userId: number) {
      try {
        await superAdminService.revokeAdmin(userId);
        this.adminUsers = this.adminUsers.filter(u => u.id !== userId);
        ElMessage.success('Đã thu hồi quyền admin');
      } catch (e) { ElMessage.error('Lỗi thu hồi quyền'); }
    },

    async fetchRoles() {
      try {
        const res = await superAdminService.getRoles();
        this.roles = this.unwrap(res) || [];
      } catch (e) { console.error(e); }
    },

    async fetchPermissionsByRole(roleId: number) {
      this.isLoading = true;
      try {
        const res = await superAdminService.getPermissionsByRole(roleId);
        const payload = this.unwrap(res);
        if (payload) this.permissionGroups = payload;
      } finally { this.isLoading = false; }
    },

    async updateRolePermissions(roleId: number, permissionIds: number[]) {
      try {
        await superAdminService.updateRolePermissions(roleId, permissionIds);
        ElMessage.success('Cập nhật quyền thành công');
      } catch (e) { ElMessage.error('Lỗi cập nhật'); }
    }
  }
});