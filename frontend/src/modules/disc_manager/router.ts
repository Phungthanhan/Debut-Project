import { RouterView } from 'vue-router'; // [QUAN TRỌNG 1] Import cái này
import type { RouteRecordRaw } from 'vue-router';

const discRoutes: RouteRecordRaw[] = [
  // ===========================================
  // GROUP 1: ADMIN MODULE (/admin/disc)
  // ===========================================
  {
    path: '/admin/disc',
    // Dùng một RouterView rỗng làm wrapper để render các route con
    component: RouterView,
    meta: { requiresAuth: true }, // Check quyền Admin cả cụm này
    children: [
      { path: '', redirect: 'templates' }, // Mặc định vào danh sách đề

      // --- 1. Quản lý Đề thi (Templates) ---
      {
        path: 'templates',
        name: 'DiscTemplateList',
        component: () => import('./pages/template/DiscTemplateList.vue'),
        meta: { title: 'Danh sách đề thi' }
      },
      {
        path: 'templates/:id',
        name: 'DiscTemplateForm',
        component: () => import('./pages/template/DiscTemplateForm.vue'),
        meta: { 
          title: 'Cấu hình đề thi',
          activeMenu: 'DiscTemplateList' // Giữ sáng menu cha
        }
      },
      // Preview (Admin xem trước)
      {
        path: 'templates/:id/preview',
        name: 'DiscPreview',
        component: () => import('./pages/components/DiscTestRunner.vue'),
        props: { mode: 'preview' }
      },

      // --- 2. Quản lý Kết quả (Results) ---
      {
        path: 'results',
        name: 'DiscResultList',
        component: () => import('./pages/template/DiscResultList.vue'),
        meta: { title: 'Quản lý kết quả thi' }
      },
      {
        path: 'results/:id',
        name: 'DiscResultDetail',
        component: () => import('./pages/template/DiscResultDetail.vue'),
        meta: { 
          title: 'Chi tiết bài làm',
          activeMenu: 'DiscResultList'
        }
      },

      // --- 3. Duyệt Báo cáo (Review Queue - Màn hình 10) ---
      // (Tôi thêm vào đây luôn để bạn đỡ quên, đường dẫn file giả định theo folder của bạn)
      {
        path: 'queue',
        name: 'DiscReviewQueue',
        component: () => import('./pages/template/DiscReviewQueuePage.vue'), 
        meta: { title: 'Duyệt báo cáo AI' }
      },
      {
        path: 'reports/:id/review',
        name: 'AdminReportEdit',
        component: () => import('./pages/template/DiscReportEditPage.vue'),
        meta: { 
          title: 'Chỉnh sửa báo cáo',
          activeMenu: 'DiscReviewQueue'
        }
      }
    ]
  },

  // ===========================================
  // GROUP 2: PUBLIC MODULE (Người dùng làm bài)
  // ===========================================
  {
    path: '/disc/test/:code',
    name: 'PublicDiscTest',
    // Giữ nguyên đường dẫn component của bạn
    component: () => import('./pages/components/DiscTestRunner.vue'),
    props: { mode: 'public' },
    meta: { 
      layout: 'blank', // Báo hiệu ẩn Sidebar/Header (tùy setup dự án của bạn)
      title: 'Bài trắc nghiệm DISC'
    }
  }
];

export default discRoutes;