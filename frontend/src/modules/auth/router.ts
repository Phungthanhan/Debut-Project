// src/modules/auth/router.ts
import type { RouteRecordRaw } from 'vue-router';
import AuthLayout from '@/layouts/AuthLayout.vue';

const authRoutes: RouteRecordRaw[] = [
  {
    path: '/auth',
    component: AuthLayout,
    redirect: '/auth/login',
    children: [
      {
        path: 'login', // Tự động nối thành /auth/login
        name: 'login',
        component: () => import('./pages/LoginView.vue'),
        meta: { title: 'Đăng nhập', requiresAuth: false } // Rào thêm cái này cho chắc cốp
      },
      {
        path: 'register/student', // Tự động nối thành /auth/register/student
        name: 'register-student',
        component: () => import('./pages/RegisterStudentView.vue'),
        meta: { title: 'Đăng ký Học viên', requiresAuth: false }
      },
      {
        path: 'register/instructor', // Tự động nối thành /auth/register/instructor
        name: 'register-instructor',
        component: () => import('./pages/RegisterInstructorView.vue'),
        meta: { title: 'Đăng ký Giảng viên', requiresAuth: false }
      },
      {
        path: 'forgot-password', 
        name: 'forgot-password',
        component: () => import('./pages/ForgotPasswordView.vue'),
        meta: { title: 'Quên mật khẩu', requiresAuth: false }
      },
      {
        path: 'reset-password',
        name: 'reset-password',
        component: () => import('./pages/ResetPasswordView.vue'),
        meta: { title: 'Đặt lại mật khẩu', requiresAuth: false }
      },
      {
        // ĐÃ SỬA: Bỏ chữ /auth/ ở đầu để nó ngoan ngoãn nối với thẻ cha
        path: 'register-affiliate', // Tự động nối thành /auth/register-affiliate
        name: 'affiliate-register',
        // ĐÃ SỬA: Dùng import tương đối cho gọn và giống đội hình bên trên
        component: () => import('./pages/AffiliateRegisterPage.vue'), 
        meta: { title: 'Đăng ký Đối tác', requiresAuth: false },
      },
      
    ]
  }
];

export default authRoutes;