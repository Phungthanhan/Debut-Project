import type { RouteRecordRaw } from 'vue-router';

const adminRoutes: RouteRecordRaw[] = [
  {
    // Đường dẫn: /admin/invitations
    path: 'admin/invitations', 
    name: 'AdminInvitations',
    component: () => import('@/modules/admin/pages/AdminInvitations.vue'),
    meta: { 
      requiresAuth: true,
      title: 'Quản lý lời mời nhân sự',
      role: 'ADMIN'
    }
  },
  // Sau này có thêm các trang admin khác thì thêm vào đây
  // { path: 'admin/users', ... }
];

export default adminRoutes;