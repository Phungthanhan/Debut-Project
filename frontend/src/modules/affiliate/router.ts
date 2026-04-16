import type { RouteRecordRaw } from 'vue-router';

export const affiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'affiliate/dashboard',
    name: 'AffiliateDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'),
    meta: { 
      title: 'Tổng quan Thu nhập', 
      requiresAuth: true
    }
  },
  {
    path: 'affiliate/my-leads',
    name: 'AffiliateMyLeads',
    component: () => import('./pages/AffiliateMyLeadsPage.vue'),
    meta: { title: 'Quản lý Khách Hàng', requiresAuth: true }
  },
  {
    path: 'affiliate/commissions',
    name: 'AffiliateCommissions',
    component: () => import('./pages/AffiliateCommissionPage.vue'),
    meta: { title: 'Ví & Thu Nhập', requiresAuth: true }
  },
  {
    path: 'affiliate/profile',
    name: 'AffiliateProfile',
    component: () => import('./pages/AffiliateKycPage.vue'),
    meta: { title: 'Hồ sơ & Thanh toán', requiresAuth: true }
  },
  {
    path: 'affiliate/withdraw',
    name: 'AffiliateWithdraw',
    component: () => import('./pages/AffiliateWithdrawPage.vue'),
    meta: { title: 'Yêu cầu Rút tiền', requiresAuth: true }
  }
];