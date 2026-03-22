import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

import discManagerRoutes from "@/modules/disc_manager/router"; // Đổi tên biến cho rõ nghĩa là quản lý
import discTestRoutes from "@/modules/disc_test/router"; // Module Client làm bài
import operatingRoutes from "@/modules/operator/router";
import classPrepRoutes from "@/modules/class_preparation/router";
import coachingRoutes from "@/modules/coaching_group/router";
// 1. LAYOUTS
import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import InternalLayout from "@/layouts/InternalLayout.vue"; // Layout CRM mới
const AdminLayout = () => import("@/layouts/AdminLayout.vue"); // Layout Super Admin
const NotFoundView = () => import("@/modules/NotFoundView.vue");

// 2. MODULE ROUTES
import authRoutes from "@/modules/auth/router";
import userRoutes from "@/modules/user/router";
import lecturerRoutes from "@/modules/lecturer_profiles/router";
import adminRoutes from "@/modules/user_management/router";
import superAdminRoutes from "@/modules/system_governance/router";
import { enrollmentRoutes } from "@/modules/enrollment/router";
import adminPromotionRoutes from "@/modules/promotion/router";
import teachingRoutes from "@/modules/teaching_management/router";
import interactionRoutes from "@/modules/interaction_feedback/router";
import workshopRoutes from "@/modules/workshop_management/router";
import classServiceRoutes from "@/modules/class_service_management/router";
import adminFinanceRoutes, {
  studentFinanceRoutes,
} from "@/modules/finance/router";
import { crmAdminRoutes, crmPortalRoutes } from "@/modules/crm/router";
// Import Referral Routes
import {
  userReferralRoutes,
  internalReferralRoutes,
} from "@/modules/referral/router";

// 3. DEFINE ROUTES
const instructorRoutes: RouteRecordRaw = {
  path: "/instructor",
  component: () => import("@/layouts/InstructorLayout.vue"),
  meta: { requiresAuth: true, roles: ["INSTRUCTOR", "SUPER_ADMIN"] },
  children: [
    {
      path: "dashboard",
      name: "InstructorDashboard",
      component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      meta: { title: "Tổng quan Giảng viên" },
    },
    {
      path: "schedule",
      name: "InstructorSchedule",
      component: () =>
        import("@/modules/class_preparation/pages/TeachingSchedulePage.vue"),
      meta: { title: "Lịch giảng dạy" },
    },
    {
      path: "classes",
      component: () =>
        import("@/modules/class_service_management/pages/ClassList.vue"),
      meta: { title: "Lớp học phụ trách" },
    },
    {
      path: "coaching",
      component: () =>
        import("@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue"),
      meta: { title: "Phiên Coaching 1:1" },
    },
    {
      path: "feedbacks",
      component: () =>
        import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
      meta: { title: "Đánh giá từ học viên" },
    },
  ],
};

const routes: RouteRecordRaw[] = [
  ...authRoutes,
  ...discTestRoutes,

  // Nhóm Admin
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
      {
        path: "admin",
        children: [...classServiceRoutes],
      },
      ...coachingRoutes,

      // Module User
      ...userRoutes,
      ...discManagerRoutes,
      ...operatingRoutes,
      ...classPrepRoutes,
      ...lecturerRoutes,
      ...adminRoutes,
      ...adminPromotionRoutes,
      ...teachingRoutes,
      ...workshopRoutes,
      ...interactionRoutes,
      ...adminFinanceRoutes,
      ...crmAdminRoutes,
    ],
  },
  instructorRoutes,
  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () =>
      import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: { title: "Kích hoạt tài khoản" },
  },
  // super admin
  {
    path: "/super-admin",
    component: AdminLayout,
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
    children: [...superAdminRoutes],
  },
  // --- C. INTERNAL PORTAL (CRM Mới - Staff/Admin/Instructor) ---
  {
    path: "/portal",
    component: InternalLayout,
    meta: {
      requiresAuth: true,
      roles: ["ADMIN", "OFFICE_STAFF", "INSTRUCTOR"],
    },
    children: [
      {
        path: "dashboard",
        name: "PortalDashboard",
        // Nếu chưa có file StaffDashboard, hãy tạo file trống hoặc comment dòng này
        component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      },
      ...internalReferralRoutes,
      ...crmPortalRoutes,
    ],
  },
  // --- D. USER PORTAL (Học sinh) ---
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true },
    children: [
      ...enrollmentRoutes,
      ...userReferralRoutes, // /enrollment/referral
      ...studentFinanceRoutes,
    ],
  },
];

// 4. SETUP ROUTER
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 };
  },
});

// 5. GUARDS (Check quyền Role & Permission)
router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string)
    ? `${to.meta.title} - GoalIn`
    : "GoalIn Education";
  const authStore = useAuthStore();

  // Check Session
  if (authStore.accessToken && !authStore.user) {
    try {
      await authStore.fetchUserProfile();
    } catch (error) {
      await authStore.logout();
      return next({ name: "login" });
    }
  }

  const isAuthenticated = authStore.isAuthenticated;
  const userRoles = authStore.user?.roles || [];
  const userPermissions = authStore.permissions || [];

  // Logic Redirect
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: "login" });
  } else if (to.path.startsWith("/auth") && isAuthenticated) {
    next({ name: "dashboard" });
  } else {
    // 1. Auto bypass nếu là SUPER_ADMIN
    if (userRoles.includes("SUPER_ADMIN")) {
      return next();
    }

    // 2. Check Role (Dành cho các màn hình phân tách theo vai trò như Staff, Instructor)
    if (to.meta.roles) {
      const requiredRoles = to.meta.roles as string[];
      const hasRole = requiredRoles.some((role) => userRoles.includes(role));
      if (!hasRole) {
        alert("Bạn không có vai trò để truy cập trang này!");
        return next({ name: "dashboard" });
      }
    }

    // 3. Check Permissions (Dành cho các module bảo mật cao như Finance, Voucher)
    if (to.meta.permissions) {
      const requiredPermissions = to.meta.permissions as string[];
      const hasPerm = requiredPermissions.some((perm) =>
        userPermissions.includes(perm),
      );
      if (!hasPerm) {
        alert(
          "Bạn không có quyền hạn (Permission) để thực hiện chức năng này!",
        );
        return next({ name: "dashboard" });
      }
    }

    // Nếu qua được hết các chốt chặn -> Cho phép vào
    next();
  }
});

export default router;
