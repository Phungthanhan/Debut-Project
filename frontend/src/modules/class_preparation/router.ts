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
        // URL: /classes/1004/dashboard
        path: 'classes/:id/dashboard',
        name: 'WorkshopDashboard',
        component: () => import('./pages/WorkshopDashboardPage.vue'),
        meta: { 
            title: 'Chuẩn bị lớp học',
            requiresAuth: true 
        }
    },
    {
        // [MỚI] URL cho Coaching 1-1
        path: 'coaching-sessions/:id/dashboard',
        name: 'CoachingDashboard',
        component: () => import('./pages/CoachingDashboardPage.vue'),
        meta: { title: 'Phiên Coaching 1-1' }
    }
];

export default classPrepRoutes;