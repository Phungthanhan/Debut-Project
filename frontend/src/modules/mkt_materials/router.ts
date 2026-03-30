import type { RouteRecordRaw } from 'vue-router';

// 1. ROUTE DÀNH CHO ADMIN (Nằm trong Layout Admin)
export const mktAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'mkt-materials',
    name: 'AdminMktManager',
    component: () => import('./pages/AdminMktManagerPage.vue'),
    meta: { 
      title: 'Quản lý Kho Tư liệu MKT',
      requiresAuth: true,
      permissions: ['MKT_MATERIAL_MANAGE'] 
    }
  }
];

// 2. ROUTE DÀNH CHO AFFILIATE (Nằm trong Internal Portal)
export const mktAffiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'mkt-materials', // Sẽ map thành /portal/mkt-materials
    name: 'AffiliateMktHub',
    component: () => import('./pages/AffiliateMktHubPage.vue'),
    meta: { 
      title: 'Kho Vũ Khí MKT',
      requiresAuth: true,
      permissions: ['MKT_MATERIAL_VIEW'] 
    }
  }
];