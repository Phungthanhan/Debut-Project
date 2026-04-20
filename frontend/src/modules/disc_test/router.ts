import UserLayout from '@/layouts/UserLayout.vue';
import type { RouteRecordRaw } from 'vue-router';

// Import Layouts (Lazy load để tối ưu performance)
const FocusLayout = () => import('@/layouts/FocusLayout.vue');

const discTestRoutes: RouteRecordRaw[] = [
    // ===========================================
    // NHÓM 1: GIAO DIỆN CLIENT (Có Menu ngang, Footer)
    // Dành cho: Thư viện, Giới thiệu, Xem kết quả
    // ===========================================
    {
        path: '/disc',
        component: UserLayout,
        redirect: '/disc/library', // Mặc định vào thư viện
        children: [
            {
                // URL: /disc/library
                path: 'library',
                name: 'DiscLibrary',
                // Đường dẫn file dựa trên cấu trúc bạn cung cấp
                component: () => import('./pages/DiscLibraryPage.vue'),
                meta: {
                    title: 'Thư viện bài Test',
                    requiresAuth: false // Cho phép khách xem
                }
            },
            {
                // URL: /disc/intro/1
                path: 'intro/:id',
                name: 'DiscInstruction',
                component: () => import('./pages/DiscIntroPage.vue'), // Bạn cần tạo file này
                meta: {
                    title: 'Chi tiết bài Test',
                    requiresAuth: false
                }
            },
            {
                // URL: /disc/result/505
                path: 'result/:id',
                name: 'DiscResult',
                component: () => import('./pages/DiscResultPage.vue'), // Bạn cần tạo file này
                meta: {
                    title: 'Kết quả đánh giá',
                    requiresAuth: true // Cần login để xem kết quả (hoặc tùy logic guest)
                }
            },
            {
                path: 'payment/:id',
                name: 'DiscPayment',
                component: () => import('./pages/DiscPaymentPage.vue'),
                meta: {
                    title: 'Thanh toán & Voucher',
                    requiresAuth: true // Cần login để thanh toán
                }
            },
            {
                // URL: /disc/my-results
                path: 'my-results',
                name: 'DiscMyHistory',
                component: () => import('./pages/DiscHistoryPage.vue'), // Trang lịch sử thi
                meta: {
                    title: 'Lịch sử làm bài',
                    requiresAuth: true
                }
            },
            {
                // URL: /disc/invite/XYZ-123-ABC
                path: 'invite/:token',
                name: 'DiscInvite',
                component: () => import('./pages/DiscInvitePage.vue'),
                meta: {
                    title: 'Lời mời làm bài Test',
                    requiresAuth: false
                }
            },
            // Trong children của /disc
            {
                path: 'internal',
                name: 'DiscInternal',
                component: () => import('./pages/DiscInternalPage.vue'),
                meta: {
                    title: 'Cổng nội bộ',
                    requiresAuth: true // Bắt buộc phải login mới vào được
                }
            },
            {
                // 🔥 Route MỚI để đón VNPAY
                path: 'payment-result',
                name: 'DiscPaymentResult',
                component: () => import('./pages/DiscPaymentResultPage.vue'),
                meta: {
                    title: 'Kết quả thanh toán',
                    requiresAuth: false // Không bắt buộc auth để tránh lỗi redirect
                }
            },
            {
                // URL: /disc/hollandintro
                path: 'hollandintro', // BỎ /:id ĐI NHÉ BẠN
                name: 'HollandIntro',
                component: () => import('./pages/HollandIntroPage.vue'),
                meta: {
                    title: 'Hướng dẫn bài Test Holland',
                    requiresAuth: false // Hoặc true tùy vào logic bảo vệ route của bạn
                }
            },
        ]
    },

    // ===========================================
    // NHÓM 2: GIAO DIỆN TẬP TRUNG (Focus Mode)
    // Dành cho: Màn hình làm bài thi (Không menu, không footer)
    // ===========================================
    {
        path: '/disc/exam',
        component: FocusLayout,
        children: [
            {
                // URL: /disc/exam/sess_abc123
                path: ':sessionId',
                name: 'DiscExam',
                component: () => import('./pages/DiscExamPage.vue'), // Bạn cần tạo file này
                meta: {
                    title: 'Đang làm bài...',
                    requiresAuth: true, // Bắt buộc login
                    hideScroll: true // Option thêm nếu muốn chặn scroll
                }
            },
            // Trong mảng children của FocusLayout (Bên dưới DiscExam)
            {
                path: 'holland',
                name: 'HollandExam',
                component: () => import('./pages/HollandExamPage.vue'),
                meta: { title: 'Trắc nghiệm Holland', requiresAuth: true }
            },
            {
                path: 'survey/:id',
                name: 'SurveyExam',
                component: () => import('./pages/SurveyExamPage.vue'),
                meta: { title: 'Khảo sát thông tin', requiresAuth: true }
            },
            {
                path: 'generating/:id',
                name: 'ReportGenerating',
                component: () => import('./pages/ReportGeneratingPage.vue'),
                meta: { title: 'Đang phân tích dữ liệu...', requiresAuth: true }
            }
        ]
    }
];

export default discTestRoutes;