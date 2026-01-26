// File: src/api/auth.api.ts
import request from '@/modules/auth/utils/request'; // Hoặc đường dẫn tới file axios instance của bạn

export const authApi = {
  // --- Các hàm cũ bạn đã có (giữ nguyên) ---
  login(data: any) {
    return request.post('/auth/login', data);
  },
  
  loginSocial(data: { token: string; role?: string }) {
    return request.post('/auth/social-login', data);
  },

  registerStudent(data: any) {
    return request.post('/auth/register/student', data);
  },

  registerInstructor(data: any) {
    return request.post('/auth/register/instructor', data);
  },

  logout(data: { token: string }) {
    return request.post('/auth/logout', data);
  },

  getMyInfo() {
    return request.get('/users/my-info');
  },
  
  forgotPassword(email: string) {
    return request.post('/auth/forgot-password', { email });
  },

  // --- 👇 BỔ SUNG HÀM CÒN THIẾU Ở ĐÂY 👇 ---
  getMyPermissions() {
    // Cũ (Sai): return request.get('/auth/me/permissions');
    
    // Mới (Đúng): Gọi vào API Admin lấy roles
    return request.get('/admin/users/roles', {
        params: { includePermissions: true }
    });
  }
};