import type { RouteRecordRaw } from "vue-router";

const adminRoutes: RouteRecordRaw[] = [
  {
    // Đường dẫn: /admin/invitations
    path: "admin/invitations",
    name: "AdminInvitations",
    component: () => import("@/modules/admin/pages/AdminInvitations.vue"),
    meta: {
      requiresAuth: true,
      title: "Quản lý lời mời nhân sự",
      role: "ADMIN",
    },
  },
  {
    path: "/admin/users",
    component: () => import("@/modules/admin/pages/UserManagement.vue"),
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN", "OFFICE_ADMIN"] },
  },
  {
    path: "/admin/users/:id",
    component: () => import("@/modules/admin/pages/UserDetail.vue"),
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN", "OFFICE_ADMIN"] },
  },
  {
    path: "/admin/roles",
    component: () => import("@/modules/admin/pages/RoleManagement.vue"),
    // ...
  },
  {
  path: '/admin/manage-admins',
  component: () => import('@/modules/admin/pages/CreateAdmin.vue'),
  meta: { requiresAuth: true, roles: ['SUPER_ADMIN'] } // Chỉ Super Admin mới vào được
}
  // Sau này có thêm các trang admin khác thì thêm vào đây
  // { path: 'admin/users', ... }
];

export default adminRoutes;
