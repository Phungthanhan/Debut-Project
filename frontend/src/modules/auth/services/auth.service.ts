// auth.service.ts
import request from '@/shared/services/request';

// --- ĐỊNH NGHĨA TYPES (Di chuyển sang đây để dùng chung) ---

export interface UserProfile {
  id: number;
  email: string;
  fullName: string;
  status: 'active' | 'suspended' | 'deleted';
  roles: string[];
  // mục đích để lấy avatar
  avatar: string;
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
    // sửa lại api này để lấy avatar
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
}

export default new AuthService();