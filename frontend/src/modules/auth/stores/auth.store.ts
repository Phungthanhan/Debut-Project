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
  invitationToken?: string | null; // ✅ Thêm trường này
}

// --- 2. DEFINE STORE ---

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as UserProfile | null,
    accessToken: localStorage.getItem("accessToken") || "",
    refreshToken: localStorage.getItem("refreshToken") || "",
    savedRole: localStorage.getItem("userRole") || "",
    permissions: [] as string[],
    isLoading: false,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,

    isStudent: (state) => {
      if (state.user?.roles) return state.user.roles.includes("STUDENT");
      return state.savedRole === "STUDENT";
    },

    isInstructor: (state) => {
      if (state.user?.roles) return state.user.roles.includes("INSTRUCTOR");
      return state.savedRole === "INSTRUCTOR";
    },

    isAdmin: (state) => {
      if (state.user?.roles)
        return state.user.roles.some((r) =>
          ["SUPER_ADMIN", "OFFICE_ADMIN"].includes(r),
        );
      return ["SUPER_ADMIN", "OFFICE_ADMIN"].includes(state.savedRole);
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
        return;
      }

      try {
        const [resProfile, resPerm] = await Promise.all([
          request.get<any, ApiResponse<UserProfile>>("/users/me"),
          request.get<any, ApiResponse<string[]>>("/users/user/permissions"),
        ]);

        if (resProfile.code === 1000 && resProfile.result) {
          this.user = resProfile.result;

          if (this.user.roles && this.user.roles.length > 0) {
            const primaryRole = this.user.roles[0] || "";
            this.savedRole = primaryRole;
            localStorage.setItem("userRole", primaryRole);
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
        this.savedRole = "";

        localStorage.removeItem("accessToken");
        localStorage.removeItem("refreshToken");
        localStorage.removeItem("userRole");
      }
    },

    // =================================================================
    // 4. LOGIN VỚI GOOGLE
    // =================================================================
    // ✅ Cập nhật: Thêm tham số invitationToken (optional)
    async loginWithGoogle(token: string, invitationToken?: string) {
      const appStore = useAppStore();
      appStore.startLoading();

      try {
        const payload: SocialLoginPayload = {
          provider: "google",
          token: token,
          role: "STUDENT",
          invitationToken: invitationToken || null // Gửi token lời mời nếu có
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
  },
});

export const authApi = {
  getAllRolesAndPermissions() {
    return request.get("/admin/roles", {
      params: { includePermissions: true },
    });
  },
};