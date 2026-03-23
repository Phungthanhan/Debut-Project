// // src/router/index.ts
// import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
// import { useAuthStore } from "@/modules/auth/stores/auth.store";

// import MainLayout from "@/layouts/MainLayout.vue";
// import UserLayout from "@/layouts/UserLayout.vue";
// import InternalLayout from "@/layouts/InternalLayout.vue";
// import AdminLayout from "@/layouts/AdminLayout.vue";
// import PublicLayout from "@/modules/public_pages/components/PublicLayout.vue";
// const NotFoundView = () => import("@/modules/NotFoundView.vue");

// import GoalinDarkHome from "@/modules/public_pages/pages/GoalinDarkHome.vue"; 

// import authRoutes from "@/modules/auth/router";
// import userRoutes from "@/modules/user/router";
// import lecturerRoutes from "@/modules/lecturer_profiles/router";
// import adminRoutes from "@/modules/user_management/router";
// import superAdminRoutes from "@/modules/system_governance/router";
// import publicRoutes from "@/modules/public_pages/router";
// import systemRoutes from "@/modules/system_pages/router"; 
// import discManagerRoutes from "@/modules/disc_manager/router"; 
// import discTestRoutes from "@/modules/disc_test/router"; 
// import operatingRoutes from "@/modules/operator/router";
// import classPrepRoutes from "@/modules/class_preparation/router";

// // 🔥 BƯỚC QUAN TRỌNG: Import 2 mảng route đã được chia tách
// import { coachingAdminRoutes, coachingStudentRoutes } from "@/modules/coaching_group/router";

// import { enrollmentRoutes } from "@/modules/enrollment/router";
// import adminPromotionRoutes from "@/modules/promotion/router";
// import teachingRoutes from "@/modules/teaching_management/router";
// import interactionRoutes from "@/modules/interaction_feedback/router";
// import workshopRoutes from "@/modules/workshop_management/router";
// import classServiceRoutes from "@/modules/class_service_management/router";
// import adminFinanceRoutes, {
//   studentFinanceRoutes,
// } from "@/modules/finance/router";
// import { crmAdminRoutes, crmPortalRoutes } from "@/modules/crm/router";
// // Import Referral Routes
// import {
//   userReferralRoutes,
//   internalReferralRoutes,
// } from "@/modules/referral/router";

// const instructorRoutes: RouteRecordRaw = {
//   path: "/instructor",
//   component: () => import("@/layouts/InstructorLayout.vue"),
//   meta: { requiresAuth: true, roles: ["INSTRUCTOR", "SUPER_ADMIN"] },
//   children: [
//     {
//       path: "dashboard",
//       name: "InstructorDashboard",
//       component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
//       meta: { title: "Tổng quan Giảng viên" },
//     },
//     {
//       path: "schedule",
//       name: "InstructorSchedule",
//       component: () =>
//         import("@/modules/class_preparation/pages/TeachingSchedulePage.vue"),
//       meta: { title: "Lịch giảng dạy" },
//     },
//     {
//       path: "classes",
//       component: () =>
//         import("@/modules/class_service_management/pages/ClassList.vue"),
//       meta: { title: "Lớp học phụ trách" },
//     },
//     {
//       path: "coaching",
//       component: () =>
//         import("@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue"),
//       meta: { title: "Phiên Coaching 1:1" },
//     },
//     {
//       path: "feedbacks",
//       component: () =>
//         import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
//       meta: { title: "Đánh giá từ học viên" },
//     },
//   ],
// };

// const routes: RouteRecordRaw[] = [
//   // 1. Nhóm Public & Trang chủ
//   {
//     path: "/",
//     component: PublicLayout,
//     children: [
//       {
//         path: "",
//         name: "home",
//         component: GoalinDarkHome,
//         meta: { title: "Trang chủ Goalin", requiresAuth: false },
//       }
//     ]
//   },
//   ...authRoutes,      
//   ...discTestRoutes,  
//   ...publicRoutes,
//   ...systemRoutes,

//   {
//     path: "/invite/accept",
//     name: "invite-accept",
//     component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
//     meta: { title: "Kích hoạt tài khoản", requiresAuth: false },
//   },

//   // 🌟 VÙNG CỦA ADMIN / OFFICE_STAFF (Vận hành)
//   {
//     path: "/admin",
//     component: MainLayout,
//     meta: { requiresAuth: true, roles: ["ADMIN", "OFFICE_ADMIN"] }, 
//     children: [
//       {
//         path: "dashboard",
//         name: "dashboard",
//         component: () => import("@/modules/DashboardView.vue"),
//         meta: { title: "Tổng quan" },
//       },
//       {
//         path: 'notifications',
//         name: 'notification-list',
//         component: () => import('@/modules/notification/pages/NotificationPage.vue'),
//         meta: { title: 'Thông báo của tôi' }
//       },
//       ...classServiceRoutes,
//       // 🔥 CHỈ GẮN ROUTE QUẢN TRỊ COACHING VÀO ĐÂY
//       ...coachingAdminRoutes,
//       ...userRoutes,
//       ...discManagerRoutes,
//       ...operatingRoutes,
//       ...classPrepRoutes,
//       ...lecturerRoutes,
//       ...adminRoutes,
//       ...adminPromotionRoutes,
//       ...teachingRoutes,
//       ...workshopRoutes,
//       ...interactionRoutes,
//       ...adminFinanceRoutes,
//       ...crmAdminRoutes,
//     ],
//   },

//   // 🌟 VÙNG CỦA GIẢNG VIÊN
//   instructorRoutes,

//   // 🌟 VÙNG ĐỘC QUYỀN CỦA SUPER ADMIN (Hệ thống)
//   {
//     path: "/super-admin",
//     component: AdminLayout,
//     meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
//     children: [
//       ...superAdminRoutes.filter(route => !route.path.startsWith('/')) 
//     ],
//   },
  
//   // Các route Super Admin đặc biệt không cần layout hoặc path tuyệt đối
//   ...superAdminRoutes.filter(route => route.path.startsWith('/')),

//   // 🌟 INTERNAL PORTAL (CRM & Referral)
//   {
//     path: "/portal",
//     component: InternalLayout,
//     meta: { requiresAuth: true, roles: ["ADMIN", "OFFICE_STAFF", "INSTRUCTOR"] },
//     children: [
//       {
//         path: "dashboard",
//         name: "PortalDashboard",
//         component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
//       },
//       ...internalReferralRoutes,
//       ...crmPortalRoutes,
//     ],
//   },

//   // 🌟 VÙNG CỦA HỌC VIÊN
//   {
//     path: "/enrollment",
//     component: UserLayout,
//     meta: { requiresAuth: true, roles: ["STUDENT"] },
//     children: [
//       ...enrollmentRoutes,
//       // 🔥 GẮN ROUTE CỦA HỌC VIÊN VÀO VÙNG CÓ QUYỀN "STUDENT" NÀY
//       ...coachingStudentRoutes
//     ],
//   },

//   {
//     path: "/:pathMatch(.*)*",
//     name: "not-found-fallback", 
//     component: NotFoundView,
//     meta: { title: "Không tìm thấy trang" },
//   },
// ];

// const router = createRouter({
//   history: createWebHistory(import.meta.env.BASE_URL),
//   routes,
//   scrollBehavior: (to, from, savedPosition) => savedPosition || { top: 0 },
// });

// // =================================================================
// // 🌟 CONSOLIDATED NAVIGATION GUARD
// // =================================================================
// router.beforeEach(async (to, from, next) => {
//   document.title = (to.meta.title as string) ? `${to.meta.title} - GoalIn` : "GoalIn Education";
    
//   const authStore = useAuthStore();

//   // 1. Restore session
//   if (authStore.accessToken && !authStore.user) {
//     try {
//       await authStore.fetchUserProfile();
//     } catch (error) {
//       await authStore.logout();
//       return next({ name: "login" });
//     }
//   }

//   const isAuthenticated = authStore.isAuthenticated;
//   const userRoles = authStore.user?.roles || [];
//   const userPermissions = authStore.permissions || [];

//   // 2. Chưa login mà vào trang cấm -> Login
//   if (to.meta.requiresAuth && !isAuthenticated) {
//     return next({ name: "login" });
//   }

//   // 3. Đã login mà vào trang Auth/Home -> Điều hướng theo Role
//   if (isAuthenticated && (to.path === "/" || to.path.startsWith("/auth"))) {
//     if (userRoles.includes("SUPER_ADMIN")) return next("/super-admin/dashboard");
//     if (userRoles.includes("INSTRUCTOR")) return next("/instructor/dashboard");
//     if (userRoles.includes("STUDENT")) return next("/enrollment/my-learning");
//     return next({ name: "dashboard" }); 
//   }

//   // 4. Bypass cho Super Admin ở các trang quản trị
//   if (userRoles.includes("SUPER_ADMIN")) {
//     return next();
//   }

//   // 5. Kiểm tra Role cho người dùng thường
//   if (to.meta.roles) {
//     const requiredRoles = to.meta.roles as string[];
//     const hasRole = requiredRoles.some(role => userRoles.includes(role));
//     if (!hasRole) {
//       alert("Bạn không có quyền truy cập vùng này!");
//       return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
//     }
//   }

//   // 6. Kiểm tra Permissions (Bảo mật cao)
//   if (to.meta.permissions) {
//     const requiredPermissions = to.meta.permissions as string[];
//     const hasPerm = requiredPermissions.some(perm => userPermissions.includes(perm));
//     if (!hasPerm) {
//       alert("Hành động bị từ chối: Thiếu quyền hạn (Permissions).");
//       return next({ name: "dashboard" });
//     }
//   }

//   // Cuối cùng: Cho phép vào
//   next();
// });

// export default router;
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

// 🔥 Import 2 mảng route đã được chia tách của Coaching
import { coachingAdminRoutes, coachingStudentRoutes } from "@/modules/coaching_group/router";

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
  // 1. Nhóm Public & Trang chủ
  {
    path: "/",
    component: PublicLayout,
    children: [
      {
        path: "",
        name: "home",
        component: GoalinDarkHome,
        meta: { title: "Trang chủ Goalin", requiresAuth: false },
      }
    ]
  },
  ...authRoutes,      
  ...discTestRoutes,  
  ...publicRoutes,
  ...systemRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: { title: "Kích hoạt tài khoản", requiresAuth: false },
  },

  // 🌟 VÙNG CỦA QUẢN TRỊ VIÊN / NHÂN VIÊN (Vận hành)
  {
    path: "/admin",
    component: MainLayout,
    // 🔥 FIX: Thay vì check cứng roles: ["ADMIN"], giờ ta dùng cờ requiresStaff
    // Điều này cho phép mọi vai trò nhân viên (NHAN_VIEN_1, KETOAN...) vào được Layout này.
    // Quyền truy cập từng menu con sẽ do Permissions quyết định.
    meta: { requiresAuth: true, requiresStaff: true }, 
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
      ...classServiceRoutes,
      // Đã gắn Route Quản trị Coaching vào đây
      ...coachingAdminRoutes,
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

  // 🌟 VÙNG CỦA GIẢNG VIÊN
  instructorRoutes,

  // 🌟 VÙNG ĐỘC QUYỀN CỦA SUPER ADMIN (Hệ thống)
  {
    path: "/super-admin",
    component: AdminLayout,
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
    children: [
      ...superAdminRoutes.filter(route => !route.path.startsWith('/')) 
    ],
  },
  
  // Các route Super Admin đặc biệt không cần layout hoặc path tuyệt đối
  ...superAdminRoutes.filter(route => route.path.startsWith('/')),

  // 🌟 INTERNAL PORTAL (CRM & Referral)
  {
    path: "/portal",
    component: InternalLayout,
    // 🔥 FIX: Thay roles cứng bằng cờ requiresStaff
    meta: { requiresAuth: true, requiresStaff: true },
    children: [
      {
        path: "dashboard",
        name: "PortalDashboard",
        component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      },
      ...internalReferralRoutes,
      ...crmPortalRoutes,
    ],
  },

  // 🌟 VÙNG CỦA HỌC VIÊN
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true, roles: ["STUDENT"] },
    children: [
      ...enrollmentRoutes,
      // Gắn Route Học viên Coaching vào đây
      ...coachingStudentRoutes
    ],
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
  scrollBehavior: (to, from, savedPosition) => savedPosition || { top: 0 },
});

// =================================================================
// 🌟 CONSOLIDATED NAVIGATION GUARD (ĐÃ NÂNG CẤP CHUẨN RBAC)
// =================================================================
router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string) ? `${to.meta.title} - GoalIn` : "GoalIn Education";
    
  const authStore = useAuthStore();

  // 1. Restore session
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

  // 2. Chưa login mà vào trang cấm -> Login
  if (to.meta.requiresAuth && !isAuthenticated) {
    return next({ name: "login" });
  }

  // 3. Đã login mà vào trang Auth/Home -> Điều hướng mặc định theo nhóm người dùng
  if (isAuthenticated && (to.path === "/" || to.path.startsWith("/auth"))) {
    if (userRoles.includes("SUPER_ADMIN")) return next("/super-admin/dashboard");
    if (userRoles.includes("INSTRUCTOR")) return next("/instructor/dashboard");
    // Nếu chỉ có đúng 1 role là STUDENT thì đẩy về trang học viên
    if (userRoles.includes("STUDENT") && userRoles.length === 1) return next("/enrollment/my-learning");
    // Còn lại (các loại nhân viên) đẩy về dashboard nội bộ
    return next({ name: "dashboard" }); 
  }

  // 4. Bypass cho Super Admin (God Mode)
  if (userRoles.includes("SUPER_ADMIN")) {
    return next();
  }

  // 5. 🔥 KIỂM TRA KHU VỰC NỘI BỘ (STAFF AREA - /admin, /portal)
  if (to.meta.requiresStaff) {
    // Chỉ cần KHÔNG PHẢI là học viên thuần túy (chỉ có mỗi role STUDENT) thì được load giao diện Admin.
    if (userRoles.includes("STUDENT") && userRoles.length === 1) {
      alert("Học viên không có quyền truy cập khu vực quản trị!");
      return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
    }
  }

  // 6. Kiểm tra Role cứng (Dành cho các khu vực đặc thù như Instructor, Student)
  if (to.meta.roles) {
    const requiredRoles = to.meta.roles as string[];
    const hasRole = requiredRoles.some(role => userRoles.includes(role));
    if (!hasRole) {
      alert("Bạn không có vai trò (Role) phù hợp để truy cập vùng này!");
      return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
    }
  }

  // 7. 🔥 KIỂM TRA QUYỀN HẠN CHI TIẾT (PERMISSIONS) - Cốt lõi của RBAC
  if (to.meta.permissions) {
    const requiredPermissions = to.meta.permissions as string[];
    // User phải có ÍT NHẤT 1 quyền trong mảng yêu cầu của Route
    const hasPerm = requiredPermissions.some(perm => userPermissions.includes(perm));
    
    if (!hasPerm) {
      alert("Hành động bị từ chối: Bạn không được cấp quyền hạn (Permissions) cho chức năng này.");
      
      // 🔥 FIX LỖI TYPESCRIPT OVERLOAD Ở ĐÂY
      if (from.path !== '/') {
        return next(false); // Trả về trang trước đó
      } else {
        return next({ name: "dashboard" }); // Nếu không có trang trước thì về dashboard
      }
    }
  }

  // Cuối cùng: Cho phép vào
  next();
});

export default router;