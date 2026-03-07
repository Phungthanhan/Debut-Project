import { RouterView } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';

const coachingRoutes: RouteRecordRaw[] = [
  {
    // 🔥 Sửa từ '/coaching' thành '/group-coaching' cho khớp với Backend Redirect
    path: '/group-coaching', 
    component: RouterView,
    children: [
      // 1. Màn hình Đăng ký
      {
        path: 'register',
        name: 'CoachingRegister',
        component: () => import('./pages/student/CoachingRegister.vue'),
        meta: { title: 'Đăng ký Coaching' }
      },
      // 2. Màn hình Trạng thái
      {
        path: 'my-status',
        name: 'MyCoachingStatus',
        component: () => import('./pages/student/CoachingMyStatus.vue'),
        meta: { title: 'Trạng thái ghép lớp' }
      },
      // 3. Kết quả thanh toán
      {
        path: 'payment-result', // Bây giờ nó sẽ là /group-coaching/payment-result
        name: 'CoachingPaymentResult',
        component: () => import('./pages/student/CoachingPaymentResult.vue'),
        meta: { title: 'Kết quả thanh toán' }
      },
      {
        path: 'my-class', // Bây giờ nó sẽ là /group-coaching/payment-result
        name: 'CoachingMyClass',
        component: () => import('./pages/student/CoachingMyClass.vue'),
        meta: { title: 'Kết quả thanh toán' }
      }
    ]
  },
  {
  path: '/admin/group-coaching',
  component: RouterView,
  children: [
    {
      path: 'requests', // -> /admin/group-coaching/requests
      name: 'AdminCoachingRequests',
      component: () => import('./pages/admin/AdminRequestQueue.vue'),
      meta: { title: 'Quản lý Hàng chờ' }
    },
    {
        path: 'matching', // -> /admin/group-coaching/matching
        name: 'AdminAiMatching',
        component: () => import('./pages/admin/AiMatchingDashboard.vue'),
        meta: { title: 'AI Matching Dashboard' }
    },
    {
        path: 'results', // -> /admin/group-coaching/results
        name: 'AdminAiResults',
        component: () => import('./pages/admin/AiMatchingResults.vue'),
        meta: { title: 'Kết quả AI Matching' }
      }
  ]
}
];

export default coachingRoutes;