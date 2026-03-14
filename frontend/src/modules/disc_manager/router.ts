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
          permissions: ['DISC_TEMPLATE_VIEW'] // 🛠️ Quyền xem danh sách đề
        }
      },
      {
        path: '/templates/:id',
        name: 'DiscTemplateForm',
        component: () => import('./pages/template/DiscTemplateForm.vue'),
        meta: {
          title: 'Cấu hình đề thi',
          activeMenu: 'DiscTemplateList',
          permissions: ['DISC_TEMPLATE_UPDATE'] // 🛠️ Quyền chỉnh sửa đề
        }
      },
      {
        path: '/templates/:id/preview',
        name: 'DiscPreview',
        component: () => import('./pages/components/DiscTestRunner.vue'),
        props: { mode: 'preview' },
        meta: {
          permissions: ['DISC_TEMPLATE_VIEW']
        }
      },

      // --- 2. Quản lý Kết quả (Results) ---
      {
        path: '/results',
        name: 'DiscResultList',
        component: () => import('./pages/template/DiscResultList.vue'),
        meta: {
          title: 'Quản lý kết quả thi',
          permissions: ['DISC_ATTEMPT_VIEW'] // 🛠️ Quyền xem danh sách kết quả
        }
      },
      {
        path: '/results/:id',
        name: 'DiscResultDetail',
        component: () => import('./pages/template/DiscResultDetail.vue'),
        meta: {
          title: 'Chi tiết bài làm',
          activeMenu: 'DiscResultList',
          permissions: ['DISC_ATTEMPT_VIEW']
        }
      },

      // --- 3. Duyệt Báo cáo (Review Queue) ---
      {
        path: '/queue',
        name: 'DiscReviewQueue',
        component: () => import('./pages/template/DiscReviewQueuePage.vue'),
        meta: {
          title: 'Duyệt báo cáo AI',
          permissions: ['DISC_REPORT_VIEW_QUEUE'] // 🛠️ Quyền vào hàng chờ duyệt
        }
      },
      {
        path: '/reports/:id/review',
        name: 'AdminReportEdit',
        component: () => import('./pages/template/DiscReportEditPage.vue'),
        meta: {
          title: 'Chỉnh sửa báo cáo',
          activeMenu: 'DiscReviewQueue',
          permissions: ['DISC_REPORT_EDIT_DRAFT'] // 🛠️ Quyền biên tập báo cáo
        }
      },

      // --- 4. Quản lý Ma trận Holland ---
      {
        path: '/holland-matrix',
        name: 'HollandMatrixManager',
        component: () => import('./pages/holland/HollandMatrixManager.vue'),
        meta: {
          title: 'Ma trận DISC x Holland',
          permissions: ['DISC_TEMPLATE_UPDATE'] // Sử dụng quyền update template chung
        }
      },

      // --- 5. Quản lý Khảo sát (Survey Builder) ---
      {
        path: '/surveys',
        name: 'SurveyList',
        component: () => import('./pages/survey/SurveyList.vue'),
        meta: {
          title: 'Quản lý Form khảo sát',
          permissions: ['DISC_SURVEY_VIEW']
        }
      },
      {
        path: '/surveys/:id/build',
        name: 'SurveyBuilder',
        component: () => import('./pages/survey/SurveyBuilder.vue'),
        meta: {
          title: 'Biên tập Form',
          activeMenu: 'SurveyList',
          permissions: ['DISC_SURVEY_UPDATE']
        }
      },

      // --- 6. Kho câu hỏi Holland ---
      {
        path: '/holland-questions',
        name: 'HollandQuestionList',
        component: () => import('./pages/holland/HollandQuestionList.vue'),
        meta: {
          title: 'Kho câu hỏi Holland',
          permissions: ['DISC_QUESTION_UPDATE'] // 🛠️ Quyền quản lý câu hỏi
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