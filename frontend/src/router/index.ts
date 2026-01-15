import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
// Import Layouts
import MainLayout from '@/layouts/MainLayout.vue'
import AuthLayout from '@/layouts/AuthLayout.vue'

// Import Views (Lazy Load - Tối ưu)
// --- Nhóm Auth ---
const LoginView = () => import('@/views/auth/LoginView.vue')
const RegisterStudentView = () => import('@/views/auth/RegisterStudentView.vue')
const RegisterInstructorView = () => import('@/views/auth/RegisterInstructorView.vue')
const ForgotPasswordView = () => import('@/views/auth/ForgotPasswordView.vue')
const ResetPasswordView = () => import('@/views/auth/ResetPasswordView.vue')
const ProfileView = () => import('@/views/user/ProfileView.vue');
const ChangePasswordView = () => import('@/views/user/ChangePasswordView.vue');

// --- Nhóm Main ---
const DashboardView = () => import('@/views/DashboardView.vue')

const routes: RouteRecordRaw[] = [
  // =================================================================
  // 1. NHÓM PUBLIC / AUTH (Sử dụng AuthLayout)
  // =================================================================
  {
    path: '/auth',
    component: AuthLayout,
    redirect: '/auth/login', // Mặc định vào login
    children: [
      {
        path: 'login',
        name: 'login',
        component: LoginView,
        meta: { title: 'Đăng nhập' }
      },
      {
        path: 'register/student',
        name: 'register-student',
        component: RegisterStudentView,
        meta: { title: 'Đăng ký Học viên' }
      },
      {
        path: 'register/instructor',
        name: 'register-instructor',
        component: RegisterInstructorView,
        meta: { title: 'Đăng ký Giảng viên' }
      },
      {
        path: 'forgot-password',
        name: 'forgot-password',
        component: ForgotPasswordView,
        meta: { title: 'Quên mật khẩu' }
      },
      {
        path: 'reset-password', // Url sẽ là /auth/reset-password?token=...
        name: 'reset-password',
        component: ResetPasswordView,
        meta: { title: 'Đặt lại mật khẩu' }
      }
    ]
  },

  // =================================================================
  // 2. NHÓM PROTECTED / MAIN (Cần đăng nhập - Sử dụng MainLayout)
  // =================================================================
  {
    path: '/',
    component: MainLayout,
    meta: { requiresAuth: true }, // Đánh dấu cần login mới vào được
    children: [
      {
        path: '', // Trang chủ (Dashboard)
        name: 'dashboard',
        component: DashboardView,
        meta: { title: 'Tổng quan' }
      },
      {
        path: 'profile', // URL: /profile
        name: 'profile',
        component: ProfileView,
        meta: { title: 'Thông tin cá nhân' }
      },
      // [MỚI] Change Password Route (Có thể để con của profile hoặc ngang cấp)
      {
        path: 'user/change-password', 
        name: 'change-password',
        component: ChangePasswordView,
        meta: { title: 'Đổi mật khẩu' }
      }
    ]
  },

  // =================================================================
  // 3. CÁC TRANG LỖI (404)
  // =================================================================
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/views/NotFoundView.vue'), // Bạn cần tạo file này sau
    meta: { title: 'Không tìm thấy trang' }
  }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  // Tự động cuộn lên đầu trang khi chuyển route
  scrollBehavior(to, from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    } else {
      return { top: 0 }
    }
  }
})

// =================================================================
// 4. ROUTER GUARDS (Bảo vệ Route) - Quan trọng
// =================================================================
router.beforeEach((to, from, next) => {
  // Cập nhật Title trình duyệt
  document.title = `${to.meta.title} - GoalIn` || 'GoalIn Education'

  // Logic check token đơn giản (Sau này sẽ kết hợp Pinia AuthStore)
  const isAuthenticated = localStorage.getItem('accessToken')

  // Nếu route yêu cầu Auth mà chưa có token -> Đá về Login
  if (to.meta.requiresAuth && !isAuthenticated) {
    next({ name: 'login' })
  } 
  // Nếu đã login mà cố vào trang login/register -> Đá về Dashboard
  else if (to.path.startsWith('/auth') && isAuthenticated) {
    next({ name: 'dashboard' })
  } 
  else {
    next()
  }
})

export default router