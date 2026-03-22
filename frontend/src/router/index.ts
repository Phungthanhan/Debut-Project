// src/router/index.ts
import {
  createRouter,
  createWebHistory,
  type RouteRecordRaw,
} from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

// =============================================================================
// 1. IMPORT LAYOUTS
// =============================================================================
import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import InternalLayout from "@/layouts/InternalLayout.vue"; // Layout CRM mới
import AdminLayout from "@/layouts/AdminLayout.vue"; // Layout Super Admin
import PublicLayout from "@/modules/public_pages/components/PublicLayout.vue"; // 🌟 THÊM DÒNG NÀY
const NotFoundView = () => import("@/modules/NotFoundView.vue");

// [MỚI TỪ FILE 1] Import HomePage
import HomePage from "@/modules/public_pages/pages/HomePage.vue";
// 🌟 THÊM DÒNG NÀY: Import giao diện Dark Mode mới của bạn
import GoalinDarkHome from "@/modules/public_pages/pages/GoalinDarkHome.vue"; 
// (Lưu ý: Đảm bảo đường dẫn import khớp với nơi bạn vừa lưu file mới nhé)

// =============================================================================
// 2. IMPORT MODULE ROUTES (Gộp từ cả 2 File)
// =============================================================================
import authRoutes from "@/modules/auth/router";
import userRoutes from "@/modules/user/router";
import lecturerRoutes from "@/modules/lecturer_profiles/router";
import adminRoutes from "@/modules/user_management/router";
import superAdminRoutes from "@/modules/system_governance/router";
import publicRoutes from "@/modules/public_pages/router";
import systemRoutes from "@/modules/system_pages/router"; 

import discManagerRoutes from "@/modules/disc_manager/router"; 
import discTestRoutes from "@/modules/disc_test/router"; 
import operatingRoutes from "@/modules/operator/router";
import classPrepRoutes from "@/modules/class_preparation/router";
import coachingRoutes from "@/modules/coaching_group/router";
import { enrollmentRoutes } from "@/modules/enrollment/router";
import adminPromotionRoutes from "@/modules/promotion/router";
import teachingRoutes from "@/modules/teaching_management/router";
import interactionRoutes from "@/modules/interaction_feedback/router";
import workshopRoutes from "@/modules/workshop_management/router";
import classServiceRoutes from "@/modules/class_service_management/router";
import adminFinanceRoutes from "@/modules/finance/router";
import { internalReferralRoutes } from "@/modules/referral/router";

const instructorRoutes: RouteRecordRaw = {
  path: "/instructor",
  component: () => import("@/layouts/InstructorLayout.vue"),
  meta: { requiresAuth: true, roles: ["INSTRUCTOR", "SUPER_ADMIN"] },
  children: [
    {
      path: "dashboard",
      name: "InstructorDashboard",
      component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      meta: { title: "Tổng quan Giảng viên" }
    },
    {
      path: "schedule",
      name: "InstructorSchedule",
      component: () => import("@/modules/class_preparation/pages/TeachingSchedulePage.vue"),
      meta: { title: "Lịch giảng dạy" }
    },
    {
      path: "classes",
      component: () => import("@/modules/class_service_management/pages/ClassList.vue"),
      meta: { title: "Lớp học phụ trách" }
    },
    {
      path: "coaching",
      component: () => import("@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue"),
      meta: { title: "Phiên Coaching 1:1" }
    },
    {
      path: "feedbacks",
      component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
      meta: { title: "Đánh giá từ học viên" }
    }
  ]
};

// =============================================================================
// 4. MAIN ROUTES ARRAY
// =============================================================================
const routes: RouteRecordRaw[] = [
  
  // --- [TỪ FILE 1] Nhóm trang tĩnh & Trang chủ ---
  {
    path: "/",
    component: PublicLayout, // 🌟 BƯỚC 1: Gọi Layout ra bọc ở ngoài
    meta: { requiresAuth: false },
    children: [
      {
        path: "", // 🌟 BƯỚC 2: Đường dẫn rỗng (Tự động load vào PublicLayout khi truy cập /home_page)
        name: "home",
        component: GoalinDarkHome,
        meta: { 
          title: "Trang chủ Goalin",
          requiresAuth: false 
        },
      }
    ]
  },
  ...publicRoutes,
  ...systemRoutes,

  // --- Nhóm Auth & Client (Gộp 2 file) ---
  ...authRoutes,
  ...discTestRoutes,

  // --- Nhóm Invite ---
  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: {
      title: "Kích hoạt tài khoản",
      requiresAuth: false,
    },
  },


  // --- Nhóm Admin / Main Layout (QUAN TRỌNG: Gộp Module) ---
  {
    path: "/admin", // 🌟 1. Đổi thành /admin để tách biệt với Trang chủ
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: "dashboard", // 🌟 2. Đổi thành "dashboard"
        name: "dashboard",
        component: () => import("@/modules/DashboardView.vue"),
        meta: { title: "Tổng quan" },
      },
      // 🔥 [TỪ FILE 1] Đây là module Notification của bạn
      {
        path: '/notifications',
        name: 'notification-list',
        component: () => import('@/modules/notification/pages/NotificationPage.vue'),
        meta: { title: 'Thông báo của tôi' }
      },
      {
        path: "admin",
        children: [...classServiceRoutes],
      },
      // Gộp tất cả các module con từ cả 2 file
      ...coachingRoutes,
      ...userRoutes,
      ...discManagerRoutes,
      ...operatingRoutes,
      ...classPrepRoutes,
      ...lecturerRoutes,
      ...adminRoutes,
      ...superAdminRoutes, // Thêm từ File 1
      ...adminPromotionRoutes,
      ...teachingRoutes,
      ...workshopRoutes,
      ...interactionRoutes,
      ...adminFinanceRoutes,
    ],
  },

  // --- Instructor Layout ---
  instructorRoutes,

  // --- Super Admin Layout ---
  {
    path: "/super-admin",
    component: AdminLayout,
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
    children: [...superAdminRoutes],
  },

  // --- INTERNAL PORTAL (CRM Mới - Staff/Admin/Instructor) ---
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
        component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      },
      ...internalReferralRoutes,
    ],
  },

  // --- USER PORTAL (Học sinh) ---
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true },
    children: [
      ...enrollmentRoutes,
    ],
  },

  // --- Catch All (404) - [TỪ FILE 1] LUÔN NẰM CUỐI CÙNG ---
  {
    path: "/:pathMatch(.*)*",
    name: "not-found-fallback", 
    component: NotFoundView,
    meta: { title: "Không tìm thấy trang" },
  },
];

// =============================================================================
// 5. SETUP ROUTER
// =============================================================================
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(to, from, savedPosition) {
    return savedPosition || { top: 0 };
  },
});

// =============================================================================
// 6. GUARDS (Bảo vệ đường dẫn)
// =============================================================================
router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string)
    ? `${to.meta.title} - GoalIn`
    : "GoalIn Education";
    
  const authStore = useAuthStore();

  // 1. Phục hồi Session nếu có Token nhưng chưa có thông tin User (khi F5)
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
  const userPermissions = authStore.permissions || []; // Đã sửa lỗi lấy permissions ở bài trước

  // =================================================================
  // 🌟 LOGIC ĐIỀU HƯỚNG THÔNG MINH (ĐÃ FIX LỖI F5)
  // =================================================================
  
  // 1. Chưa đăng nhập mà đòi vào trang yêu cầu bảo mật -> Đuổi ra Login
  if (to.meta.requiresAuth && !isAuthenticated) {
    return next({ name: "login" });
  }

  // 2. ĐÃ ĐĂNG NHẬP RỒI MÀ LẠI VÀO TRANG CHỦ (/) HOẶC LOGIN -> ĐẨY THẲNG VÀO DASHBOARD
  if (isAuthenticated && (to.path === "/" || to.path.startsWith("/auth"))) {
    if (userRoles.includes("SUPER_ADMIN")) {
      return next("/super-admin");
    } else if (userRoles.includes("INSTRUCTOR")) {
      return next("/instructor/dashboard");
    } else if (userRoles.includes("STUDENT")) {
      return next("/enrollment/my-learning");
    } else {
      // Dành cho ADMIN, OFFICE_STAFF...
      return next({ name: "dashboard" }); 
    }
  }

  // =================================================================
  // 🌟 LOGIC KIỂM TRA QUYỀN HẠN (ROLE & PERMISSION)
  // =================================================================
  
  // Auto bypass nếu là SUPER_ADMIN
  if (userRoles.includes("SUPER_ADMIN")) {
    return next();
  }

  // Check Role (Màn hình dành riêng cho Staff, Instructor...)
  if (to.meta.roles) {
    const requiredRoles = to.meta.roles as string[];
    const hasRole = requiredRoles.some((role) => userRoles.includes(role));
    if (!hasRole) {
      // Dùng console.warn thay vì alert để UX tốt hơn, tự động đẩy về dashboard
      console.warn("Truy cập bị từ chối: Không đủ Role.");
      return next({ name: "dashboard" }); 
    }
  }

  // Check Permissions (Các tính năng đặc biệt)
  if (to.meta.permissions) {
    const requiredPermissions = to.meta.permissions as string[];
    const hasPerm = requiredPermissions.some((perm) => userPermissions.includes(perm));
    
    if (!hasPerm) {
      console.warn("Truy cập bị từ chối: Không có Permission:", requiredPermissions);
      // Trả về dashboard nếu không có quyền
      return next({ name: "dashboard" });
    }
  }

  // Nếu qua được hết các chốt chặn -> Cho phép vào
  next();
});

export default router;