import { defineStore } from 'pinia';
import { useAppStore } from '@/stores/app.store'; // Import Store tổng
import AuthService, { 
  type LoginPayload, 
  type SocialLoginPayload, 
  type UserProfile 
} from '../services/auth.service';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as UserProfile | null,
    accessToken: localStorage.getItem('accessToken') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    
    // Role dự phòng
    savedRole: localStorage.getItem('userRole') || '',
    
    // Loading cục bộ (chỉ dùng cho nút bấm Đăng nhập)
    isLoading: false, 
  }),

  getters: {
    isAuthenticated: (state) => !!state.accessToken,
    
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
      const appStore = useAppStore(); // Khởi tạo AppStore
      this.isLoading = true; // Bật loading nút bấm

      try {
        const res = await AuthService.login(payload);

        if (res.code === 1000) {
          // Lưu token
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;
          localStorage.setItem('accessToken', this.accessToken);
          localStorage.setItem('refreshToken', this.refreshToken);

          // Lấy thông tin user
          await this.fetchUserProfile();

          // Thông báo thành công qua AppStore
          appStore.notifySuccess('Đăng nhập thành công!');
        }
        
        return res;
      } catch (error: any) {
        // Thông báo lỗi qua AppStore
        const msg = error.response?.data?.message || 'Đăng nhập thất bại, vui lòng thử lại.';
        appStore.notifyError(msg);
        throw error;
      } finally {
        this.isLoading = false; // Tắt loading nút bấm
      }
    },

    // 2. GET USER INFO
    async fetchUserProfile() {
      try {
        if (!this.accessToken) return;

        const res = await AuthService.getMe();
        
        if (res.code === 1000) {
          this.user = res.result;

          // Cập nhật role vào LocalStorage
          if (this.user.roles && this.user.roles.length > 0) {
            const primaryRole = this.user.roles[0] || '';
            this.savedRole = primaryRole;
            localStorage.setItem('userRole', primaryRole);
          }
        }
      } catch (error) {
        console.error('Lỗi ngầm (silent) khi lấy profile:', error);
        // Không cần notify lỗi ở đây để tránh spam thông báo mỗi khi F5
      }
    },

    // 3. LOGOUT
    async logout() {
      const appStore = useAppStore();
      try {
        if (this.accessToken) {
            await AuthService.logout(this.accessToken);
        }
        appStore.notifySuccess('Đã đăng xuất.');
      } catch (error) {
        console.warn('Logout API error', error);
      } finally {
        // Reset State & Storage
        this.user = null;
        this.accessToken = '';
        this.refreshToken = '';
        this.savedRole = '';

        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        localStorage.removeItem('userRole');
        
        // Có thể redirect về trang login tại đây hoặc ở component
      }
    },

    // 4. LOGIN VỚI GOOGLE
    async loginWithGoogle(token: string) {
      const appStore = useAppStore();
      
      // Dùng Global Loading vì quá trình này chuyển hướng phức tạp hơn
      appStore.startLoading(); 

      try {
        const payload: SocialLoginPayload = {
          provider: 'google',
          token: token, 
          role: 'STUDENT' // Hoặc lấy từ UI
        };

        const res = await AuthService.loginSocial(payload);

        if (res.code === 1000) {
          this.accessToken = res.result.accessToken;
          this.refreshToken = res.result.refreshToken;
          
          localStorage.setItem('accessToken', this.accessToken);
          localStorage.setItem('refreshToken', this.refreshToken);

          await this.fetchUserProfile();
          
          appStore.notifySuccess('Đăng nhập Google thành công!');
        }
        return res;
      } catch (error: any) {
        const msg = error.response?.data?.message || 'Lỗi kết nối Google.';
        appStore.notifyError(msg);
        throw error;
      } finally {
        appStore.stopLoading(); // Tắt Global Loading
      }
    }
  }
});