// frontend/src/modules/public_pages/router/index.ts
import { type RouteRecordRaw } from 'vue-router';

const publicRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('../components/PublicLayout.vue'), 
    children: [
      {
        path: '',
        name: 'home',
        component: () => import('../pages/GoalinDarkHome.vue'),
        meta: { title: 'Trang chủ Goalin', requiresAuth: false }
      },
      {
        path: 'about-us',
        name: 'public-about-us',
        component: () => import('../pages/AboutUsPage.vue'),
        meta: { title: 'Về chúng tôi', requiresAuth: false }
      },
      {
        path: 'disc-method',
        name: 'public-disc-method',
        component: () => import('../pages/DiscIntroPage.vue'),
        meta: { title: 'Phương pháp DISC', requiresAuth: false }
      },
      {
        path: 'goalin-journey',
        name: 'public-user-guide',
        component: () => import('../pages/UserGuidePage.vue'),
        meta: { title: 'Hành trình Goalin', requiresAuth: false }
      },
      {
        path: 'lecturer-hiring',
        name: 'public-lecturer-hiring',
        component: () => import('../pages/LecturerRecruitmentPage.vue'),
        meta: { title: 'Tuyển dụng Giảng viên', requiresAuth: false }
      },
      {
        path: 'contact',
        name: 'public-contact',
        component: () => import('../pages/ContactPage.vue'),
        meta: { title: 'Liên hệ', requiresAuth: false }
      },
      {
        path: 'terms-of-service',
        name: 'public-terms',
        component: () => import('../pages/TermsOfServicePage.vue'),
        meta: { title: 'Điều khoản sử dụng', requiresAuth: false }
      },
      {
        path: 'privacy-policy',
        name: 'public-privacy',
        component: () => import('../pages/PrivacyPolicyPage.vue'),
        meta: { title: 'Chính sách bảo mật', requiresAuth: false }
      },
      {
        path: 'payment-policy',
        name: 'public-payment-policy',
        component: () => import('../pages/PaymentPolicyPage.vue'),
        meta: { title: 'Chính sách Thanh toán', requiresAuth: false }
      },
      {
        path: 'faq',
        name: 'public-faq',
        component: () => import('../pages/FaqPage.vue'),
        meta: { title: 'Câu hỏi thường gặp', requiresAuth: false }
      }
    ]
  }
];

export default publicRoutes;