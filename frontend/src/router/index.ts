// src/router/index.ts
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

// 1. Import Layout Chính (Dành cho Admin)
import MainLayout from '@/layouts/MainLayout.vue'

// 2. Import Router Con
import authRoutes from '@/modules/auth/router'
import userRoutes from '@/modules/user/router'
import discManagerRoutes from '@/modules/disc_manager/router' // Đổi tên biến cho rõ nghĩa là quản lý
import discTestRoutes from '@/modules/disc_test/router'; // Module Client làm bài
import operatingRoutes from '@/modules/operator/router';
import classPrepRoutes from '@/modules/class_preparation/router';

// 3. Define Routes Tổng
const routes: RouteRecordRaw[] = [
    // --- A. Nhóm Auth (Login/Register - Layout riêng) ---
    ...authRoutes,

    // --- B. Nhóm Client Disc Test (Layout Client/Focus riêng) ---
    // [QUAN TRỌNG] Đặt ở đây để nó dùng Layout riêng, không dính Sidebar Admin
    ...discTestRoutes,

    // --- C. Nhóm Admin/Main (Dùng MainLayout có Sidebar) ---
    {
        path: '/',
        component: MainLayout,
        meta: { requiresAuth: true },
        children: [
            {
                path: '',
                name: 'dashboard',
                component: () => import('@/modules/DashboardView.vue'),
                meta: { title: 'Tổng quan' }
            },
            
            // Module User
            ...userRoutes,
            
            // Module Quản lý DISC (Admin)
            ...discManagerRoutes, 

            // [MỚI] Module Vận hành (Operator)
            // Nhúng vào đây để hưởng chung Layout Admin (Sidebar, Header)
            ...operatingRoutes,

            ...classPrepRoutes,
        ]
    },

    // --- D. Catch All (404) ---
    {
        path: '/:pathMatch(.*)*',
        name: 'not-found',
        component: () => import('@/modules/NotFoundView.vue'),
        meta: { title: 'Không tìm thấy trang' }
    }
]

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior(to, from, savedPosition) {
        return savedPosition || { top: 0 }
    }
})

// --- 4. Guards ---
router.beforeEach((to, from, next) => {
    document.title = (to.meta.title as string) 
        ? `${to.meta.title} - GoalIn` 
        : 'GoalIn Education';
        
    const isAuthenticated = localStorage.getItem('accessToken')

    // Logic chặn Login
    if (to.meta.requiresAuth && !isAuthenticated) {
        next({ name: 'login' })
    } 
    // Logic chặn user đã login quay lại trang login
    else if (to.path.startsWith('/auth') && isAuthenticated) {
        // Nếu là user thường thì về trang thư viện, Admin thì về dashboard
        // Tạm thời cứ về dashboard hoặc trang chủ
        next({ path: '/' }) 
    } 
    else {
        next()
    }
})

export default router