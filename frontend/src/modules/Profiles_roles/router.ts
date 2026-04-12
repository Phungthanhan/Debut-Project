import type { RouteRecordRaw } from "vue-router";

// 1. Tuyến đường cho Admin / Staff
export const adminProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", // Khi ráp vào admin layout sẽ thành: /admin/profile
    name: "AdminProfile",
    component: () => import("@/modules/Profiles_roles/pages/GenericProfile.vue"), // Đảm bảo bạn lưu GenericProfile.vue ở đường dẫn này
    meta: { title: "Hồ sơ Quản trị" },
  }
];

// 2. Tuyến đường cho Giảng viên
export const instructorProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", // Khi ráp vào instructor layout sẽ thành: /instructor/profile
    name: "InstructorProfile",
    component: () => import("@/modules/Profiles_roles/pages/InstructorProfiles.vue"),
    meta: { title: "Hồ sơ Giảng viên", role: 'INSTRUCTOR' },
  }
];

// 3. Tuyến đường cho Học viên
export const studentProfileRoute: RouteRecordRaw[] = [
  {
    path: "profile", // Khi ráp vào enrollment layout sẽ thành: /enrollment/profile
    name: "StudentProfile",
    component: () => import("@/modules/Profiles_roles/pages/StudentProfile.vue"), // Đảm bảo bạn lưu StudentProfile.vue ở đường dẫn này
    meta: { title: "Hồ sơ Học viên", role: 'STUDENT' },
  }
];

// Giữ lại export default rỗng để các file khác lỡ import cũ không bị lỗi
const defaultRoutes: RouteRecordRaw[] = [];
export default defaultRoutes;