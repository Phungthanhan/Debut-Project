import type { RouteRecordRaw } from 'vue-router';

export const affiliateRoutes: RouteRecordRaw[] = [
  {
    path: 'affiliate/dashboard',
    name: 'AffiliateDashboard',
    component: () => import('./pages/AffiliateDashboardPage.vue'),
    meta: { 
      title: 'Tổng quan Thu nhập', 
      requiresAuth: true,
      // roles: ['AFFILIATE'] // Bật lên nếu hệ thống của bạn có role riêng cho CTV
    }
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
    component: () => import('./pages/AffiliateCourseDetailPage.vue'),
    meta: { title: 'Học tập', requiresAuth: true }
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
  // 🔥 THÊM 2 ROUTE MỚI DƯỚI ĐÂY:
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
  },
  // Các router khác như /affiliate/courses, /affiliate/leads sẽ được thêm vào đây sau
  {
    path: 'affiliate/courses/:id/quiz', // Đường dẫn riêng cho việc làm bài
    name: 'AffiliateQuizAttempt',
    component: () => import('./pages/QuizAttemptPage.vue'),
    meta: { title: 'Làm bài kiểm tra', requiresAuth: true }
  },
];