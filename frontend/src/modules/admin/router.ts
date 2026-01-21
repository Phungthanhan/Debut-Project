import type { RouteRecordRaw } from 'vue-router';
import UserDetailView from '@/modules/admin/pages/UserDetail.vue';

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
    },

  },
  {
    path: "/permissions",  // Đường dẫn sẽ là /permissions
    name: "permissions",
    component: () => import("@/modules/admin/pages/PermissionView.vue"),
    meta: { title: "Kiểm tra Quyền hạn" },
  },
  {
    path: '/admin/users/:id',
    name: 'UserDetail',
    component: UserDetailView,
    meta: { requiresAuth: true, roles: ['SUPER_ADMIN', 'OFFICE_ADMIN'] }
  },
  // Sau này có thêm các trang admin khác thì thêm vào đây
  // { path: 'admin/users', ... }
];

export default adminRoutes;