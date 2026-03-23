import type { RouteRecordRaw } from 'vue-router';

const coachingRoutes: RouteRecordRaw[] = [
  // ==========================================
  // 1. PHE HỌC SINH (STUDENT ROUTES)
  // ==========================================
  {
    path: 'coaching-group/orientation',
    name: 'CoachingOrientation',
    component: () => import('./pages/OrientationSurveyPage.vue'),
    meta: { title: 'Khảo sát định hướng', requiresAuth: true }
  },
  {
    path: 'coaching-group/suggested-pathway',
    name: 'SuggestedPathway',
    component: () => import('./pages/SuggestedPathwayPage.vue'),
    meta: { title: 'Lộ trình đề xuất', requiresAuth: true }
  },
  {
    path: 'coaching-group/booking/:id',
    name: 'BlueprintBooking',
    component: () => import('./pages/PathwayBookingPage.vue'),
    meta: { title: 'Đăng ký & Chọn giờ', requiresAuth: true }
  },
  {
    path: 'coaching-group/payment-result', 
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
    path: 'coaching-group/matched/:id',
    name: 'MatchedCheckout',
    component: () => import('./pages/MatchedCheckoutPage.vue'),
    meta: { title: 'Xác nhận vào lớp', requiresAuth: true }
  },
  {
    path: 'coaching-group/wallet',
    name: 'MyCreditWallet',
    component: () => import('./pages/WalletPage.vue'),
    meta: { title: 'Ví tín dụng', requiresAuth: true }
  },
  {
    path: 'coaching-group/refund-request/:id',
    name: 'RefundRequest',
    component: () => import('./pages/RefundRequestPage.vue'),
    meta: { title: 'Yêu cầu hoàn tiền', requiresAuth: true }
  },

  // ==========================================
  // 2. PHE GIẢNG VIÊN (INSTRUCTOR ROUTES)
  // ==========================================
  {
    path: 'availability',
    name: 'CoachAvailability',
    component: () => import('./pages/AvailabilityManagerPage.vue'),
    meta: { title: 'Đăng ký Lịch rảnh', requiresAuth: true }
  },

  // ==========================================
  // 3. PHE QUẢN TRỊ (ADMIN / MANAGER ROUTES)
  // ==========================================
  {
    path: 'admin/coaching-group/tags',
    name: 'AdminTagManager',
    component: () => import('./pages/TagManagerPage.vue'),
    meta: { 
      title: 'Quản lý Thẻ (Tags)', 
      requiresAuth: true,
      requiresAdmin: true // Thêm cờ này để file permission/guard chặn user thường
    }
  },
  {
    path: 'admin/coaching-group/blueprints',
    name: 'AdminBlueprintBuilder',
    component: () => import('./pages/BlueprintBuilderPage.vue'),
    meta: { title: 'Tạo Giáo Trình (Blueprint)', requiresAuth: true, requiresAdmin: true }
  },
  
  // ==========================================
  // ROUTE MỚI: QUẢN LÝ GÓI LỘ TRÌNH (SẢN PHẨM BÁN)
  // ==========================================
  {
    path: 'admin/coaching-group/pathways',
    name: 'AdminPathwayManager',
    component: () => import('./pages/PathwayManagerPage.vue'),
    meta: { title: 'Cấu hình Gói Lộ Trình (Pathway)', requiresAuth: true, requiresAdmin: true }
  },
  // {
  //   path: 'admin/coaching-group/surveys/rules',
  //   name: 'AdminSurveyRuleEngine',
  //   component: () => import('./pages/SurveyRuleEnginePage.vue'),
  //   meta: { title: 'Cấu hình luật Khảo sát', requiresAuth: true, requiresAdmin: true }
  // },
  {
    path: 'admin/coaching-group/pool-heatmap',
    name: 'AdminPoolHeatmap',
    component: () => import('./pages/PoolHeatmapPage.vue'),
    meta: { title: 'Biểu đồ nhiệt Bể chờ', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'admin/coaching-group/pool-heatmaps',
    name: 'AdminPoolHeatmap',
    component: () => import('./pages/PoolHeatmapPages.vue'),
    meta: { title: 'Biểu đồ nhiệt Bể chờ', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'admin/coaching-group/withdrawals',
    name: 'AdminWithdrawalManager',
    component: () => import('./pages/WithdrawalManagerPage.vue'),
    meta: { title: 'Duyệt yêu cầu Rút tiền', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'admin/coaching-group/jobs',
    name: 'AdminJobControlPanel',
    component: () => import('./pages/JobControlPanelPage.vue'),
    meta: { title: 'Điều khiển Cronjob', requiresAuth: true, requiresAdmin: true }
  },
  {
    path: 'admin/coaching-group/draft-classes',
    name: 'AdminDraftClassManager',
    component: () => import('./pages/DraftClassManagerPage.vue'),
    meta: { title: 'Duyệt Lớp Đề Xuất (AI DRAFT)', requiresAuth: true, requiresAdmin: true }
  },
  // ... (các route Admin khác)
  
  // 1. Trang Quản lý Danh sách Khảo sát
  {
    path: 'admin/coaching-group/surveys',
    name: 'AdminSurveyManager',
    component: () => import('./pages/SurveyManagerPage.vue'),
    meta: { title: 'Quản lý Khảo sát', requiresAuth: true, requiresAdmin: true }
  },

  // 2. Trang Builder (Dùng chung cho cả Tạo mới và Sửa)
  {
    path: 'admin/coaching-group/surveys/builder/:id?', // Dấu ? nghĩa là param id không bắt buộc
    name: 'AdminSurveyBuilder',
    component: () => import('./pages/SurveyBuilderPage.vue'),
    meta: { title: 'Tạo/Sửa Khảo sát', requiresAuth: true, requiresAdmin: true }
  },

  {
    path: 'admin/coaching-group/class-manager',
    name: 'AdminCoachingClassManager',
    component: () => import('./pages/AdminClassManagerPage.vue'),
    meta: { title: 'Quản lý Lớp Coaching', requiresAuth: true, requiresAdmin: true }
  },

  {
    path: 'admin/coaching-group/refund-rules',
    name: 'AdminRefundRuleManager',
    component: () => import('./pages/RefundRuleManagerPage.vue'),
    meta: { title: 'Cấu hình Luật Hoàn Tiền', requiresAuth: true, requiresAdmin: true }
  },
];

export default coachingRoutes;