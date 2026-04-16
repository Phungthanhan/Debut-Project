// frontend/src/modules/system_governance/stores/auth.ts
import { defineStore } from 'pinia';
import request from '@/shared/services/request';

// --- 1. ĐỊNH NGHĨA KIỂU DỮ LIỆU (TYPES) ---

export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  status: 'active' | 'suspended' | 'deleted';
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
  provider: string; // 'google'
  token: string;    // Access Token từ Google
  role?: string;    // 'STUDENT' | 'INSTRUCTOR' (cho user mới)
}

// --- 2. DEFINE STORE ---

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as UserProfile | null,
    accessToken: localStorage.getItem('accessToken') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    
    // [MỚI] Lưu role dự phòng để xử lý khi F5 trang (tránh bị mất quyền tạm thời)
    savedRole: localStorage.getItem('userRole') || '',
    
    isLoading: false,
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,
    
    // [CẬP NHẬT] Logic check quyền: Ưu tiên User thật, nếu null thì check savedRole
    isStudent: (state) => {
      if (state.user?.roles) return state.user.roles.includes('STUDENT');
      return state.savedRole === 'STUDENT';
    },
    
    isInstructor: (state) => {
      if (state.user?.roles) return state.user.roles.includes('INSTRUCTOR');
      return state.savedRole === 'INSTRUCTOR';
    },
  },

  actions: {
    // 1. LOGIN
    async login(payload: LoginPayload) {
      this.isLoading = true;
      try {
        const res = await request.post<any, ApiResponse<AuthResult>>('/auth/login', payload);

        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;
          
          localStorage.setItem('accessToken', this.accessToken);
          localStorage.setItem('refreshToken', this.refreshToken);

          // Lấy thông tin user ngay để cập nhật state.user và lưu role
          await this.fetchUserProfile();
        }
        
        return res;
      } catch (error) {
        throw error;
      } finally {
        this.isLoading = false;
      }
    },

    // 2. GET USER INFO
    async fetchUserProfile() {
      try {
        if (!this.accessToken) return;

        const res = await request.get<any, ApiResponse<UserProfile>>('/users/me');
        
        if (res.code === 1000) {
          this.user = res.result;

          // [MỚI] Lưu role chính vào LocalStorage ngay khi lấy được thông tin
          if (this.user.roles && this.user.roles.length > 0) {
                const primaryRole = this.user.roles[0] || ''; 
    
                this.savedRole = primaryRole;
                localStorage.setItem('userRole', primaryRole);
          }
        }
      } catch (error) {
        console.error('Lỗi lấy thông tin user:', error);
        // Nếu token lỗi nặng (401) thì logout luôn (Request interceptor đã xử lý, nhưng thêm cho chắc)
      }
    },

    // 3. LOGOUT
    async logout() {
      try {
        await request.post('/auth/logout', { token: this.accessToken });
      } catch (error) {
        console.warn('Logout API lỗi nhẹ, vẫn tiếp tục clear storage');
      } finally {
        // Reset State
        this.user = null;
        this.accessToken = '';
        this.refreshToken = '';
        this.savedRole = ''; // [MỚI] Reset role

        // Clear Storage
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        localStorage.removeItem('userRole'); // [MỚI] Xóa role
        
        // Chuyển hướng (nếu cần thiết thực hiện tại component hoặc router)
      }
    },
    // [MỚI] LOGIN VỚI GOOGLE
    async loginWithGoogle(token: string) {
      this.isLoading = true;
      try {
        // Payload gửi lên Backend theo đúng tài liệu API 1.2
        const payload: SocialLoginPayload = {
          provider: 'google',
          token: token, 
          role: 'STUDENT' // Mặc định là Student, hoặc bạn có thể làm UI cho user chọn trước
        };

        const res = await request.post<any, ApiResponse<any>>('/auth/social-login', payload);

        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;
          
          localStorage.setItem('accessToken', this.accessToken);
          localStorage.setItem('refreshToken', this.refreshToken);

          await this.fetchUserProfile();
        }
        return res;
      } catch (error) {
        throw error;
      } finally {
        this.isLoading = false;
      }
    }
  }
});