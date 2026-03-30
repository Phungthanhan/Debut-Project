// src/modules/lms_affiliate/router.ts
import type { RouteRecordRaw } from 'vue-router';

export const lmsAffiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'lms-dashboard', 
    name: 'AffiliateLmsDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'),
    meta: { title: 'Dashboard Học Tập', requiresAuth: true }
  },
  {
    path: 'lms-courses',
    name: 'AffiliateLmsCourses',
    component: () => import('./pages/AffiliateCourseListPage.vue'),
    meta: { title: 'Lộ trình học tập', requiresAuth: true }
  },
  {
    path: 'lms-courses/:id/lessons',
    name: 'AffiliateLessonPlayer',
    component: () => import('./pages/AffiliateLessonPage.vue'), 
    meta: { title: 'Bài giảng', requiresAuth: true }
  },
  {
    path: 'lms-courses/:id/quiz',
    name: 'AffiliateQuiz',
    component: () => import('./pages/AffiliateQuizPage.vue'),
    meta: { title: 'Bài kiểm tra năng lực' }
  }
];