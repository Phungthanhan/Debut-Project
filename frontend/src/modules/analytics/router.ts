import type { RouteRecordRaw } from 'vue-router';

export const analyticsRoutes: RouteRecordRaw[] = [
  {
    path: 'analytics', // Sẽ được map thành /admin/analytics
    name: 'LmsAnalyticsDashboard',
    component: () => import('./pages/LmsDashboardPage.vue'),
    meta: { 
      title: 'Báo cáo & Phân tích LMS',
      requiresAuth: true,
    }
  }
];