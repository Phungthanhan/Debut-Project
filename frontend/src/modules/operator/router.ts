import type { RouteRecordRaw } from 'vue-router';

const operatingRoutes: RouteRecordRaw[] = [
    {
        // URL: /operator/dashboard
        path: 'operator/dashboard',
        name: 'OperatorDashboard',
        component: () => import('./pages/OperatingDashboardPage.vue'),
        meta: { 
            title: 'Lịch trực vận hành',
            requiresAuth: true 
        }
    },
    {
        // URL: /operator/console/101?type=CLASS
        // Màn hình chi tiết điều khiển lớp học
        path:    'operator/console/:id',
        name: 'OperatorConsole',
        // (File này chúng ta sẽ tạo ở bước tiếp theo, tạm thời define trước)
        component: () => import('./pages/OperatorConsolePage.vue'), 
        meta: { 
            title: 'Điều khiển lớp học',
            requiresAuth: true 
        }
    }
];

export default operatingRoutes;