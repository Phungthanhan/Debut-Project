import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

// =================================================================
// 1. IMPORT LAYOUTS & VIEWS CHUNG
// =================================================================
import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import InternalLayout from "@/layouts/InternalLayout.vue";
import AdminLayout from "@/layouts/AdminLayout.vue";
import PublicLayout from "@/modules/public_pages/components/PublicLayout.vue";
import GoalinDarkHome from "@/modules/public_pages/pages/GoalinDarkHome.vue"; 

// =================================================================
// 2. IMPORT CÁC MẢNG ROUTE TỪ CÁC MODULE
// =================================================================
import { affiliateRoutes } from "@/modules/affiliate/router";
import { lmsAffiliateRoutes } from '@/modules/lms_affiliate/router'; // 🌟 THÊM DÒNG NÀY
import authRoutes from "@/modules/auth/router";
import userRoutes from "@/modules/user/router";
import { adminProfileRoute, instructorProfileRoute, studentProfileRoute } from "@/modules/Profiles_roles/router";
import adminRoutes from "@/modules/user_management/router";
import superAdminRoutes from "@/modules/system_governance/router";
import publicRoutes from "@/modules/public_pages/router";
import systemRoutes from "@/modules/system_pages/router"; 
import discManagerRoutes from "@/modules/disc_manager/router"; 
import discTestRoutes from "@/modules/disc_test/router"; 
import operatingRoutes from "@/modules/operator/router";
import classPrepRoutes from "@/modules/class_preparation/router";
import {lmsAdminRoutes} from "@/modules/lms_admin/router";

// Trong file router tổng của bạn
import { crmAdminRoutes, crmPortalRoutes, crmPublicRoutes } from "@/modules/customer_relationship_management/router";

import { coachingAdminRoutes, coachingInstructorRoutes, coachingStudentRoutes } from "@/modules/coaching_group/router";
import { instructorWorkshop } from "@/modules/workshop_management/router";
import { enrollmentRoutes } from "@/modules/enrollment/router";
import adminPromotionRoutes from "@/modules/promotion/router";
import workshopRoutes from "@/modules/workshop_management/router";
import classServiceRoutes from "@/modules/class_service_management/router";
import adminFinanceRoutes, { studentFinanceRoutes } from "@/modules/finance/router";
import { 
  studentReferralRoutes, 
  staffReferralRoutes, 
  adminReferralRoutes, 
  superAdminReferralRoutes 
} from "@/modules/referral/router";
import { adminDashboardRoutes } from "@/modules/admin_dashboard/router"; 
import NotFoundView from "@/modules/NotFoundView.vue";
import { mktAdminRoutes, mktAffiliateRoutes } from "@/modules/mkt_materials/router";
import { analyticsRoutes } from "@/modules/analytics/router";
import { adminCertificationRoutes, publicCertificationRoutes, studentCertificationRoutes } from "@/modules/certification/router";

// =================================================================
// 3. ĐỊNH NGHĨA CÁC KHU VỰC ROUTE RIÊNG BIỆT
// =================================================================
const instructorRoutes: RouteRecordRaw = {
  path: "/instructor",
  component: () => import("@/layouts/InstructorLayout.vue"),
  meta: { requiresAuth: true, roles: ["INSTRUCTOR", "SUPER_ADMIN"] },
  children: [
    {
      path: "dashboard",
      name: "InstructorDashboard",
      component: () => import("@/modules/dashboard/pages/InstructorDashboard.vue"),
      meta: { title: "Tổng quan Giảng viên" },
    },
    {
      path: "schedule",
      name: "InstructorSchedule",
      component: () => import("@/modules/class_preparation/pages/TeachingSchedulePage.vue"),
      meta: { title: "Lịch giảng dạy" },
    },
    {
      path: "notifications",
      name: "InstructorNotifications",
      component: () => import("@/modules/notification/pages/NotificationPage.vue"),
      meta: { title: "Thông báo của tôi" },
    },
    {
      path: "workshops/proposals",
      component: () => import("@/modules/workshop_management/pages/instructor/WorkshopProposalList.vue"),
      meta: { title: "Đề xuất Workshop" },
    },

    {
      // 🌟 Màn hình danh sách (Đã thêm từ câu trước)
      path: "feedbacks/instructor/:id", 
      component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
      meta: { title: "Đánh giá từ học viên" },
    },
    {
      // 🌟 MÀN HÌNH CHI TIẾT (THÊM VÀO ĐÂY)
      path: "feedback-results/:id", 
      component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/FeedbackResultDetail.vue"),
      meta: { title: "Chi tiết bài đánh giá" },
    },
    ...coachingInstructorRoutes,
    ...instructorWorkshop,
    ...instructorProfileRoute,
  ],
};

// =================================================================
// 4. RÁP TẤT CẢ VÀO MẢNG ROUTES CHÍNH
// =================================================================
const routes: RouteRecordRaw[] = [
  // Nhóm Public & Trang chủ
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
  ...publicCertificationRoutes,
  ...crmPublicRoutes,

  {
    path: "/invite/accept",
    name: "invite-accept",
    component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
    meta: { title: "Kích hoạt tài khoản", requiresAuth: false },
  },

  // 🌟 VÙNG CỦA QUẢN TRỊ VIÊN / KẾ TOÁN / TRƯỞNG PHÒNG (Main Admin Layout)
  {
    path: "/admin",
    component: MainLayout,
    meta: { requiresAuth: true, requiresStaff: true }, 
    children: [
      {
        path: 'dashboard',
        name: 'admin_dashboard',
        component: () => import('@/modules/dashboard/pages/AdminDashboard.vue'),
        meta: { title: 'Tổng quan' }
      },
      {
        path: 'notifications',
        name: 'notification-list',
        component: () => import('@/modules/notification/pages/NotificationPage.vue'),
        meta: { title: 'Thông báo của tôi' }
      },
      {
        path: "e-contracts/manage", 
        name: "AdminContractManager",
        component: () => import("@/modules/e_contract/pages/AdminContractManager.vue"),
        meta: { title: "Quản lý Hợp Đồng", requiresAuth: true }
      },
      {
        path: "e-contracts/list", 
        name: "AdminContractList",
        component: () => import("@/modules/e_contract/pages/AdminContractList.vue"),
        meta: { title: "Quản lý Hồ sơ", requiresAuth: true }
      },
      ...classServiceRoutes,
      ...coachingAdminRoutes,
      ...userRoutes,
      ...discManagerRoutes,
      ...operatingRoutes,
      ...classPrepRoutes,
      ...adminProfileRoute,
      ...adminRoutes,
      ...adminPromotionRoutes,
      ...workshopRoutes,
      ...adminFinanceRoutes,
      
      // Nhúng các module mới
      ...crmAdminRoutes,
      ...adminDashboardRoutes, 
      ...lmsAdminRoutes,
      ...mktAdminRoutes,
      ...analyticsRoutes,
      ...adminCertificationRoutes,
      ...adminReferralRoutes,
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
      ...superAdminRoutes.filter(route => !route.path.startsWith('/')),
      ...superAdminReferralRoutes
    ],
  },
  
  ...superAdminRoutes.filter(route => route.path.startsWith('/')),

  // 🌟 INTERNAL PORTAL (Dành cho Sale & Affiliate thao tác chốt khách)
  {
    path: "/portal",
    component: InternalLayout,
    meta: { requiresAuth: true, requiresStaff: true },
    children: [
      {
        path: "dashboard",
        name: "PortalDashboard",
        component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
      },
      ...crmPortalRoutes,
      ...affiliateRoutes,
      ...lmsAffiliateRoutes, 
      ...mktAffiliateRoutes,
      ...staffReferralRoutes,
    ],
  },

  // 🌟 VÙNG CỦA HỌC VIÊN (Student Portal)
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true, roles: ["STUDENT"] },
    children: [
      ...enrollmentRoutes,
      ...coachingStudentRoutes,
      ...studentFinanceRoutes,
      ...studentCertificationRoutes,
      ...studentReferralRoutes,
      ...studentProfileRoute,
    ],
  },
  {
  path: '/sign-contract',
  name: 'AffiliateSignContract',
  component: () => import('@/modules/e_contract/pages/SignDocumentPage.vue'),
  meta: { 
    title: 'Ký Hợp Đồng',
    requiresAuth: true
  }
},

  // Fallback 404
  {
    path: "/:pathMatch(.*)*",
    name: "not-found-fallback", 
    component: NotFoundView,
    meta: { title: "Không tìm thấy trang" },
  },
];

// =================================================================
// 5. KHỞI TẠO ROUTER
// =================================================================
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: (to, from, savedPosition) => savedPosition || { top: 0 },
});

// =================================================================
// 6. NAVIGATION GUARD (RBAC CONTROL)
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

  // 3. Đã login mà vào trang Auth/Home -> Điều hướng mặc định
  if (isAuthenticated && (to.path === "/" || to.path.startsWith("/auth"))) {
    if (userRoles.includes("SUPER_ADMIN")) return next("/super-admin/dashboard");
    if (userRoles.includes("INSTRUCTOR")) return next("/instructor/dashboard");
    // Nếu chỉ có đúng 1 role là STUDENT thì đẩy về trang học viên
    if (userRoles.includes("STUDENT") && userRoles.length === 1) return next("/enrollment/my-learning");
    // Còn lại (nhân viên, CTV) đẩy về dashboard nội bộ
    return next({ name: "PortalDashboard" }); // Trỏ về dashboard của portal
  }

  // 4. Bypass cho Super Admin (God Mode)
  if (userRoles.includes("SUPER_ADMIN")) {
    return next();
  }

  // 5. KIỂM TRA KHU VỰC NỘI BỘ (STAFF AREA - /admin, /portal)
  if (to.meta.requiresStaff) {
    if (userRoles.includes("STUDENT") && userRoles.length === 1) {
      alert("Học viên không có quyền truy cập khu vực quản trị!");
      return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
    }
  }

  // 6. Kiểm tra Role cứng (VD: Học viên, Giảng viên)
  if (to.meta.roles) {
    const requiredRoles = to.meta.roles as string[];
    const hasRole = requiredRoles.some(role => userRoles.includes(role));
    if (!hasRole) {
      alert("Bạn không có vai trò (Role) phù hợp để truy cập vùng này!");
      return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
    }
  }

  // 7. KIỂM TRA QUYỀN HẠN CHI TIẾT (PERMISSIONS)
  if (to.meta.permissions) {
    const requiredPermissions = to.meta.permissions as string[];
    // User phải có ÍT NHẤT 1 quyền trong mảng yêu cầu của Route
    const hasPerm = requiredPermissions.some(perm => userPermissions.includes(perm));
    
    if (!hasPerm) {
      alert("Hành động bị từ chối: Bạn không được cấp quyền hạn (Permissions) cho chức năng này.");
      
      if (from.path !== '/') {
        return next(false); // Trả về trang trước đó
      } else {
        return next({ name: "dashboard" }); // Về dashboard nếu không có trang trước
      }
    }
  }

  // Cuối cùng: Cho phép vào
  next();
});

export default router;