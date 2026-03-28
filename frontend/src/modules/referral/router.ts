import { type RouteRecordRaw } from 'vue-router';

// 🔥 1. IMPORT ĐÚNG TÊN FILE MỚI (Đã đổi tên ở bước trước)
const ReferralSimple = () => import('./pages/ReferralSimple.vue');
const ReferralSmartView = () => import('./pages/ReferralSmartView.vue'); 
const ReferralManagement = () => import('./pages/ReferralManagement.vue');

// --- A. Routes dành cho Học viên (Nhúng vào UserLayout) ---
export const userReferralRoutes: RouteRecordRaw[] = [
  {
    path: '/referral', // -> /enrollment/referral
    name: 'StudentReferral',
    component: ReferralSimple,
    meta: { 
      title: 'Giới thiệu & Nhận quà',
      requiresAuth: true
    }
  }
];

// --- B. Routes dành cho Portal Nội bộ (Nhúng vào InternalLayout) ---
export const internalReferralRoutes: RouteRecordRaw[] = [
  {
    path: '/my-referral', // -> /portal/my-referral
    name: 'MyReferralKPI',
    component: ReferralSmartView, // Dùng View thông minh tự check role
    meta: { 
      title: 'KPI Giới thiệu',
      requiresAuth: true
    }
  },
  {
    path: '/manage-referrals', // -> /portal/manage-referrals
    name: 'ReferralManagement',
    component: ReferralManagement, // Trang Audit cho Admin
    meta: { 
      title: 'Quản lý Mã giới thiệu',
      requiresAuth: true,
      permissions: ['REFERRAL_VIEW_ALL'], 
    }
  },
  {
    path: "/referral/campaigns",
    name: "ReferralCampaignConfig",
    component: () => import("@/modules/referral/pages/ReferralCampaignManager.vue"),
    meta: {
      title: "Cấu hình Chiến dịch Referral",
      requiresAuth: true,
      permissions: ["CRM_CONFIG_UPDATE"] // Gắn quyền quản lý hệ thống
    },
  }
];