import { RouterView } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';

const discRoutes: RouteRecordRaw[] = [
  // ===========================================
  // GROUP 1: ADMIN MODULE (/admin/disc)
  // ===========================================
  {
    path: '/admin/disc',
    component: RouterView,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: 'templates' },

      // --- 1. Quản lý Đề thi (Templates) ---
      {
        path: '/templates',
        name: 'DiscTemplateList',
        component: () => import('./pages/template/DiscTemplateList.vue'),
        meta: {
          title: 'Danh sách đề thi',
          permissions: ['DISC_TEMPLATE_VIEW'] // Chuẩn BE
        }
      },
      {
        path: '/templates/:id',
        name: 'DiscTemplateForm',
        component: () => import('./pages/template/DiscTemplateForm.vue'),
        meta: {
          title: 'Cấu hình đề thi',
          activeMenu: 'DiscTemplateList',
          permissions: ['DISC_TEMPLATE_UPDATE'] // Chuẩn BE
        }
      },
      {
        path: '/templates/:id/preview',
        name: 'DiscPreview',
        component: () => import('./pages/components/DiscTestRunner.vue'),
        props: { mode: 'preview' },
        meta: {
          permissions: ['DISC_TEMPLATE_VIEW'] // Chuẩn BE
        }
      },

      // --- 2. Quản lý Kết quả (Results) ---
      {
        path: '/results',
        name: 'DiscResultList',
        component: () => import('./pages/template/DiscResultList.vue'),
        meta: {
          title: 'Quản lý kết quả thi',
          // 🛠️ ĐÃ SỬA: Từ DISC_ATTEMPT_VIEW -> DISC_ATTEMPT_VIEW_LIST
          permissions: ['DISC_ATTEMPT_VIEW_LIST'] 
        }
      },
      {
        path: '/results/:id',
        name: 'DiscResultDetail',
        component: () => import('./pages/template/DiscResultDetail.vue'),
        meta: {
          title: 'Chi tiết bài làm',
          activeMenu: 'DiscResultList',
          // 🛠️ ĐÃ SỬA: Từ DISC_ATTEMPT_VIEW -> DISC_ATTEMPT_VIEW_DETAIL
          permissions: ['DISC_ATTEMPT_VIEW_DETAIL'] 
        }
      },

      // --- 3. Duyệt Báo cáo (Review Queue) ---
      {
        path: '/queue',
        name: 'DiscReviewQueue',
        component: () => import('./pages/template/DiscReviewQueuePage.vue'),
        meta: {
          title: 'Duyệt báo cáo AI',
          permissions: ['DISC_REPORT_VIEW_QUEUE'] // Chuẩn BE
        }
      },
      {
        path: '/reports/:id/review',
        name: 'AdminReportEdit',
        component: () => import('./pages/template/DiscReportEditPage.vue'),
        meta: {
          title: 'Chỉnh sửa báo cáo',
          activeMenu: 'DiscReviewQueue',
          permissions: ['DISC_REPORT_EDIT_DRAFT'] // Chuẩn BE
        }
      },

      // --- 4. Quản lý Ma trận Holland ---
      {
        path: '/holland-matrix',
        name: 'HollandMatrixManager',
        component: () => import('./pages/holland/HollandMatrixManager.vue'),
        meta: {
          title: 'Ma trận DISC x Holland',
          // 🛠️ ĐÃ SỬA: Dùng đúng file HollandPermissions.java
          permissions: ['HOLLAND_MATRIX_VIEW'] 
        }
      },

      // --- 5. Quản lý Khảo sát (Survey Builder) ---
      {
        path: '/surveys',
        name: 'SurveyList',
        component: () => import('./pages/survey/SurveyList.vue'),
        meta: {
          title: 'Quản lý Form khảo sát',
          // 🛠️ ĐÃ SỬA: Từ DISC_SURVEY_VIEW -> SURVEY_VIEW
          permissions: ['SURVEY_VIEW'] 
        }
      },
      {
        path: '/surveys/:id/build',
        name: 'SurveyBuilder',
        component: () => import('./pages/survey/SurveyBuilder.vue'),
        meta: {
          title: 'Biên tập Form',
          activeMenu: 'SurveyList',
          // 🛠️ ĐÃ SỬA: Từ DISC_SURVEY_UPDATE -> SURVEY_MANAGE
          permissions: ['SURVEY_MANAGE'] 
        }
      },

      // --- 6. Kho câu hỏi Holland ---
      {
        path: '/holland-questions',
        name: 'HollandQuestionList',
        component: () => import('./pages/holland/HollandQuestionList.vue'),
        meta: {
          title: 'Kho câu hỏi Holland',
          // 🛠️ ĐÃ SỬA: Từ DISC_QUESTION_UPDATE -> HOLLAND_QUESTION_VIEW (hoặc MANAGE)
          permissions: ['HOLLAND_QUESTION_VIEW'] 
        }
      },
    ]
  },

  // ===========================================
  // GROUP 2: PUBLIC MODULE (Người dùng làm bài)
  // ===========================================
  {
    path: '/disc/test/:code',
    name: 'PublicDiscTest',
    component: () => import('./pages/components/DiscTestRunner.vue'),
    props: { mode: 'public' },
    meta: {
      layout: 'blank',
      title: 'Bài trắc nghiệm DISC'
    }
  }
];

export default discRoutes;