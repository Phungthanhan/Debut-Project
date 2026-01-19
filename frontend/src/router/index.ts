// src/router/index.ts
import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";
// 1. Import Layout Chính
import MainLayout from "@/layouts/MainLayout.vue";

// 2. Import Router Con
import authRoutes from "@/modules/auth/router";
import userRoutes from "@/modules/user/router";
import lecturerRoutes from "@/modules/lecturer/router";
import adminRoutes from '@/modules/admin/router';
// import discRoutes from '@/modules/disc/router' (Ví dụ cho module Disc sau này)

// 3. Define Routes Tổng
const routes: RouteRecordRaw[] = [
  // --- A. Nhóm Auth (Đã bao gồm Layout trong file con) ---
  ...authRoutes,

  // --- B. Nhóm Main (Gom các module dùng chung MainLayout vào đây) ---
  {
    path: "/",
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      // Dashboard (Thường ít khi tách module, để luôn ở đây cũng được)
      {
        path: "",
        name: "dashboard",
        component: () => import("@/modules/DashboardView.vue"),
        meta: { title: "Tổng quan" },
      },

      // Nối dây module User vào children của MainLayout
      ...userRoutes,
      ...lecturerRoutes,
      ...adminRoutes,
      
      // Nối dây module Disc (Sau này)
      // ...discRoutes
    ],
  },

  // --- C. Catch All (404) ---
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: () => import("@/modules/NotFoundView.vue"),
    meta: { title: "Không tìm thấy trang" },
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 };
  },
});

// --- 4. Guards (Giữ nguyên logic của bạn) ---
router.beforeEach(async (to, from, next) => {
  document.title = `${to.meta.title} - GoalIn` || "GoalIn Education";

  const authStore = useAuthStore();
  // Hoặc nếu chưa dùng store thì lấy tạm localStorage:
  // const isAuthenticated = localStorage.getItem('accessToken')
  // const userRole = localStorage.getItem('userRole') // Bạn cần lưu role khi login

  // Nếu chưa fetch profile thì gọi hàm lấy profile để chắc chắn có Role
  if (authStore.accessToken && !authStore.user) {
    try {
      await authStore.fetchUserProfile();
    } catch (error) {
      // Nếu fetch lỗi (token hết hạn/sai), logout luôn để tránh loop
      console.error("Token không hợp lệ hoặc hết hạn");
      await authStore.logout();
      return next({ name: "login" });
    }
  }
  const isAuthenticated = authStore.isAuthenticated;
  const userRole = authStore.user?.roles?.[0] || authStore.savedRole;

  // --- LOGIC CHECK QUYỀN ---

  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: "login" });
  }
  // Case 2: Đã login mà cố vào trang login/register -> Đẩy về Dashboard
  else if (to.path.startsWith("/auth") && isAuthenticated) {
    next({ name: "dashboard" });
  }
  // Case 3: Check Quyền (Role)
  // Nếu route có yêu cầu role cụ thể và user không có role đó
  else if (to.meta.role && to.meta.role !== userRole) {
    // Ví dụ: Học viên cố vào trang /lecturer/profile
    alert("Bạn không có quyền truy cập trang này!");
    next({ name: "dashboard" });
  }
  // Case 4: Hợp lệ -> Cho qua
  else {
    next();
  }
});

export default router;
