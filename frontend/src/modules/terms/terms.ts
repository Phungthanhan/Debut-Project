import type { RouteRecordRaw } from 'vue-router';

const termsRoutes: RouteRecordRaw[] = [
  {
    path: 'terms',
    name: 'AdminTerms',
    component: () => import('../terms/pages/TermManagement.vue'),
    meta: {
      title: 'Quản lý Điều khoản & Nội quy',
      requiresAuth: true,
      // roles: ['SUPER_ADMIN'] // Mở ra nếu bạn có phân quyền
    }
  }
];

export default termsRoutes;