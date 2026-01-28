import type { RouteRecordRaw } from 'vue-router';

const discRoutes: RouteRecordRaw[] = [
  // ===========================================
  // 1. QUẢN LÝ ĐỀ THI (TEMPLATES)
  // ===========================================
  {
    path: 'admin/disc/templates', 
    name: 'DiscTemplateList',
    // Hãy đảm bảo đường dẫn import đúng với folder thực tế của bạn
    component: () => import('./pages/template/DiscTemplateList.vue'),
    meta: { title: 'Danh sách đề thi DISC' }
  },
  {
    // URL: /admin/disc/templates/create HOẶC /admin/disc/templates/123
    path: 'admin/disc/templates/:id', 
    name: 'DiscTemplateForm',
    component: () => import('./pages/template/DiscTemplateForm.vue'),
    meta: { 
      title: 'Cấu hình đề thi',
      activeMenu: '/admin/disc/templates' // Giữ sáng menu cha khi vào chi tiết
    }
  },

  // ===========================================
  // 2. QUẢN LÝ KẾT QUẢ (RESULTS) - [MỚI THÊM]
  // ===========================================
  {
    // Màn hình 3: Danh sách kết quả
    path: 'admin/disc/results',
    name: 'DiscResultList',
    // Lưu ý: Sửa lại đường dẫn import nếu bạn đặt file ở chỗ khác
    component: () => import('./pages/template/DiscResultList.vue'), 
    meta: { title: 'Quản lý kết quả thi' }
  },
  {
    // Màn hình 4: Chi tiết kết quả
    path: 'admin/disc/results/:id',
    name: 'DiscResultDetail',
    component: () => import('./pages/template/DiscResultDetail.vue'),
    meta: {
      title: 'Chi tiết bài làm',
      activeMenu: '/admin/disc/results' // Quan trọng: Để menu trái vẫn sáng ở mục "Quản lý kết quả"
    }
  },

  // ===========================================
  // 3. PREVIEW & PUBLIC TEST
  // ===========================================
  {
    // Admin xem trước (Có thể giữ trong layout Admin hoặc mở tab mới)
    path: 'admin/disc/templates/:id/preview',
    name: 'DiscPreview',
    component: () => import('./pages/template/components/DiscTestRunner.vue'),
    props: { mode: 'preview' }
  },
  
  // User làm bài (Public)
  // Lưu ý: Route này thường KHÔNG nằm trong children của AdminLayout 
  // mà nên nằm ở root router (cùng cấp với Login/404). 
  // Nhưng nếu bạn để tạm ở đây cũng được, chỉ là nó sẽ hiện cả Header/Sidebar của Admin.
  {
    path: 'disc/test/:code', // Bỏ chữ 'admin/' đi cho chuyên nghiệp
    name: 'PublicDiscTest',
    component: () => import('./pages/template/components/DiscTestRunner.vue'),
    props: { mode: 'public' },
    meta: { layout: 'blank' } // Gợi ý: Nếu bạn có cơ chế layout, set cái này để ẩn Sidebar đi
  },
];

export default discRoutes;