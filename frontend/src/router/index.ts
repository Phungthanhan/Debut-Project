import { createRouter, createWebHistory, type RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/modules/auth/stores/auth.store";

import discManagerRoutes from '@/modules/disc_manager/router' // Đổi tên biến cho rõ nghĩa là quản lý
import discTestRoutes from '@/modules/disc_test/router'; // Module Client làm bài
import operatingRoutes from '@/modules/operator/router';
import classPrepRoutes from '@/modules/class_preparation/router';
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
import superAdminRoutes from '@/modules/system_governance/router';
import { enrollmentRoutes } from '@/modules/enrollment/router';
import adminPromotionRoutes from '@/modules/promotion/router';

// Import Referral Routes
import { userReferralRoutes, internalReferralRoutes } from '@/modules/referral/router';

// 3. DEFINE ROUTES
const routes: RouteRecordRaw[] = [
    // --- A. Nhóm Auth (Login/Register - Layout riêng) ---
    ...authRoutes,

    // --- B. Nhóm Client Disc Test (Layout Client/Focus riêng) ---
    // [QUAN TRỌNG] Đặt ở đây để nó dùng Layout riêng, không dính Sidebar Admin
    ...discTestRoutes,

    // --- C. Nhóm Admin/Main (Dùng MainLayout có Sidebar) ---
    {
        path: '/',
        component: MainLayout,
        meta: { requiresAuth: true },
        children: [
            {
                path: '',
                name: 'dashboard',
                component: () => import('@/modules/DashboardView.vue'),
                meta: { title: 'Tổng quan' }
            },

            // Module User
            ...userRoutes,

            // Module Quản lý DISC (Admin)
            ...discManagerRoutes,

            // [MỚI] Module Vận hành (Operator)
            // Nhúng vào đây để hưởng chung Layout Admin (Sidebar, Header)
            ...operatingRoutes,

            ...classPrepRoutes,
            ...lecturerRoutes,
            ...adminRoutes,
            // ...superAdminRoutes, // ⚠️ BỎ DÒNG NÀY (Vì đã khai báo ở mục B rồi, tránh trùng lặp)
            ...adminPromotionRoutes,
        ]
    },
    {
        path: "/invite/accept",
        name: "invite-accept",
        component: () => import("@/modules/user_management/pages/AcceptInvitation.vue"),
        meta: { title: "Kích hoạt tài khoản" },
    },
    // super admin
    {
        path: '/super-admin',
        component: AdminLayout,
        meta: { requiresAuth: true, roles: ['SUPER_ADMIN'] },
        children: [
            ...superAdminRoutes
        ]
    },
    // --- C. INTERNAL PORTAL (CRM Mới - Staff/Admin/Instructor) ---
    {
        path: "/portal",
        component: InternalLayout,
        meta: { requiresAuth: true, roles: ['ADMIN', 'OFFICE_STAFF', 'INSTRUCTOR'] },
        children: [
            {
                path: "dashboard",
                name: "PortalDashboard",
                // Nếu chưa có file StaffDashboard, hãy tạo file trống hoặc comment dòng này
                component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"),
            },
            ...internalReferralRoutes
        ]
    },
    // --- D. USER PORTAL (Học sinh) ---
    {
        path: "/enrollment",
        component: UserLayout,
        meta: { requiresAuth: true },
        children: [
            ...enrollmentRoutes,
            ...userReferralRoutes // /enrollment/referral
        ]
    },
]

// 4. SETUP ROUTER
const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior(to, from, savedPosition) {
        return savedPosition || { top: 0 };
    },
});

// 5. GUARDS (Check quyền)
router.beforeEach(async (to, from, next) => {
    document.title = (to.meta.title as string ? `${to.meta.title} - GoalIn` : "GoalIn Education");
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

  // Logic Redirect
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: "login" });
  } else if (to.path.startsWith("/auth") && isAuthenticated) {
    next({ name: "dashboard" });
  } else if (to.meta.roles) {
    // Check Role mảng (portal, super-admin)
    const requiredRoles = to.meta.roles as string[];
    if (userRoles.includes("SUPER_ADMIN")) {
      next();
      return;
        }
        const hasRole = requiredRoles.some(role => userRoles.includes(role));
        if (!hasRole) {
            alert("Bạn không có quyền truy cập trang này!");
            next({ name: "dashboard" }); // Quay về trang chủ nếu không có quyền
        } else {
            next();
        }
    } else {
        next();
    }
});

export default router;