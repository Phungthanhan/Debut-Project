// src/router/index.ts
import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import InternalLayout from "@/layouts/InternalLayout.vue";
import AdminLayout from "@/layouts/AdminLayout.vue";
import PublicLayout from "@/modules/public_pages/components/PublicLayout.vue";
const NotFoundView = () => import("@/modules/NotFoundView.vue");

import GoalinDarkHome from "@/modules/public_pages/pages/GoalinDarkHome.vue"; 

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

const routes: RouteRecordRaw[] = [
  {
    path: "/",
    component: PublicLayout,
    meta: { requiresAuth: false },
    children: [
      {
        path: "",
        name: "home",
        component: GoalinDarkHome,
        meta: { title: "Trang chủ Goalin", requiresAuth: false },
      }
    ]
  },
  ...publicRoutes,
  ...systemRoutes,
  ...authRoutes,
  ...discTestRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: { title: "Kích hoạt tài khoản", requiresAuth: false },
  },

  // 🌟 VÙNG CỦA ADMIN / OFFICE_STAFF
  {
    path: "/admin",
    component: MainLayout,
    meta: { requiresAuth: true, roles: ["ADMIN", "OFFICE_ADMIN"] }, // Thêm roles để chặn học viên chui vào
    children: [
      {
        path: "dashboard",
        name: "dashboard",
        component: () => import("@/modules/DashboardView.vue"),
        meta: { title: "Tổng quan" },
      },
      {
        path: 'notifications',
        name: 'notification-list',
        component: () => import('@/modules/notification/pages/NotificationPage.vue'),
        meta: { title: 'Thông báo của tôi' }
      },
      {
        path: "admin",
        children: [...classServiceRoutes],
      },
      // 🔥 ĐÃ XÓA ...superAdminRoutes KHỎI ĐÂY ĐỂ TRÁNH XUNG ĐỘT
      ...coachingRoutes,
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
    ],
  },

  // 🌟 VÙNG CỦA GIẢNG VIÊN
  instructorRoutes,

  // 🌟 VÙNG ĐỘC QUYỀN CỦA SUPER ADMIN
  {
    path: "/super-admin",
    component: AdminLayout,
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
    children: [
      // Lọc bỏ route emergency (vì nó có path tuyệt đối "/") ra khỏi children của layout này
      ...superAdminRoutes.filter(route => !route.path.startsWith('/')) 
    ],
  },
  // Nhét route Emergency Vault ra ngoài để nó đứng độc lập
  ...superAdminRoutes.filter(route => route.path.startsWith('/')),

  // 🌟 INTERNAL PORTAL
  {
    path: "/portal",
    component: InternalLayout,
    meta: { requiresAuth: true, roles: ["ADMIN", "OFFICE_STAFF", "INSTRUCTOR"] },
    children: [
      {
        path: "dashboard",
        name: "PortalDashboard",
        component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      },
      ...internalReferralRoutes,
    ],
  },

  // 🌟 VÙNG CỦA HỌC VIÊN
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true },
    children: [...enrollmentRoutes],
  },

  {
    path: "/:pathMatch(.*)*",
    name: "not-found-fallback", 
    component: NotFoundView,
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

router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string) ? `${to.meta.title} - GoalIn` : "GoalIn Education";
    
  const authStore = useAuthStore();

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

  if (to.meta.requiresAuth && !isAuthenticated) {
    return next({ name: "login" });
  }

  // 🌟 LOGIC ĐIỀU HƯỚNG THEO ROLE KHI VÀO TRANG CHỦ / LOGIN
  if (isAuthenticated && (to.path === "/" || to.path.startsWith("/auth"))) {
    if (userRoles.includes("SUPER_ADMIN")) {
      return next("/super-admin/dashboard"); // Đã sửa lại đường dẫn đúng
    } else if (userRoles.includes("INSTRUCTOR")) {
      return next("/instructor/dashboard");
    } else if (userRoles.includes("STUDENT")) {
      return next("/enrollment/my-learning");
    } else {
      return next({ name: "dashboard" }); 
    }
  }

  // Bỏ qua check role nếu là Super Admin
  if (userRoles.includes("SUPER_ADMIN")) {
    return next();
  }

  if (to.meta.roles) {
    const requiredRoles = to.meta.roles as string[];
    const hasRole = requiredRoles.some((role) => userRoles.includes(role));
    if (!hasRole) {
      console.warn("Truy cập bị từ chối: Không đủ Role.");
      // Tùy theo role mà đá về đúng trang
      if (userRoles.includes("STUDENT")) return next("/enrollment/my-learning");
      if (userRoles.includes("INSTRUCTOR")) return next("/instructor/dashboard");
      return next({ name: "dashboard" }); 
    }
  }

  if (to.meta.permissions) {
    const requiredPermissions = to.meta.permissions as string[];
    const hasPerm = requiredPermissions.some((perm) => userPermissions.includes(perm));
    if (!hasPerm) {
      console.warn("Truy cập bị từ chối: Không có Permission:", requiredPermissions);
      return next({ name: "dashboard" });
    }
  }

  next();
});

export default router;