// src/modules/user/router.ts
import type { RouteRecordRaw } from 'vue-router';

const userRoutes: RouteRecordRaw[] = [
  {
    path: 'profile', // Lưu ý: Không có dấu / ở đầu để nó nối tiếp vào path cha
    name: 'profile',
    component: () => import('./pages/ProfileView.vue'),
    meta: { title: 'Thông tin cá nhân' }
  },
  {
    path: 'user/change-password',
    name: 'change-password',
    component: () => import('./pages/ChangePasswordView.vue'),
    meta: { title: 'Đổi mật khẩu' }
  }
];

export default userRoutes;