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
import lecturerRoutes from "@/modules/lecturer_profiles/router";
import adminRoutes from "@/modules/user_management/router";

// A. Auth & User Views (User thường)
// Nếu auth module chưa có router riêng, ta import view trực tiếp ở đây
// Giả sử LoginView nằm trong modules/auth/pages/LoginView.vue (Kiểm tra lại đường dẫn thực tế của bạn)
// Folder 'user' nằm ở src/user chứ không phải src/modules/user
const UserDashboardView = () => import("@/modules/DashboardView.vue");

// NotFoundView cũng nằm trong folder user (theo ảnh bạn gửi)
const NotFoundView = () => import("@/modules/NotFoundView.vue");

// Tạm thời dùng Dashboard của user cho Admin luôn (hoặc trỏ về file Dashboard riêng nếu bạn tạo rồi)
const AdminDashboard = () => import("@/layouts/AdminLayout.vue");

const LoginView = () => import('@/modules/auth/pages/LoginView.vue')
const AdminUserView = () => import('@/modules/system_governance/pages/AdminUserView.vue')
const RolePermissionView = () => import('@/modules/system_governance/pages/RolePermissionView.vue')
const AuditLogView = () => import('@/modules/system_governance/pages/AuditLogView.vue')
const SystemConfigView = () => import('@/modules/system_governance/pages/SystemConfigView.vue')
const ReferralView = () => import('@/modules/system_governance/pages/ReferralView.vue')


// =============================================================================
// 3. DEFINE ROUTES
// =============================================================================
const routes: RouteRecordRaw[] = [
  // --- A. Nhóm Auth (Đã bao gồm Layout trong file con) ---
  ...authRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: {
      title: "Kích hoạt tài khoản",
      requiresAuth: false,
    },
  },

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
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: NotFoundView,
        meta: { title: 'Không tìm thấy trang' }
    },
  // --- B. Nhóm Main (Gom các module dùng chung MainLayout vào đây) ---
  
  // --- C. Catch All (404) ---
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: () => import("@/modules/NotFoundView.vue"),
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

// --- 4. Guards ---
router.beforeEach(async (to, from, next) => {
  document.title =
    (to.meta.title as string) + " - GoalIn" || "GoalIn Education";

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
  }
  // Case 4: Hợp lệ -> Cho qua
  else {
    next();
  }
});

export default router;
