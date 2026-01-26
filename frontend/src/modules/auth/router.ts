// src/modules/auth/router.ts
import type { RouteRecordRaw } from "vue-router";

// 1. Import Layout
import AuthLayout from "@/layouts/AuthLayout.vue";

// 2. Define Routes
const authRoutes: RouteRecordRaw[] = [
  {
    path: "/auth",
    component: AuthLayout,
    redirect: "/auth/login",
    children: [
      {
        path: "login",
        name: "login",
        component: () => import("./pages/LoginView.vue"), // Import relative cho gọn
        meta: { title: "Đăng nhập" },
      },
      {
        path: "register/student",
        name: "register-student",
        component: () => import("./pages/RegisterStudentView.vue"),
        meta: { title: "Đăng ký Học viên" },
      },
      {
        path: "register/instructor",
        name: "register-instructor",
        component: () => import("./pages/RegisterInstructorView.vue"),
        meta: { title: "Đăng ký Giảng viên" },
      },
      {
        path: "forgot-password",
        name: "forgot-password",
        component: () => import("./pages/ForgotPasswordView.vue"),
        meta: { title: "Quên mật khẩu" },
      },
      {
        path: "reset-password",
        name: "reset-password",
        component: () => import("./pages/ResetPasswordView.vue"),
        meta: { title: "Đặt lại mật khẩu" },
      },
      {
        path: "/invite/accept",
        name: "AcceptInvitation",
        component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
        meta: {
          title: "Kích hoạt tài khoản",
          layout: "empty", 
        },
      },
    ],
  },
];

export default authRoutes;
