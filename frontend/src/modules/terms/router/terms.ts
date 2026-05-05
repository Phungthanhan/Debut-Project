import type { RouteRecordRaw } from 'vue-router';

const termsRoutes: RouteRecordRaw[] = [
  {
    path: 'terms', 
    name: 'AdminTerms',
    component: () => import('@/modules/terms/pages/TermManagement.vue'), 
    meta: { 
      title: 'Quản lý Điều khoản',
    }
  }
];

export default termsRoutes;