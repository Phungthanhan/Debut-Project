import type { RouteRecordRaw } from 'vue-router';

const operatingRoutes: RouteRecordRaw[] = [
    {
        path: '/operator/dashboard',
        name: 'OperatorDashboard',
        component: () => import('./pages/OperatingDashboardPage.vue'),
        meta: {
            title: 'Lịch trực vận hành',
            requiresAuth: true,
            permissions: ['OPERATING_ACTION_EXECUTE']
        }
    },
    {
        // URL: /operator/console/101?type=CLASS
        path: '/operator/console/:id',
        name: 'OperatorConsole',
        component: () => import('./pages/OperatorConsolePage.vue'),
        meta: {
            title: 'Điều khiển lớp học',
            requiresAuth: true,
            permissions: ['OPERATING_ACTION_EXECUTE']
        }
    },
    {
        path: '/operator/notifications',
        name: 'OperatorNotifications',
        component: () => import('@/modules/notification/pages/NotificationPage.vue'),
        meta: {
            title: 'Thông báo',
            requiresAuth: true
        }
    }
];

export default operatingRoutes;