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

// 3. Define Routes Tổng
const routes: RouteRecordRaw[] = [
  // --- A. Nhóm Auth (Đã bao gồm Layout trong file con) ---
  ...authRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/admin/pages/AcceptInvitation.vue"),
    meta: { 
      title: "Kích hoạt tài khoản", 
      requiresAuth: false // Cho phép truy cập không cần đăng nhập
    },
  },

  // --- B. Nhóm Main (Gom các module dùng chung MainLayout vào đây) ---
  {
    path: "/",
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: "",
        name: "dashboard",
        component: () => import("@/modules/DashboardView.vue"),
        meta: { title: "Tổng quan" },
      },
      ...userRoutes,
      ...lecturerRoutes,
      ...adminRoutes,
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

// --- 4. Guards ---
router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string) + " - GoalIn" || "GoalIn Education";

  const authStore = useAuthStore();

  if (authStore.accessToken && !authStore.user) {
    try {
      await authStore.fetchUserProfile();
    } catch (error) {
      console.error("Token không hợp lệ hoặc hết hạn");
      await authStore.logout();
      return next({ name: "login" });
    }
  }

  const isAuthenticated = authStore.isAuthenticated;
  const userRoles = authStore.user?.roles || []; 

  // --- LOGIC CHECK QUYỀN ---

  // Case 1: Trang yêu cầu login mà chưa login
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: "login" });
  }
  // Case 2: Đã login mà cố vào trang login/register -> Đẩy về Dashboard
  else if (to.path.startsWith("/auth") && isAuthenticated) {
    next({ name: "dashboard" });
  }
  // Case 3: Check Quyền (Role)
  else if (to.meta.role) {
    if (userRoles.includes('SUPER_ADMIN')) {
        next();
        return;
    }
    const requiredRole = to.meta.role as string;
    
    if (!userRoles.includes(requiredRole)) {
      alert("Bạn không có quyền truy cập trang này!");
      next({ name: "dashboard" });
    } else {
      next(); 
    }
  }
  // Case 4: Hợp lệ -> Cho qua
  else {
    next();
  }
});

export default router;