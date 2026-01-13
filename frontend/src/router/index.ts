import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

// 1. Import Layouts
import MainLayout from '@/layouts/MainLayout.vue'
import AuthLayout from '@/layouts/AuthLayout.vue' // (Nếu bạn đã có file này)

// 2. Import Views (Nên dùng Lazy load để tối ưu tốc độ)
const LoginView = () => import('@/views/LoginView.vue')
const DashboardView = () => import('@/views/DashboardView.vue')

const routes: RouteRecordRaw[] = [
  // --- NHÓM 1: CÁC TRANG CẦN ĐĂNG NHẬP (Dùng MainLayout) ---
  {
    path: '/main',
    component: MainLayout, // MainLayout làm cha
    //redirect: '/dashboard', // Tự động chuyển vào dashboard nếu gõ domain gốc
    children: [
      {
        path: '', // Trùng với path cha, tức là trang chủ '/'
        name: 'dashboard',
        component: DashboardView,
        meta: { title: 'Tổng quan' }
      },
      // Sau này thêm các trang khác vào đây:
      // { path: 'users', component: ... }
    ]
  },

  // --- NHÓM 2: CÁC TRANG PUBLIC (Dùng AuthLayout hoặc không layout) ---
  {
    path: '/login',
    component: AuthLayout, // AuthLayout làm cha (nếu muốn chia đôi màn hình)
    children: [
      {
        path: '',
        name: 'login',
        component: LoginView,
        meta: { title: 'Đăng nhập' }
      }
    ]
  },
  
  // Hoặc nếu trang Login đứng một mình không cần Layout cha phức tạp:
  /*
  {
    path: '/login',
    name: 'login',
    component: LoginView
  }
  */
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router