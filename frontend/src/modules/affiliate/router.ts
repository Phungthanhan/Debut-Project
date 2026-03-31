import type { RouteRecordRaw } from 'vue-router';

export const affiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'affiliate/dashboard',
    name: 'AffiliateDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'),
    meta: { 
      title: 'Tổng quan Thu nhập', 
      requiresAuth: true,
      // roles: ['AFFILIATE']
    }
  },
  {
    path: 'affiliate/my-path', // 🌟 THÊM MỚI: Lộ trình học tập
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
    // 🌟 ĐÃ SỬA: Trỏ về AffiliateLessonPage (Giao diện chia 2 cột có video và danh sách bài)
    component: () => import('./pages/AffiliateLessonPage.vue'), 
    meta: { title: 'Học tập', requiresAuth: true }
  },
  {
    path: 'affiliate/courses/:id/quiz',
    name: 'AffiliateQuizAttempt',
    // 🌟 ĐÃ SỬA: Trỏ về AffiliateQuizPage (Giao diện phòng thi chuẩn)
    component: () => import('./pages/AffiliateQuizPage.vue'), 
    meta: { title: 'Làm bài kiểm tra', requiresAuth: true }
  },
  {
    path: 'affiliate/my-leads',
    name: 'AffiliateMyLeads',
    component: () => import('./pages/AffiliateMyLeadsPage.vue'),
    meta: { title: 'Quản lý Khách Hàng', requiresAuth: true }
  },
  {
    path: 'affiliate/commissions',
    name: 'AffiliateCommissions',
    component: () => import('./pages/AffiliateCommissionPage.vue'),
    meta: { title: 'Ví & Thu Nhập', requiresAuth: true }
  },
  {
    path: 'affiliate/profile',
    name: 'AffiliateProfile',
    component: () => import('./pages/AffiliateKycPage.vue'),
    meta: { title: 'Hồ sơ & Thanh toán', requiresAuth: true }
  },
  {
    path: 'affiliate/withdraw',
    name: 'AffiliateWithdraw',
    component: () => import('./pages/AffiliateWithdrawPage.vue'),
    meta: { title: 'Yêu cầu Rút tiền', requiresAuth: true }
  }
];