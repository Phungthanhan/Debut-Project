// src/modules/interaction/router.ts
import { type RouteRecordRaw } from 'vue-router';

const interactionRoutes: RouteRecordRaw[] = [
  {
    path: '/community', // Đường dẫn sẽ là /community
    name: 'community',
    // Trỏ đến file view CommunityPage.vue bạn vừa tạo ở bước trước
    component: () => import('@/modules/interaction_feedback/pages/CommunityPage.vue'), 
    meta: {
      title: 'Cộng đồng & Workshop',
      requiresAuth: true,
    },
  },
  {
    path: '/my-activity', // Đường dẫn sẽ là /my-activity
    name: 'my-activity',
    // Trỏ đến file view MyActivityPage.vue bạn vừa tạo ở bước trước
    component: () => import('@/modules/interaction_feedback/pages/MyActivityPage.vue'),
    meta: {
      title: 'Hoạt động của tôi',
      requiresAuth: true,
    },
  },
];

export default interactionRoutes;