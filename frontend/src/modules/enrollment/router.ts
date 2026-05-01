import type { RouteRecordRaw } from 'vue-router';

// Lazy Load Components
const ServicePackages = () => import('./pages/ServicePackages.vue');
const PackageDetail = () => import('./pages/PackageDetailPage.vue');
const PaymentResult = () => import('./pages/PaymentResult.vue');
const MyLearning = () => import('./pages/MyLearningPage.vue');
const DetailPublicClass = () => import('./pages/DetailPublicClass.vue');
const AllPackages = () => import('./pages/AllPackages.vue');

export const enrollmentRoutes: RouteRecordRaw[] = [
  {
    path: 'packages', // Đường dẫn tương đối (sẽ nối với path cha)
    name: 'EnrollmentPackages',
    component: ServicePackages,
    meta: { title: 'Gói dịch vụ' }
  },
  {
    path: 'packages/:id',
    name: 'PackageDetail',
    component: PackageDetail,
    meta: { title: 'Chi tiết khóa học' }
  },
  {
    path: 'payment-result', 
    name: 'PaymentResult',
    component: PaymentResult,
    meta: { title: 'Kết quả thanh toán' }
  },
  {
    path: 'my-learning',
    name: 'MyLearning',
    component: MyLearning,
    meta: { title: 'Khóa học của tôi' }
  },
  {
    path: 'course/:id',
    name: 'DetailPublicClass',
    component: DetailPublicClass,
    meta: { title: 'Chi tiết lớp học Public' }
  },
  {
    path: 'coaching/:id',
    name: 'DetailCoachingGroup',
    component: () => import('./pages/DetailCoachingGroup.vue'),
    meta: { title: 'Chi tiết lớp học Coaching Nhóm' }
  },
  {
    path: '',
    redirect: { name: 'EnrollmentPackages' }
  },
  {
    path: 'all-packages',
    name: 'AllPackages',
    component: AllPackages,
    meta: { title: 'Tất cả Lộ trình & Sự kiện' }
  },
  // Thêm vào enrollmentRoutes
{
  // Route riêng cho Workshop (Giao diện Event)
  path: 'workshops/:id', 
  name: 'WorkshopDetail',
  component: () => import('./pages/WorkshopDetailPage.vue'), // File mới sẽ tạo bên dưới
  meta: { title: 'Tham gia Workshop' }
},
{
  path: 'orders',
  name: 'PendingOrders',
  component: () => import('./pages/PendingOrdersPage.vue'),
  meta: { title: 'Thanh toán học phí' }
},
{
  path: 'survey-submit', // Path: /enrollment/survey-submit
  name: 'EnrollmentSurveySubmit',
  component: () => import('./pages/SurveySubmitPage.vue'), // Trỏ đến file bác đã tạo ở bước trước
  meta: { title: 'Làm bài Khảo sát' }
},
{
    path: 'coaching-guide',
    name: 'CoachingGuide',
    component: () => import('./pages/CoachingGuidePage.vue'),
    meta: { title: 'Hướng dẫn lộ trình Coaching' }
  }
];