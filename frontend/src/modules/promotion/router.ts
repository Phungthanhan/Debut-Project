import type { RouteRecordRaw } from 'vue-router';

const adminPromotionRoutes: RouteRecordRaw[] = [
  {
    path: 'promotion/vouchers', // Đường dẫn con: /promotion/vouchers
    name: 'admin-voucher-list',
    component: () => import('./pages/VoucherListPage.vue'), // Đổi tên file cho chuẩn Page
    meta: { 
      title: 'Quản lý Voucher',
      requiresAuth: true,
      role: 'ADMIN' // Hoặc MANAGER tùy logic phân quyền
    }
  },
  // Nếu sau này có trang chi tiết hoặc history riêng thì thêm vào đây
];

export default adminPromotionRoutes;