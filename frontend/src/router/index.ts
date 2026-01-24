import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/modules/system_governance/stores/auth' // Đảm bảo bạn có store này

// =============================================================================
// 1. IMPORT LAYOUTS (Theo cấu trúc mới)
// =============================================================================
const MainLayout = () => import('@/layouts/MainLayout.vue')
const AuthLayout = () => import('@/layouts/AuthLayout.vue')
// AdminLayout bạn đã có trong src/layouts/AdminLayout.vue (theo ảnh)
const AdminLayout = () => import('@/layouts/AdminLayout.vue')

// =============================================================================
// 2. IMPORT MODULES & VIEWS
// =============================================================================

// A. Auth & User Views (User thường)
// Nếu auth module chưa có router riêng, ta import view trực tiếp ở đây
// Giả sử LoginView nằm trong modules/auth/pages/LoginView.vue (Kiểm tra lại đường dẫn thực tế của bạn)
// Folder 'user' nằm ở src/user chứ không phải src/modules/user
const UserDashboardView = () => import("@/modules/DashboardView.vue");

// NotFoundView cũng nằm trong folder user (theo ảnh bạn gửi)
const NotFoundView = () => import("@/modules/NotFoundView.vue");

// Tạm thời dùng Dashboard của user cho Admin luôn (hoặc trỏ về file Dashboard riêng nếu bạn tạo rồi)
const AdminDashboard = () => import("@/layouts/AdminLayout.vue");

const LoginView = () => import('@/modules/auth/pages/LoginView.vue')
const AdminUserView = () => import('@/modules/system_governance/pages/AdminUserView.vue')
const RolePermissionView = () => import('@/modules/system_governance/pages/RolePermissionView.vue')
const AuditLogView = () => import('@/modules/system_governance/pages/AuditLogView.vue')
const SystemConfigView = () => import('@/modules/system_governance/pages/SystemConfigView.vue')
const ReferralView = () => import('@/modules/system_governance/pages/ReferralView.vue')


// =============================================================================
// 3. DEFINE ROUTES
// =============================================================================
const routes: RouteRecordRaw[] = [
    // --- AUTH ---
    {
        path: '/auth',
        component: AuthLayout,
        children: [
            { 
                path: 'login', 
                name: 'login', 
                component: LoginView, 
                meta: { title: 'Đăng nhập' } 
            }
        ]
    },

    // --- USER MAIN ---
    {
        path: '/',
        component: MainLayout,
        meta: { requiresAuth: true }, // Yêu cầu đăng nhập cho toàn bộ MainLayout
        children: [
            {
                path: '',
                name: 'dashboard',
                component: UserDashboardView,
                meta: { title: 'Tổng quan' }
            },
            // Nối thêm router của User module vào đây nếu có
            // ...userRoutes
        ]
    },

    // --- SUPER ADMIN (SYSTEM GOVERNANCE) ---
    {
        path: '/super-admin',
        component: AdminLayout,
        meta: { 
            requiresAuth: true, 
            role: 'SUPER_ADMIN' // Chỉ Super Admin mới vào được
        },
        redirect: '/super-admin/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: AdminDashboard,
                meta: { title: 'Tổng quan Admin' }
            },
            {
                path: 'users',
                name: 'AdminUserManagement',
                component: AdminUserView,
                meta: { title: 'Quản lý người dùng' }
            },
            {
                path: 'roles',
                name: 'RoleManagement',
                component: RolePermissionView,
                meta: { title: 'Phân quyền & Vai trò' }
            },
            {
                path: 'audit-logs',
                name: 'AuditLogs',
                component: AuditLogView,
                meta: { title: 'Nhật ký hệ thống' }
            },
            {
                path: 'system-config',
                name: 'SystemConfig',
                component: SystemConfigView,
                meta: { title: 'Cấu hình hệ thống' }
            },
            {
                path: 'referrals',
                name: 'ReferralManagement',
                component: ReferralView,
                meta: { title: 'Quản lý Referral' }
            }
        ]
    },

    // --- 404 CATCH ALL ---
    {
        path: '/:pathMatch(.*)*',
        name: 'NotFound',
        component: NotFoundView,
        meta: { title: 'Không tìm thấy trang' }
    }
]

// =============================================================================
// 4. CREATE ROUTER
// =============================================================================
const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes,
    scrollBehavior(to, from, savedPosition) {
        return savedPosition || { top: 0 }
    }
})

// =============================================================================
// 5. NAVIGATION GUARDS (Middleware bảo vệ)
// =============================================================================
router.beforeEach(async (to, from, next) => {
    // 1. Cập nhật tiêu đề trang
    document.title = (to.meta.title as string) 
        ? `${to.meta.title} - GoalIn` 
        : 'GoalIn Education';

    // 2. Lấy Auth Store
    const authStore = useAuthStore();

    // 3. Kiểm tra yêu cầu đăng nhập
    if (to.meta.requiresAuth) {
        // Chưa có token -> Đá về login
        if (!authStore.accessToken) {
            return next({ name: 'login', query: { redirect: to.fullPath } });
        }
        
        // Có token nhưng chưa có info user -> Fetch profile
        if (!authStore.user) {
            try { 
                await authStore.fetchUserProfile(); 
            } catch (e) { 
                // Token hết hạn hoặc lỗi -> Logout & về login
                authStore.logout(); 
                return next({ name: 'login' }); 
            }
        }

        // Kiểm tra quyền (Role)
        if (to.meta.role) {
            const requiredRole = to.meta.role as string;
            // Chuyển role user thành chuỗi viết hoa để so sánh
            const userRoles = authStore.user?.roles || []; // Giả sử roles là mảng string hoặc object
            // Logic so sánh role (Tùy cấu trúc dữ liệu roles của bạn)
            // Ví dụ đơn giản: Check xem trong mảng role có chứa SUPER_ADMIN không
            const hasRole = JSON.stringify(userRoles).toUpperCase().includes(requiredRole.toUpperCase());
            
            if (!hasRole) {
                // Đăng nhập rồi nhưng không đủ quyền -> Về trang 404 hoặc trang báo lỗi quyền
                return next({ name: 'NotFound' }); // Hoặc trang 'Forbidden'
            }
        }
    }

    // 4. Chặn User đã đăng nhập quay lại trang Login
    if (to.path.startsWith('/auth') && authStore.accessToken) {
        const rolesString = JSON.stringify(authStore.user?.roles || []).toUpperCase();
        if (rolesString.includes('SUPER_ADMIN')) {
            return next({ name: 'AdminDashboard' });
        }
        return next({ name: 'dashboard' });
    }

    next();
});

export default router