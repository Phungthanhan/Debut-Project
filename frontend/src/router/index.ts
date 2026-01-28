// src/router/index.ts
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

// 1. Import Layout Chính
import MainLayout from '@/layouts/MainLayout.vue'

// 2. Import Router Con
import authRoutes from '@/modules/auth/router'
import userRoutes from '@/modules/user/router'
import discRoutes from '@/modules/disc_manager/router'
// import discRoutes from '@/modules/disc/router' (Ví dụ cho module Disc sau này)

// 3. Define Routes Tổng
const routes: RouteRecordRaw[] = [
    // --- A. Nhóm Auth (Đã bao gồm Layout trong file con) ---
    ...authRoutes,

    // --- B. Nhóm Main (Gom các module dùng chung MainLayout vào đây) ---
    {
        path: '/',
        component: MainLayout,
        meta: { requiresAuth: true },
        children: [
            // Dashboard (Thường ít khi tách module, để luôn ở đây cũng được)
            {
                path: '',
                name: 'dashboard',
                component: () => import('@/modules/DashboardView.vue'),
                meta: { title: 'Tổng quan' }
            },
            
            // Nối dây module User vào children của MainLayout
            ...userRoutes,
            ...discRoutes,
            

            // Nối dây module Disc (Sau này)
            // ...discRoutes
        ]
    },

    

    // --- C. Catch All (404) ---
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

// --- 4. Guards (Giữ nguyên logic của bạn) ---
router.beforeEach((to, from, next) => {
    document.title = `${to.meta.title} - GoalIn` || 'GoalIn Education'
    const isAuthenticated = localStorage.getItem('accessToken')

    if (to.meta.requiresAuth && !isAuthenticated) {
        next({ name: 'login' })
    } 
    else if (to.path.startsWith('/auth') && isAuthenticated) {
        next({ name: 'dashboard' })
    } 
    else {
        next()
    }
})

export default router