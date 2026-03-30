import type { RouteRecordRaw } from 'vue-router';

export const lmsAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'lms-manager', // Sẽ được nối vào layout Admin thành /admin/lms-manager
    name: 'AdminLmsManager',
    component: () => import('./pages/LmsCourseManagerPage.vue'),
    meta: { 
      title: 'Quản lý Đào tạo', 
      requiresAuth: true,
      requiresStaff: true
    }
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
];