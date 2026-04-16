//frontend/src/modules/class_preparation/router.ts
import type { RouteRecordRaw } from 'vue-router';

const classPrepRoutes: RouteRecordRaw[] = [
    {
        // [MỚI] Trang Lịch dạy (Màn hình 0)
        path: '/class-preparation/schedule', // URL: /class-preparation/schedule
        name: 'TeachingSchedule',
        component: () => import('./pages/TeachingSchedulePage.vue'),
        meta: {
            title: 'Lịch giảng dạy',
            requiresAuth: true
        }
    },
    {
        // Trang Dashboard Lớp học / Workshop -> Cần quyền CLASS_PREP_VIEW
        path: '/classes/:id/dashboard',
        name: 'WorkshopDashboard',
        component: () => import('./pages/WorkshopDashboardPage.vue'),
        meta: {
            title: 'Chuẩn bị lớp học',
            requiresAuth: true,
            permissions: ['CLASS_PREP_VIEW']
        }
    },
    {
        // Trang Dashboard Coaching 1-1 -> Cần quyền COACHING_PREP_VIEW
        path: '/coaching-sessions/:id/dashboard',
        name: 'CoachingDashboard',
        component: () => import('./pages/CoachingDashboardPage.vue'),
        meta: {
            title: 'Phiên Coaching 1-1',
            requiresAuth: true,
            permissions: ['COACHING_PREP_VIEW']
        }
    }
];

export default classPrepRoutes;