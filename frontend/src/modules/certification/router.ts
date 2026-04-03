import type { RouteRecordRaw } from 'vue-router';

// 1. Dành cho Admin (Nằm trong /admin layout)
export const adminCertificationRoutes: RouteRecordRaw[] = [
  {
    // Bỏ dấu / ở đầu để nó nối tiếp path của parent là /admin
    path: 'courses/:courseId/certificate-config', 
    name: 'CourseCertificateConfig',
    component: () => import('./pages/CourseCertConfigPage.vue'),
    meta: { 
      title: 'Cấu hình Phôi Chứng chỉ',
      requiresAuth: true,
      requiresStaff: true 
    }
  }
];

// 2. Dành cho Học viên (Nằm trong /enrollment layout)
export const studentCertificationRoutes: RouteRecordRaw[] = [
  {
    path: 'my-certificates', // Sẽ thành /enrollment/my-certificates
    name: 'MyCertificates',
    component: () => import('./pages/MyCertificatesPage.vue'),
    meta: { 
      title: 'Chứng chỉ của tôi',
      requiresAuth: true,
      roles: ['STUDENT']
    }
  }
];

// 3. Dành cho Public (Không cần đăng nhập, layout trống hoặc public layout)
export const publicCertificationRoutes: RouteRecordRaw[] = [
  {
    path: '/verify', // Để ở root level
    name: 'PublicCertificateVerify',
    component: () => import('./pages/PublicVerifyPage.vue'),
    meta: { 
      title: 'Tra cứu Chứng chỉ',
      requiresAuth: false 
    }
  }
];