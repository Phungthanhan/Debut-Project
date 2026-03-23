import type { RouteRecordRaw } from 'vue-router';

const adminPromotionRoutes: RouteRecordRaw[] = [
  {
    path: '/promotion/vouchers', 
    name: 'admin-voucher-list',
    component: () => import('./pages/VoucherListPage.vue'), 
    meta: { 
      title: 'Quản lý Voucher',
      requiresAuth: true,
      permissions: ['VOUCHER_VIEW'] 
    }
  },
];

export default adminPromotionRoutes;