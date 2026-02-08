import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

// 1. IMPORT LAYOUTS
import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue"; // Layout mới cho người dùng
const AdminLayout = () => import("@/layouts/AdminLayout.vue"); 

// 2. IMPORT ROUTES CON
import authRoutes from "@/modules/auth/router";
import userRoutes from "@/modules/user/router";
import lecturerRoutes from "@/modules/lecturer_profiles/router";
import adminRoutes from "@/modules/user_management/router";
import superAdminRoutes from '@/modules/system_governance/router';
import { enrollmentRoutes } from '@/modules/enrollment/router'; // Import routes vừa sửa
import adminPromotionRoutes from '@/modules/promotion/router';
const NotFoundView = () => import("@/modules/NotFoundView.vue");

// =============================================================================
// 3. DEFINE ROUTES
// =============================================================================
const routes: RouteRecordRaw[] = [
  // --- A. Nhóm Auth (Giữ nguyên) ---
  ...authRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: { title: "Kích hoạt tài khoản", requiresAuth: false },
  },

  // --- B. USER PORTAL (KHU VỰC NGƯỜI DÙNG) ---
  // Định nghĩa một nhánh riêng dùng UserLayout
  // Tất cả đường dẫn bắt đầu bằng /enrollment sẽ đi qua Layout này
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true },
    children: [
      // Nhúng toàn bộ routes của enrollment vào đây
      ...enrollmentRoutes
    ]
  },

  // --- C. INTERNAL SYSTEM (MainLayout cũ) ---
  // Tôi giữ nguyên cấu trúc này của bạn, CHỈ BỎ enrollmentRoutes ra khỏi đây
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
      ...superAdminRoutes, // Bạn đang để ở đây thì tôi giữ nguyên (dù bạn có define riêng ở dưới)
      ...adminPromotionRoutes,
    ],
  },

  // --- D. Super Admin Layout (Giữ nguyên) ---
  {
    path: '/super-admin',
    component: AdminLayout,
    meta: { 
      requiresAuth: true, 
      roles: ['SUPER_ADMIN'] 
    },
    children: [
      ...superAdminRoutes
    ],
  },

  // --- E. Catch All (404) ---
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: NotFoundView,
    meta: { title: "Không tìm thấy trang" },
  },
];

// =============================================================================
// 4. CREATE ROUTER
// =============================================================================
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 };
  },
});

// Guards (Giữ nguyên logic của bạn)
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

  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: "login" });
  } else if (to.path.startsWith("/auth") && isAuthenticated) {
    next({ name: "dashboard" });
  } else if (to.meta.role) {
    if (userRoles.includes("SUPER_ADMIN")) {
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
  } else {
    next();
  }
});

export default router;