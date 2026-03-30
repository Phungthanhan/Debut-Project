// src/modules/lms_affiliate/router.ts
import type { RouteRecordRaw } from 'vue-router';

export const lmsAffiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'lms-dashboard', 
    name: 'AffiliateLmsDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'),
    meta: { title: 'Dashboard Học Tập', requiresAuth: true }
  },
  
  // 🔥 THÊM DÒNG NÀY: Route cho Lộ trình học tập (Learning Path)
  {
    path: 'lms-my-path',
    name: 'AffiliateMyLearningPath',
    component: () => import('./pages/MyLearningPathView.vue'), // Nhớ trỏ đúng tên file bạn vừa tạo nhé
    meta: { title: 'Lộ trình của tôi', requiresAuth: true }
  },

  // (Các route cũ giữ nguyên)
  {
    path: 'lms-courses',
    name: 'AffiliateLmsCourses',
    component: () => import('./pages/AffiliateCourseListPage.vue'),
    meta: { title: 'Danh sách khóa học', requiresAuth: true } // Đổi tên title cho đỡ nhầm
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