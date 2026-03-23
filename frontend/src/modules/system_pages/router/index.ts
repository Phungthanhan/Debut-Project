// src/modules/system_pages/router/index.ts
import type { RouteRecordRaw } from 'vue-router';

const systemRoutes: RouteRecordRaw[] = [
  {
    path: '/404',
    name: 'not-found',
    component: () => import('../pages/NotFoundPage.vue'),
    meta: { title: '404 - Không tìm thấy' }
  },
  {
    path: '/403',
    name: 'forbidden',
    component: () => import('../pages/ForbiddenPage.vue'),
    meta: { title: '403 - Không có quyền truy cập' }
  },
  {
    path: '/500',
    name: 'server-error',
    component: () => import('../pages/ServerErrorPage.vue'),
    meta: { title: '500 - Lỗi hệ thống' }
  },
  {
    path: '/maintenance',
    name: 'maintenance',
    component: () => import('../pages/MaintenancePage.vue'),
    meta: { title: 'Bảo trì hệ thống' }
  },
  {
    path: '/coming-soon',
    name: 'coming-soon',
    component: () => import('../pages/ComingSoonPage.vue'),
    meta: { title: 'Sắp ra mắt' }
  }
];

export default systemRoutes;