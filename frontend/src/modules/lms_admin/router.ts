import type { RouteRecordRaw } from 'vue-router';

export const lmsAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'lms-manager', 
    name: 'AdminLmsManager',
    component: () => import('./pages/LmsCourseManagerPage.vue'),
    meta: { 
      title: 'Quản lý Đào tạo', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  // 🔥 THÊM ROUTE MỚI CHO QUẢN LÝ HỎI ĐÁP (Q&A)
  {
    path: 'lms-qa',
    name: 'AdminLmsQA',
    component: () => import('./pages/LmsQAManagerPage.vue'),
    meta: { 
      title: 'Quản lý Hỏi đáp', 
      requiresAuth: true,
      requiresStaff: true 
    }
  },
  {
    path: 'lms-dashboard',
    name: 'AdminLmsDashboard',
    component: () => import('./pages/AdminLmsDashboardPage.vue'), // Đổi tên file cho khớp với Bước 1
    meta: { 
      title: 'Tổng quan Đào tạo', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'lms-paths',
    name: 'AdminLearningPaths',
    component: () => import('./pages/LmsPathManagerPage.vue'),
    meta: { title: 'Quản lý Lộ trình', requiresAuth: true }
  },
  {
    path: 'lms-assignments',
    name: 'AdminLmsAssignments',
    component: () => import('./pages/LmsAffiliateAssignmentPage.vue'),
    meta: { title: 'Điều phối Lộ trình', requiresAuth: true, requiresStaff: true }
  },
  {
    path: 'lms-questions', 
    name: 'AdminLmsQuestionBank',
    component: () => import('./pages/QuestionBankPage.vue'),
    meta: { 
      title: 'Ngân hàng câu hỏi', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'gamification-badges',
    name: 'AdminBadgeManagement',
    component: () => import('./pages/AdminBadgeManagement.vue'),
    meta: {
      title: 'Quản lý Huy hiệu',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'lms-grading',
    name: 'AdminLmsGrading',
    component: () => import('./pages/GradingManagerPage.vue'),
    meta: {
      title: 'Quản lý Chấm thi',
      requiresAuth: true,
      requiresStaff: true
    }
  },
];