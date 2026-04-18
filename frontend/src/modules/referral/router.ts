import { type RouteRecordRaw } from 'vue-router';
import ReferralDefaultConfig from './pages/ReferralDefaultConfig.vue';

const ReferralSimple = () => import('./pages/ReferralSimple.vue');
const ReferralSmartView = () => import('./pages/ReferralSmartView.vue'); 
const ReferralManagement = () => import('./pages/ReferralManagement.vue');
const ReferralCampaignManager = () => import('./pages/ReferralCampaignManager.vue');

// 1. DÀNH CHO HỌC VIÊN (Sẽ nhúng vào /enrollment) -> Kết quả: /enrollment/referral
export const studentReferralRoutes: RouteRecordRaw[] = [
  {
    path: 'referral', 
    name: 'StudentReferral',
    component: ReferralSimple,
    meta: { 
      title: 'Giới thiệu & Nhận quà',
      requiresAuth: true,
      roles: ["STUDENT"] // Bảo mật thêm 1 lớp role
    }
  }
];

// 2. DÀNH CHO GIẢNG VIÊN (Sẽ nhúng vào /instructor) -> Kết quả: /instructor/my-referral
export const instructorReferralRoutes: RouteRecordRaw[] = [
  {
    path: 'my-referral',
    name: 'InstructorReferralKPI',
    component: ReferralSmartView,
    meta: { 
      title: 'KPI Giới thiệu',
      requiresAuth: true,
      roles: ["INSTRUCTOR"]
    }
  }
];

// 3. DÀNH CHO SALE / OFFICE STAFF (Sẽ nhúng vào /portal) -> Kết quả: /portal/my-referral
export const staffReferralRoutes: RouteRecordRaw[] = [
  {
    path: 'my-referral',
    name: 'StaffReferralKPI',
    component: ReferralSmartView,
    meta: { 
      title: 'KPI Giới thiệu Affiliate',
      requiresAuth: true
    }
  }
];

// 4. DÀNH CHO ADMIN VẬN HÀNH (Sẽ nhúng vào /admin) -> Kết quả: /admin/manage-referrals
export const adminReferralRoutes: RouteRecordRaw[] = [
  {
    path: 'manage-referrals',
    name: 'ReferralManagement',
    component: ReferralManagement, 
    meta: { 
      title: 'Quản lý Mã giới thiệu',
      requiresAuth: true,
      permissions: ['REFERRAL_VIEW_ALL'], 
    }
  }
];
export const superAdminReferralRoutes: RouteRecordRaw[] = [
  {
    path: 'referral-campaigns', // Đã bỏ dấu / ở đầu
    name: 'ReferralCampaignConfig',
    component: ReferralCampaignManager,
    meta: {
      title: 'Cấu hình Chiến dịch Referral',
      requiresAuth: true,
      roles: ["SUPER_ADMIN"] // Chỉ Boss mới được vào
    },
  },
  {
    path: 'referral-default-config',
    name: 'ReferralDefaultConfig',
    component: ReferralDefaultConfig,
    meta: { title: 'Cấu hình Referral Mặc định', requiresAuth: true, roles: ["SUPER_ADMIN"] }
  }
];