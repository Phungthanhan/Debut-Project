import type { RouteRecordRaw } from "vue-router";

const adminRoutes: RouteRecordRaw[] = [
  {
    path: "/admin/invitations",
    name: "AdminInvitations",
    component: () => import("@/modules/user_management/pages/AdminInvitations.vue"),
    meta: {
      requiresAuth: true,
      title: "Quản lý lời mời nhân sự",
      permissions: ["USER_VIEW"], 
    },
  },
  {
    path: "/admin/users",
    component: () => import("@/modules/user_management/pages/UserManagement.vue"),
    meta: { requiresAuth: true, permissions: ["USER_VIEW"] },
  },
  {
    path: "/admin/users/:id",
    component: () => import("@/modules/user_management/pages/UserDetail.vue"),
    meta: { requiresAuth: true, permissions: ["USER_VIEW"] },
  },
  {
    path: "/admin/roles",
    component: () => import("@/modules/user_management/pages/RoleManagement.vue"),
    meta: { requiresAuth: true, permissions: ["ROLE_VIEW"] },
  },
  {
    path: '/admin/manage-admins', 
    component: () => import('@/modules/user_management/pages/CreateAdmin.vue'),
    meta: { requiresAuth: true, permissions: ['ADMIN_MANAGE'] } 
  }
];

export default adminRoutes;