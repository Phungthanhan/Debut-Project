import { defineStore } from "pinia";
import request from "@/modules/auth/utils/request";
import { useAppStore } from '@/stores/app.store'; 

// --- 1. ĐỊNH NGHĨA KIỂU DỮ LIỆU (TYPES) ---

export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  status: "active" | "suspended" | "deleted";
  roles: string[];
  permissions: string[];
  authProvider: string;
  profile?: any;
  applicationStatus?: string;
}

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

interface AuthResult {
  accessToken: string;
  refreshToken: string;
  authenticated: boolean;
}

export interface LoginPayload {
  email: string;
  password?: string;
}

export interface SocialLoginPayload {
  provider: string;
  token: string;
  role?: string;
  invitationToken?: string | null; 
}

// 🔥 CẬP NHẬT: Hàm an toàn để lấy Mảng Role từ LocalStorage
const getSavedRoles = (): string[] => {
  try {
    const rolesStr = localStorage.getItem("userRoles");
    return rolesStr ? JSON.parse(rolesStr) : [];
  } catch (error) {
    console.warn("Lỗi parse userRoles từ LocalStorage", error);
    return [];
  }
};

// --- 2. DEFINE STORE ---

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as UserProfile | null,
    accessToken: localStorage.getItem("accessToken") || "",
    refreshToken: localStorage.getItem("refreshToken") || "",
    // 🔥 CẬP NHẬT: Đổi savedRole (String) thành savedRoles (Array)
    savedRoles: getSavedRoles(), 
    permissions: [] as string[],
    isLoading: false,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,

    // 🔥 CẬP NHẬT: Dùng .includes() cho mảng savedRoles thay vì so sánh chuỗi (===)
    isStudent: (state) => {
      if (state.user?.roles) return state.user.roles.includes("STUDENT");
      return state.savedRoles.includes("STUDENT");
    },

    isInstructor: (state) => {
      if (state.user?.roles) return state.user.roles.includes("INSTRUCTOR");
      return state.savedRoles.includes("INSTRUCTOR");
    },

    isAdmin: (state) => {
      if (state.user?.roles) {
        return state.user.roles.some((r) => ["SUPER_ADMIN", "OFFICE_ADMIN"].includes(r));
      }
      return state.savedRoles.some((r) => ["SUPER_ADMIN", "OFFICE_ADMIN"].includes(r));
    },

    hasPermission: (state) => (permissionCode: string) => {
      return state.permissions.includes(permissionCode);
    },
  },

  actions: {
    // =================================================================
    // 1. LOGIN (LOCAL)
    // =================================================================
    async login(payload: LoginPayload) {
      const appStore = useAppStore();
      this.isLoading = true;

      try {
        const res = await request.post<any, ApiResponse<AuthResult>>(
          "auth/login",
          payload,
        );
        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;

          localStorage.setItem("accessToken", this.accessToken);
          localStorage.setItem("refreshToken", this.refreshToken);

          await this.fetchUserProfile();

          appStore.notifySuccess("Đăng nhập thành công!");
        }
        return res;
      } catch (error: any) {
        const msg = error.response?.data?.message || "Đăng nhập thất bại.";
        appStore.notifyError(msg);
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    // =================================================================
    // 2. FETCH USER PROFILE & PERMISSIONS
    // =================================================================
    async fetchUserProfile() {
      if (!this.accessToken) {
        this.user = null;
        this.permissions = [];
        this.savedRoles = [];
        return;
      }

      try {
        const [resProfile, resPerm] = await Promise.all([
          request.get<any, ApiResponse<UserProfile>>("/users/me"),
          request.get<any, ApiResponse<string[]>>("/auth/me/permissions"), 
        ]);

        if (resProfile.code === 1000 && resProfile.result) {
          this.user = resProfile.result;

          // 🔥 CẬP NHẬT QUAN TRỌNG: Lưu toàn bộ Mảng Roles xuống LocalStorage
          if (this.user.roles && Array.isArray(this.user.roles)) {
            this.savedRoles = this.user.roles;
            localStorage.setItem("userRoles", JSON.stringify(this.user.roles));
          } else {
            this.savedRoles = [];
            localStorage.removeItem("userRoles");
          }
        } else {
          console.warn("Backend trả về thành công nhưng thiếu dữ liệu User!");
          this.user = null;
        }

        if (resPerm.code === 1000 && resPerm.result) {
          this.permissions = resPerm.result;
        }
      } catch (error: any) {
        if (error.response && error.response.status === 401) {
          console.warn("Token hết hạn. Đang logout...");
          await this.logout();
        } else {
          console.error("Lỗi khi lấy profile:", error);
        }
      }
    },
    
    async fetchMyPermissions() {
      try {
        const res = await request.get<any, ApiResponse<string[]>>(
          "/auth/me/permissions",
        );

        if (res.code === 1000) {
          this.permissions = res.result;
        }
      } catch (error) {
        console.error("Lỗi lấy permissions:", error);
      }
    },

    // =================================================================
    // 3. LOGOUT
    // =================================================================
    async logout() {
      const appStore = useAppStore();
      try {
        if (this.accessToken) {
          await request.post("/auth/logout", { token: this.accessToken });
        }
        appStore.notifySuccess("Đã đăng xuất.");
      } catch (error) {
        console.warn("Logout API lỗi nhẹ, vẫn tiếp tục clear storage");
      } finally {
        this.user = null;
        this.permissions = [];
        this.accessToken = "";
        this.refreshToken = "";
        
        // 🔥 CẬP NHẬT: Clear mảng savedRoles
        this.savedRoles = [];

        localStorage.removeItem("accessToken");
        localStorage.removeItem("refreshToken");
        
        // 🔥 CẬP NHẬT: Xóa đúng Key mới (và xóa luôn key cũ cho sạch rác)
        localStorage.removeItem("userRoles"); 
        localStorage.removeItem("userRole"); 
      }
    },

    // =================================================================
    // 4. LOGIN VỚI GOOGLE
    // =================================================================
    async loginWithGoogle(token: string, invitationToken?: string) {
      const appStore = useAppStore();
      appStore.startLoading();

      try {
        const payload: SocialLoginPayload = {
          provider: "google",
          token: token,
          role: "STUDENT",
          invitationToken: invitationToken || null 
        };

        const res = await request.post<any, ApiResponse<any>>(
          "/auth/social-login",
          payload,
        );

        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;

          localStorage.setItem("accessToken", this.accessToken);
          localStorage.setItem("refreshToken", this.refreshToken);

          await this.fetchUserProfile();
          appStore.notifySuccess("Đăng nhập Google thành công!");
        }
        return res;
      } catch (error: any) {
        const msg = error.response?.data?.message || "Lỗi kết nối Google.";
        appStore.notifyError(msg);
        throw error;
      } finally {
        this.isLoading = false;
        appStore.stopLoading();
      }
    },
    // =================================================================
    // 5. ĐĂNG KÝ CỘNG TÁC VIÊN (AFFILIATE)
    // =================================================================
    async resolveReferralCode(refCode: string) {
      try {
        const res = await request.get<any, ApiResponse<any>>("/tracking/resolve", { 
          params: { ref: refCode } 
        });
        if (res.code === 1000) {
          return res.result;
        }
        return null;
      } catch (error) {
        console.error("Lỗi khi kiểm tra mã giới thiệu:", error);
        return null;
      }
    },

    async registerAffiliate(payload: any) {
      const appStore = useAppStore();
      try {
        const res = await request.post<any, ApiResponse<any>>("/auth/register/affiliate", payload);
        if (res.code === 1000) {
          appStore.notifySuccess("🎉 Đăng ký thành công! Chào mừng bạn gia nhập mạng lưới đối tác.");
          return true;
        }
        return false;
      } catch (error: any) {
        const msg = error.response?.data?.message || "Có lỗi xảy ra khi đăng ký!";
        appStore.notifyError(msg);
        throw error;
      }
    }
  },
});

export const authApi = {
  getAllRolesAndPermissions() {
    return request.get("/admin/roles", {
      params: { includePermissions: true },
    });
  },
};