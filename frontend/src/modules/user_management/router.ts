import type { RouteRecordRaw } from "vue-router";

const adminRoutes: RouteRecordRaw[] = [
  {
    path: "/admin/invitations",
    name: "AdminInvitations",
    component: () => import("@/modules/user_management/pages/AdminInvitations.vue"),
    meta: {
      requiresAuth: true,
      title: "Quản lý lời mời nhân sự",
      role: "ADMIN",
    },
  },
  {
    path: "/admin/users",
    component: () => import("@/modules/user_management/pages/UserManagement.vue"),
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN", "OFFICE_ADMIN"] },
  },
  {
    path: "/admin/users/:id",
    component: () => import("@/modules/user_management/pages/UserDetail.vue"),
    meta: { requiresAuth: true, roles: ["SUPER_ADMIN", "OFFICE_ADMIN"] },
  },
  {
    path: "/admin/roles",
    component: () => import("@/modules/user_management/pages/RoleManagement.vue"),
    // ...
  },
  {
  path: '/admin/manage-admins',
  component: () => import('@/modules/user_management/pages/CreateAdmin.vue'),
  meta: { requiresAuth: true, roles: ['SUPER_ADMIN'] } // Chỉ Super Admin mới vào được
}
  // Sau này có thêm các trang admin khác thì thêm vào đây
  // { path: 'admin/users', ... }
];

export default adminRoutes;
