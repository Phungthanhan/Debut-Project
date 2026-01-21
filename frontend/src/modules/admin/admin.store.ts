import { defineStore } from 'pinia';
import request from '@/modules/auth/utils/request';
import { useAppStore } from '@/stores/app.store';

// --- 1. DEFINITIONS (INTERFACES) ---

// Khớp với Java: UserDetailResponse
export interface UserDetail {
  userId: number;
  email: string;
  fullName?: string;
  status: 'active' | 'inactive' | 'banned' | 'pending' | string;
  roles: string[];
  createdAt: string;
  lastLoginAt: string;
}

// Khớp với Java: RoleResponse
export interface RoleResponse {
  roleCode: string; // VD: SUPER_ADMIN
  roleName: string; // VD: Quản trị viên cấp cao
  permissions?: {
      code: string;
      description: string;
  }[];
}

// Khớp với Java: AuditLogResponse
export interface AuditLog {
  id: number;
  action: string;
  entityName: string;
  entityId: string;
  details: string;
  modifiedBy: string;
  timestamp: string;
}

// Cấu trúc response trả về từ backend
interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

// --- 2. STORE IMPLEMENTATION ---

export const useAdminStore = defineStore('admin', {
  state: () => ({
    roles: [] as RoleResponse[],           // Danh sách Role để hiển thị trong Select box
    currentUserDetail: null as UserDetail | null, // User đang được xem chi tiết
    auditLogs: [] as AuditLog[],           // Lịch sử thay đổi của User đang xem
    isLoading: false,                      // Loading cục bộ (cho các vùng nhỏ)
  }),

  actions: {
    // ----------------------------------------------------------------
    // 1. XEM CHI TIẾT USER
    // ----------------------------------------------------------------
    async fetchUserDetail(userId: number) {
      const appStore = useAppStore();
      this.isLoading = true;

      try {
        const res = await request.get<any, ApiResponse<UserDetail>>(`/admin/users/${userId}`);
        
        if (res.code === 1000) {
          this.currentUserDetail = res.result;
        }
      } catch (err: any) {
        console.error("Fetch User Detail Error:", err);
        appStore.notifyError(err.response?.data?.message || 'Không thể tải thông tin user.');
      } finally {
        this.isLoading = false;
      }
    },

    // ----------------------------------------------------------------
    // 2. CẬP NHẬT TRẠNG THÁI (KHÓA/MỞ)
    // ----------------------------------------------------------------
    async updateUserStatus(userId: number, status: string) {
      const appStore = useAppStore();
      appStore.startLoading(); // Loading toàn màn hình

      try {
        const res = await request.patch<any, ApiResponse<any>>(`/admin/users/${userId}/status`, { status });
        
        if (res.code === 1000) {
          appStore.notifySuccess('Cập nhật trạng thái thành công!');
          
          // Cập nhật ngay vào state để UI đổi màu (không cần load lại trang)
          if (this.currentUserDetail) {
            this.currentUserDetail.status = res.result.newStatus;
          }
          
          // Ghi thêm log mới vào danh sách log hiện tại (Optional)
          this.fetchAuditLogs(userId);
        }
      } catch (err: any) {
        console.error("Update Status Error:", err);
        appStore.notifyError(err.response?.data?.message || 'Lỗi cập nhật trạng thái.');
      } finally {
        appStore.stopLoading();
      }
    },

    // ----------------------------------------------------------------
    // 3. GÁN QUYỀN (ASSIGN ROLE)
    // ----------------------------------------------------------------
    async assignRole(userId: number, roleCode: string) {
      const appStore = useAppStore();
      if (!roleCode) {
        appStore.notifyError('Vui lòng chọn quyền cần gán.');
        return;
      }

      appStore.startLoading();

      try {
        const res = await request.put<any, ApiResponse<any>>(`/admin/users/${userId}/roles`, { roleCode });

        if (res.code === 1000) {
          appStore.notifySuccess('Phân quyền thành công!');
          
          // Refresh lại thông tin User và Log để thấy sự thay đổi
          await Promise.all([
            this.fetchUserDetail(userId),
            this.fetchAuditLogs(userId)
          ]);
        }
      } catch (err: any) {
        console.error("Assign Role Error:", err);
        appStore.notifyError(err.response?.data?.message || 'Lỗi phân quyền.');
      } finally {
        appStore.stopLoading();
      }
    },

    // ----------------------------------------------------------------
    // 4. LẤY LỊCH SỬ LOG (AUDIT LOGS)
    // ----------------------------------------------------------------
    async fetchAuditLogs(userId: number) {
      try {
        const res = await request.get<any, ApiResponse<AuditLog[]>>(`/admin/users/${userId}/audit-logs`, {
          params: { entity: 'user_role' }
        });

        if (res.code === 1000) {
          this.auditLogs = res.result;
        }
      } catch (err) {
        console.error("Fetch Audit Logs Error:", err);
      }
    },

    // ----------------------------------------------------------------
    // 5. LẤY DANH SÁCH ROLE (CHO DROPDOWN)
    // ----------------------------------------------------------------
    async fetchRoles() {
      // Chỉ gọi nếu list đang rỗng để đỡ tốn API
      if (this.roles.length > 0) return; 

      try {
        const res = await request.get<any, ApiResponse<RoleResponse[]>>('/admin/users/roles', {
            params: { includePermissions: false } // Chỉ cần tên Role, ko cần permission chi tiết
        });

        if (res.code === 1000) {
          this.roles = res.result;
        }
      } catch (err) {
        console.error("Fetch Roles Error:", err);
      }
    },

    // ----------------------------------------------------------------
    // 6. TẠO OFFICE ADMIN
    // ----------------------------------------------------------------
    async createOfficeAdmin(email: string) {
      const appStore = useAppStore();
      appStore.startLoading();

      try {
        const res = await request.post<any, ApiResponse<any>>('/admin/admins', { 
            email, 
            status: 'ACTIVE' 
        });

        if (res.code === 1000) {
          appStore.notifySuccess('Tạo Office Admin thành công!');
          appStore.notifyImportant('Chú ý', 'Mật khẩu đã được gửi về Console của Server (Backend Log).');
        }
      } catch (err: any) {
        console.error("Create Admin Error:", err);
        appStore.notifyError(err.response?.data?.message || 'Lỗi tạo admin.');
      } finally {
        appStore.stopLoading();
      }
    },

    // ----------------------------------------------------------------
    // 7. THU HỒI QUYỀN ADMIN
    // ----------------------------------------------------------------
    async revokeOfficeAdmin(userId: number) {
      const appStore = useAppStore();
      
      if (!confirm("Bạn có chắc chắn muốn thu hồi quyền Admin của người này? Họ sẽ trở thành USER thường.")) {
          return;
      }

      appStore.startLoading();

      try {
        const res = await request.delete<any, ApiResponse<any>>(`/admin/admins/${userId}/revoke`);

        if (res.code === 1000) {
          appStore.notifySuccess('Đã thu hồi quyền Admin.');
          // Refresh lại trang chi tiết user hiện tại
          await this.fetchUserDetail(userId);
        }
      } catch (err: any) {
        console.error("Revoke Admin Error:", err);
        appStore.notifyError(err.response?.data?.message || 'Lỗi thu hồi quyền.');
      } finally {
        appStore.stopLoading();
      }
    }
  }
});