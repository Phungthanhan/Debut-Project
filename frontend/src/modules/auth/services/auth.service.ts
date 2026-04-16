// auth.service.ts
import request from '@/shared/services/request';

// --- ĐỊNH NGHĨA TYPES (Di chuyển sang đây để dùng chung) ---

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

export interface AuthResult {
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
  role?: string;    // 'STUDENT' | 'INSTRUCTOR'
}

// --- SERVICE CLASS ---

class AuthService {
  // 1. API Login thường
  login(payload: LoginPayload) {
    return request.post<any, ApiResponse<AuthResult>>('/auth/login', payload);
  }

  // 2. API Lấy thông tin User
  getMe() {
    return request.get<any, ApiResponse<UserProfile>>('/users/me');
  }

  // 3. API Logout
  logout(token: string) {
    return request.post('/auth/logout', { token });
  }

  // 4. API Login Google
  loginSocial(payload: SocialLoginPayload) {
    return request.post<any, ApiResponse<any>>('/auth/social-login', payload);
  }

  // Lấy thông tin người giới thiệu từ Mã (Để hiển thị tên cho oai)
  resolveReferralCode(refCode: string) {
    return request.get(`/tracking/resolve`, { params: { ref: refCode } });
  }

  // Đăng ký Cộng tác viên
  registerAffiliate(payload: any) {
    return request.post('/auth/register/affiliate', payload);
  }
}

export default new AuthService();