// frontend/src/modules/coaching_group/router.ts
import type { RouteRecordRaw } from 'vue-router';

// ==========================================
// 1. PHE HỌC VIÊN (STUDENT ROUTES)
// Tự động nối vào: /enrollment/...
// ==========================================
export const coachingStudentRoutes: RouteRecordRaw[] = [
  {
    path: 'coaching-group/orientation',//ok
    name: 'CoachingOrientation',
    component: () => import('./pages/OrientationSurveyPage.vue'),
    meta: { title: 'Khảo sát định hướng', requiresAuth: true }
  },
  {
    path: 'coaching-group/suggested-pathway',//ok
    name: 'SuggestedPathway',
    component: () => import('./pages/SuggestedPathwayPage.vue'),
    meta: { title: 'Lộ trình đề xuất', requiresAuth: true }
  },
  {
    path: 'coaching-group/booking/:id',//ok
    name: 'BlueprintBooking',
    component: () => import('./pages/PathwayBookingPage.vue'),
    meta: { title: 'Đăng ký & Chọn giờ', requiresAuth: true }
  },
  {
    path: 'coaching-group/payment-result', //ok
    name: 'CoachingPaymentResult',
    component: () => import('./pages/PaymentResultPage.vue'),
    meta: { title: 'Kết quả thanh toán', requiresAuth: true }
  },
  {
    path: 'coaching-group/waiting-pool',
    name: 'WaitingPool',
    component: () => import('./pages/WaitingPoolPage.vue'),
    meta: { title: 'Trạng thái bể chờ', requiresAuth: true }
  },
  {
    path: 'coaching-group/matched/:id',//ok
    name: 'MatchedCheckout',
    component: () => import('./pages/MatchedCheckoutPage.vue'),
    meta: { title: 'Xác nhận vào lớp', requiresAuth: true }
  },
  {
    path: '/wallet',//ok
    name: 'MyCreditWallet',
    component: () => import('./pages/WalletPage.vue'),
    meta: { title: 'Ví tín dụng', requiresAuth: true }
  },
  {
    path: 'coaching-group/refund-request/:id',//ok
    name: 'RefundRequest',
    component: () => import('./pages/RefundRequestPage.vue'),
    meta: { title: 'Yêu cầu hoàn tiền', requiresAuth: true }
  }
];

// ==========================================
// 2. PHE QUẢN TRỊ (ADMIN / MANAGER ROUTES)
// Tự động nối vào: /admin/...
// ==========================================
export const coachingAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'coaching-group/tags',//ok
    name: 'AdminTagManager',
    component: () => import('./pages/TagManagerPage.vue'),
    meta: { 
      title: 'Quản lý Thẻ (Tags)', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_TAG_VIEW']
    }
  },
  {
    path: 'coaching-group/blueprints',//ok
    name: 'AdminBlueprintBuilder',
    component: () => import('./pages/BlueprintBuilderPage.vue'),
    meta: { 
      title: 'Tạo Giáo Trình (Blueprint)', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_PRODUCT_VIEW']
    }
  },
  {
    path: 'coaching-group/pathways',//ok
    name: 'AdminPathwayManager',
    component: () => import('./pages/PathwayManagerPage.vue'),
    meta: { 
      title: 'Cấu hình Gói Lộ Trình (Pathway)', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_PRODUCT_VIEW']
    }
  },
  {
    path: 'coaching-group/pool-heatmap',//ok
    name: 'AdminPoolHeatmap',
    component: () => import('./pages/PoolHeatmapPages.vue'),
    meta: { 
      title: 'Biểu đồ nhiệt Bể chờ', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_POOL_VIEW'] 
    }
  },
  {
    path: 'coaching-group/withdrawals',//ok
    name: 'AdminWithdrawalManager',
    component: () => import('./pages/WithdrawalManagerPage.vue'),
    meta: { 
      title: 'Duyệt yêu cầu Rút tiền', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_FINANCE_VIEW'] 
    }
  },
  {
    path: 'coaching-group/surveys',//ok
    name: 'AdminSurveyManager',
    component: () => import('./pages/SurveyManagerPage.vue'),
    meta: { 
      title: 'Quản lý Khảo sát', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_SURVEY_VIEW']
    }
  },
  {
    path: 'coaching-group/surveys/builder/:id?',//ok
    name: 'AdminSurveyBuilder',
    component: () => import('./pages/SurveyBuilderPage.vue'),
    meta: { 
      title: 'Tạo/Sửa Khảo sát', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_SURVEY_MANAGE'] 
    }
  },
  {
    path: 'coaching-group/class-manager',//ok
    name: 'AdminCoachingClassManager',
    component: () => import('./pages/AdminClassManagerPage.vue'),
    meta: { 
      title: 'Quản lý Lớp Coaching', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_CLASS_VIEW']
    }
  },
  {
    path: 'coaching-group/refund-rules',//ok
    name: 'AdminRefundRuleManager',
    component: () => import('./pages/RefundRuleManagerPage.vue'),
    meta: { 
      title: 'Cấu hình Luật Hoàn Tiền', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_REFUND_RULE_VIEW']
    }
  },
  // Thêm route này vào dưới route 'AdminSurveyBuilder'
  {
    path: 'coaching-group/surveys/analytics/:id',
    name: 'AdminSurveyAnalytics',
    component: () => import('./pages/SurveyAnalyticsPage.vue'),
    meta: { 
      title: 'Thống kê Khảo sát', 
      requiresAuth: true, 
      requiresAdmin: true,
      permissions: ['COACHING_SURVEY_VIEW'] 
    }
  },
];

export const coachingInstructorRoutes: RouteRecordRaw[] = [
  {
    path: 'coaching-group/availability',
    name: 'InstructorAvailabilityManager',
    component: () => import('./pages/AvailabilityManagerPage.vue'),
    meta: { 
      title: 'Quản lý Lịch Rảnh', 
      requiresAuth: true, 
      requiresInstructor: true // Bắt buộc user role là Giảng viên
    }
  }
];