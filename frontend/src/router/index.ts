// frontend/src/router/index.ts
import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

// 1. IMPORT LAYOUTS & VIEWS CHUNG
import MainLayout from "@/layouts/MainLayout.vue";
import UserLayout from "@/layouts/UserLayout.vue";
import InternalLayout from "@/layouts/InternalLayout.vue";
import AdminLayout from "@/layouts/AdminLayout.vue";
import NotFoundView from "@/modules/NotFoundView.vue";

// 2. IMPORT MODULE ROUTES
import { affiliateRoutes } from "@/modules/affiliate/router";
import { lmsAffiliateRoutes } from '@/modules/lms_affiliate/router';
import authRoutes from "@/modules/auth/router";
import { adminProfileRoute, instructorProfileRoute, studentProfileRoute } from "@/modules/Profiles_roles/router";
import adminRoutes from "@/modules/user_management/router";
import superAdminRoutes from "@/modules/system_governance/router";
import publicRoutes from "@/modules/public_pages/router";
import systemRoutes from "@/modules/system_pages/router";
import discManagerRoutes from "@/modules/disc_manager/router";
import discTestRoutes from "@/modules/disc_test/router";
import operatingRoutes from "@/modules/operator/router";
import classPrepRoutes from "@/modules/class_preparation/router";
import { lmsAdminRoutes } from "@/modules/lms_admin/router";
import { crmAdminRoutes, crmPortalRoutes, crmPublicRoutes } from "@/modules/customer_relationship_management/router";
import { coachingAdminRoutes, coachingInstructorRoutes, coachingStudentRoutes } from "@/modules/coaching_group/router";
import { instructorWorkshop } from "@/modules/workshop_management/router";
import { enrollmentRoutes } from "@/modules/enrollment/router";
import adminPromotionRoutes from "@/modules/promotion/router";
import workshopRoutes from "@/modules/workshop_management/router";
import classServiceRoutes from "@/modules/class_service_management/router";
import adminFinanceRoutes, { studentFinanceRoutes } from "@/modules/finance/router";
import { studentReferralRoutes, instructorReferralRoutes, staffReferralRoutes, adminReferralRoutes, superAdminReferralRoutes } from "@/modules/referral/router";
import { adminDashboardRoutes } from "@/modules/admin_dashboard/router";
import { mktAdminRoutes, mktAffiliateRoutes } from "@/modules/mkt_materials/router";
import { analyticsRoutes } from "@/modules/analytics/router";
import { adminCertificationRoutes, publicCertificationRoutes, studentCertificationRoutes } from "@/modules/certification/router";

// 3. ROUTE GIẢNG VIÊN (INSTRUCTOR)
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
    ...instructorReferralRoutes,
  ],
};

// 4. RÁP TẤT CẢ VÀO MẢNG ROUTES CHÍNH
const routes: RouteRecordRaw[] = [
  // 🌟 KHU VỰC PUBLIC (Gồm Trang chủ, Về chúng tôi, Liên hệ, Điều khoản...)
  // Giải thích: publicRoutes bên trong nó đã chứa sẵn object có path: '/' và PublicLayout rồi
  ...publicRoutes,
  
  // Các module độc lập (Không cần bọc Layout từ cha)
  ...authRoutes, ...discTestRoutes, ...systemRoutes, ...publicCertificationRoutes, ...crmPublicRoutes,
  
  // Route tiện ích
  { path: "/invite/accept", name: "invite-accept", component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"), meta: { title: "Kích hoạt" } },

  // 🌟 ADMIN PORTAL (Quản trị viên / Kế toán / HR)
  {
    path: "/admin",
    component: MainLayout,
    meta: { requiresAuth: true, requiresStaff: true },
    children: [
      { path: 'dashboard', name: 'admin_dashboard', component: () => import('@/modules/dashboard/pages/AdminDashboard.vue'), meta: { title: 'Tổng quan' } },
      { path: 'notifications', name: 'notification-list', component: () => import('@/modules/notification/pages/NotificationPage.vue'), meta: { title: 'Thông báo' } },
      { path: 'email-templates', name: 'EmailTemplateManager', component: () => import('@/modules/notification/pages/EmailTemplateManagerPage.vue'), meta: { title: 'Quản lý Template Brevo' } },
      { path: "e-contracts/manage", name: "AdminContractManager", component: () => import("@/modules/e_contract/pages/AdminContractManager.vue"), meta: { title: "Hợp Đồng" } },
      { path: "e-contracts/list", name: "AdminContractList", component: () => import("@/modules/e_contract/pages/AdminContractList.vue"), meta: { title: "Hồ sơ" } },
      // Trải phẳng toàn bộ module con của Admin
      ...classServiceRoutes,...adminProfileRoute, ...coachingAdminRoutes, ...discManagerRoutes, ...operatingRoutes, ...classPrepRoutes, ...adminRoutes, ...adminPromotionRoutes, ...workshopRoutes, ...adminFinanceRoutes, ...crmAdminRoutes, ...adminDashboardRoutes, ...lmsAdminRoutes, ...mktAdminRoutes, ...analyticsRoutes, ...adminCertificationRoutes, ...adminReferralRoutes,
    ],
  },

  // 🌟 INSTRUCTOR PORTAL (Đã khai báo ở mục 3)
  instructorRoutes,

  // 🌟 SUPER ADMIN PORTAL (Bảo mật tối cao)
  {
    path: "/super-admin",
    component: AdminLayout,
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN"] },
    children: [ ...superAdminRoutes.filter(r => !r.path.startsWith('/')), ...superAdminReferralRoutes ],
  },
  ...superAdminRoutes.filter(r => r.path.startsWith('/')),

  // 🌟 INTERNAL PORTAL (Khu vực chốt sale, cộng tác viên)
 {
    path: "/portal",
    component: InternalLayout,
    meta: { requiresAuth: true, requiresStaff: true },
    children: [
      { path: "dashboard", name: "PortalDashboard", component: () => import("@/modules/dashboard/pages/StaffDashboard.vue") },
      // THÊM DÒNG NÀY VÀO ĐÂY:
      { path: "notifications", name: "PortalNotifications", component: () => import("@/modules/notification/pages/NotificationPage.vue"), meta: { title: "Thông báo" } },
      
      ...crmPortalRoutes, ...affiliateRoutes, ...lmsAffiliateRoutes, ...mktAffiliateRoutes, ...staffReferralRoutes,
    ],
  },

  // 🌟 STUDENT PORTAL (Không gian học tập của Học viên)
  {
    path: "/enrollment",
    component: UserLayout,
    meta: { requiresAuth: true, roles: ["STUDENT"] },
    children: [ 
      // THÊM DÒNG NÀY VÀO ĐÂY:
      { path: "notifications", name: "StudentNotifications", component: () => import("@/modules/notification/pages/NotificationPage.vue"), meta: { title: "Thông báo" } },
      
      ...enrollmentRoutes,...studentProfileRoute, ...coachingStudentRoutes, ...studentFinanceRoutes, ...studentCertificationRoutes, ...studentReferralRoutes 
    ],
  },

  // KÝ HỢP ĐỒNG (Dùng chung)
  { path: '/sign-contract', name: 'AffiliateSignContract', component: () => import('@/modules/e_contract/pages/SignDocumentPage.vue'), meta: { title: 'Ký Hợp Đồng', requiresAuth: true } },

  // FALLBACK 404 (Bắt mọi đường dẫn không tồn tại)
  { path: "/:pathMatch(.*)*", name: "not-found-fallback", component: NotFoundView, meta: { title: "Không tìm thấy trang" } },
];

// 5. KHỞI TẠO ROUTER
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: (to, from, savedPosition) => savedPosition || { top: 0 },
});

// 6. NAVIGATION GUARD (BẢO VỆ ĐIỀU HƯỚNG & PHÂN QUYỀN)
router.beforeEach(async (to, from, next) => {
  document.title = (to.meta.title as string) ? `${to.meta.title} - GoalIn` : "GoalIn Education";
  const authStore = useAuthStore();

  // Khôi phục session nếu load lại trang (nhấn F5)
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

  // Chặn khách vãng lai vào trang yêu cầu Auth
  if (to.meta.requiresAuth && !isAuthenticated) return next({ name: "login" });

  // Đã đăng nhập thì cấm vào lại trang đăng nhập/đăng ký (/auth...)
  if (isAuthenticated && to.path.startsWith("/auth")) {
    if (userRoles.includes("SUPER_ADMIN")) return next("/super-admin/dashboard");
    if (userRoles.includes("INSTRUCTOR")) return next("/instructor/dashboard");
    if (userRoles.includes("STUDENT") && userRoles.length === 1) return next("/");
    return next({ name: "PortalDashboard" }); 
  }

  // Cấp quyền đi xuyên tường cho Super Admin
  if (userRoles.includes("SUPER_ADMIN")) return next();

  // Chặn học viên đi lạc vào khu vực quản trị nội bộ
  if (to.meta.requiresStaff && userRoles.includes("STUDENT") && userRoles.length === 1) {
    alert("Học viên không có quyền truy cập khu vực quản trị nội bộ!");
    return next(isAuthenticated ? { name: "dashboard" } : { name: "login" }); 
  }

  // Kiểm tra Role cứng của từng Route
  if (to.meta.roles) {
    const hasRole = (to.meta.roles as string[]).some(r => userRoles.includes(r));
    if (!hasRole) {
      alert("Bạn không có vai trò (Role) phù hợp để truy cập vùng này!");
      return next(isAuthenticated ? { name: "dashboard" } : { name: "login" });
    }
  }

  // Kiểm tra Quyền hạn thao tác chi tiết (Permissions)
  if (to.meta.permissions) {
    const hasPerm = (to.meta.permissions as string[]).some(p => userPermissions.includes(p));
    if (!hasPerm) {
      alert("Hành động bị từ chối: Bạn không được cấp quyền hạn (Permissions).");
      return from.path !== '/' ? next(false) : next({ name: "dashboard" }); 
    }
  }

  next();
});

export default router;