import type { RouteRecordRaw } from "vue-router";

// 1. Tuyến đường cho Admin / Staff
export const adminProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", 
    name: "AdminProfile",
    component: () => import("@/modules/Profiles_roles/pages/GenericProfile.vue"), 
    meta: { title: "Hồ sơ Quản trị" },
  },
  {
    path: 'change-password',
    name: 'admin-change-password', // 🌟 Đổi tên thành admin-change-password
    component: () => import('./pages/ChangePasswordView.vue'),
    meta: { title: 'Đổi mật khẩu', requiresAuth: true }
  }
];

// 2. Tuyến đường cho Giảng viên
export const instructorProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", 
    name: "InstructorProfile",
    component: () => import("@/modules/Profiles_roles/pages/InstructorProfiles.vue"),
    meta: { title: "Hồ sơ Giảng viên", role: 'INSTRUCTOR' },
  },
  {
    path: 'change-password',
    name: 'instructor-change-password', // 🌟 Thêm route cho Giảng viên
    component: () => import('./pages/ChangePasswordView.vue'),
    meta: { title: 'Đổi mật khẩu', requiresAuth: true, role: 'INSTRUCTOR' }
  }
];

// 3. Tuyến đường cho Học viên
export const studentProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", 
    name: "StudentProfile",
    component: () => import("@/modules/Profiles_roles/pages/StudentProfile.vue"), 
    meta: { title: "Hồ sơ Học viên", role: 'STUDENT' },
  },
  {
    path: 'change-password',
    name: 'student-change-password', // 🌟 Thêm route cho Học viên
    component: () => import('./pages/ChangePasswordView.vue'),
    meta: { title: 'Đổi mật khẩu', requiresAuth: true, role: 'STUDENT' }
  }
];

const defaultRoutes: RouteRecordRaw[] = [];
export default defaultRoutes;