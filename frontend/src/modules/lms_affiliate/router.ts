import type { RouteRecordRaw } from 'vue-router';

export const lmsAffiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'affiliate/my-path', 
    name: 'AffiliateMyPath',
    component: () => import('./pages/MyLearningPathView.vue'),
    meta: { title: 'Lộ trình của tôi', requiresAuth: true }
  },
  {
    path: 'affiliate/courses',
    name: 'AffiliateCourses',
    component: () => import('./pages/AffiliateCourseListPage.vue'),
    meta: { title: 'Thư viện Đào tạo', requiresAuth: true }
  },
  {
    path: 'affiliate/courses/:id',
    name: 'AffiliateCourseDetail',
    component: () => import('./pages/AffiliateLessonPage.vue'), 
    meta: { title: 'Học tập', requiresAuth: true }
  },
  {
    path: 'affiliate/courses/:id/quiz',
    name: 'AffiliateQuizAttempt',
    component: () => import('./pages/AffiliateQuizPage.vue'), 
    meta: { title: 'Làm bài kiểm tra', requiresAuth: true }
  },
  {
    path: 'affiliate/affiliatedashboard',
    name: 'AffiliateDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'), 
    meta: { title: 'Bảng điều khiển', requiresAuth: true }
  },
  // 🔥 THÊM ROUTE BẢNG XẾP HẠNG VÀO ĐÂY:
  {
    path: 'affiliate/leaderboard',
    name: 'AffiliateLeaderboard',
    component: () => import('./pages/AffiliateLeaderboardPage.vue'), 
    meta: { title: 'Bảng Vàng Vinh Danh', requiresAuth: true }
  },
  {
    path: ':id/quiz-review',
    name: 'AffiliateQuizReview',
    component: () => import('../lms_affiliate/pages/AffiliateQuizReviewPage.vue'),
    meta: {
      title: 'Xem lại bài thi',
      requiresAuth: true
    }
  },
];