import { defineStore } from "pinia";
import request from "@/modules/auth/utils/request";
import { useAppStore } from "@/stores/app.store"; // ✅ Import AppStore để thông báo

// --- 1. ĐỊNH NGHĨA KIỂU DỮ LIỆU (TYPES) ---

export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  status: "active" | "suspended" | "deleted";
  roles: string[];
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
}

// --- 2. DEFINE STORE ---

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null as UserProfile | null,
    accessToken: localStorage.getItem("accessToken") || "",
    refreshToken: localStorage.getItem("refreshToken") || "",
    savedRole: localStorage.getItem("userRole") || "",

    // ✅ MỚI: Lưu danh sách quyền cụ thể (VD: ['USER_CREATE', 'COURSE_VIEW'])
    permissions: [] as string[],

    isLoading: false,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,

    // Kiểm tra Role (dựa trên Role lớn)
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

    // ✅ MỚI: Kiểm tra Permission cụ thể (dùng cho v-if trên UI)
    // Cách dùng: authStore.hasPermission('USER_DELETE')
    hasPermission: (state) => (permissionCode: string) => {
      return state.permissions.includes(permissionCode);
    },
  },

  actions: {
    // =================================================================
    // 1. LOGIN (LOCAL)
    // =================================================================
    async login(payload: LoginPayload) {
      const appStore = useAppStore(); // Khởi tạo để bắn thông báo
      this.isLoading = true;

      try {
        const res = await request.post<any, ApiResponse<AuthResult>>(
          "/api/v1/auth/login",
          payload,
        );
        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;

          localStorage.setItem("accessToken", this.accessToken);
          localStorage.setItem("refreshToken", this.refreshToken);

          // Lấy thông tin User và Permission ngay sau khi có Token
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
    // 2. FETCH USER PROFILE & PERMISSIONS (QUAN TRỌNG)
    // =================================================================
    async fetchUserProfile() {
      // Nếu không có token thì thôi
      if (!this.accessToken) {
        this.user = null;
        this.permissions = [];
        return;
      }

      try {
        // ✅ Gọi song song 2 API: Lấy Profile và Lấy Permissions
        // API 1: /users/me (Thông tin chung)
        // API 2: /users/user/permissions (Danh sách quyền - Bạn vừa tạo ở Controller)

        const [resProfile, resPerm] = await Promise.all([
          request.get<any, ApiResponse<UserProfile>>("/users/me"),
          request.get<any, ApiResponse<string[]>>("/users/user/permissions"),
        ]);

        // 1. Xử lý Profile
        if (resProfile.code === 1000 && resProfile.result) {
          this.user = resProfile.result;

          // Lưu role chính để dùng khi refresh trang
          if (this.user.roles && this.user.roles.length > 0) {
            const primaryRole = this.user.roles[0] || "";
            this.savedRole = primaryRole;
            localStorage.setItem("userRole", primaryRole);
          }
        } else {
          console.warn("Backend trả về thành công nhưng thiếu dữ liệu User!");
          this.user = null;
        }

        // 2. Xử lý Permissions
        if (resPerm.code === 1000 && resPerm.result) {
          this.permissions = resPerm.result;
          // console.log(">>> Quyền hiện tại của User:", this.permissions);
        }
      } catch (error: any) {
        // Xử lý riêng lỗi 401 (Token hết hạn)
        if (error.response && error.response.status === 401) {
          console.warn("Token hết hạn. Đang logout...");
          await this.logout();
        } else {
          console.error("Lỗi khi lấy profile:", error);
          // Không set null user ở đây để tránh flicker giao diện nếu mạng lag nhẹ
        }
      }
    },
    async fetchMyPermissions() {
      try {
        // Lưu ý: Thêm Generic <any, ApiResponse<string[]>> để TS hiểu kiểu trả về
        const res = await request.get<any, ApiResponse<string[]>>(
          "/auth/me/permissions",
        );

        if (res.code === 1000) {
          this.permissions = res.result; // Lưu vào state permissions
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
        // Clear toàn bộ State
        this.user = null;
        this.permissions = [];
        this.accessToken = "";
        this.refreshToken = "";
        this.savedRole = "";

        // Clear Storage
        localStorage.removeItem("accessToken");
        localStorage.removeItem("refreshToken");
        localStorage.removeItem("userRole");

        // Redirect về login (Tuỳ logic router của bạn)
        // window.location.href = '/login';
      }
    },

    // =================================================================
    // 4. LOGIN VỚI GOOGLE
    // =================================================================
    async loginWithGoogle(token: string) {
      const appStore = useAppStore();
      appStore.startLoading(); // Dùng loading toàn màn hình cho social login

      try {
        const payload: SocialLoginPayload = {
          provider: "google",
          token: token,
          role: "STUDENT",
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

// --- 3. EXPORT CÁC API KHÁC (NẾU CẦN) ---
export const authApi = {
  // Giữ lại hàm này nếu bạn muốn gọi nhanh ở nơi khác mà không qua Store
  getAllRolesAndPermissions() {
    return request.get("/admin/roles", {
      params: { includePermissions: true },
    });
  },
};
