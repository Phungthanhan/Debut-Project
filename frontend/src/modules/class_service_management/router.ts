import type { RouteRecordRaw } from "vue-router";

const routes: RouteRecordRaw[] = [
  {
    path: "/admin/service-packages",
    name: "admin-service-packages",
    component: () => import("./pages/service_package/ServicePackageList.vue"),
    meta: { title: "Quản lý Gói dịch vụ" },
  },
  {
    path: "/admin/feedback-forms",
    name: "admin-feedback-forms",
    component: () => import("./pages/feedback/FeedbackFormList.vue"),
    meta: { title: "Quản lý Form Feedback" },
  },
  {
    path: "/admin/feedback-forms/:id",
    name: "admin-feedback-detail",
    component: () => import("./pages/feedback/FeedbackFormDetail.vue"),
    meta: { title: "Chi tiết Form Feedback" },
  },
  {
    path: '/admin/coaching-sessions',
    name: 'admin-coaching',
    component: () => import('@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue')
},
{
    path: '/admin/classes/:id/feedbacks',
    name: 'admin-class-feedbacks',
    component: () => import('@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue'),
    meta: { title: "Kết quả Feedback Lớp học" }
  },

  {
    path: '/admin/instructors/:id/feedbacks',
    name: 'admin-instructor-feedbacks',
    component: () => import('@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue'),
    meta: { title: "Kết quả Feedback Giảng viên" }
  },

  // API 3: /feedbacks/{id} -> Xem chi tiết 1 bài làm cụ thể (Trang riêng)
 {
    path: '/admin/feedback-results/:id',
    name: 'admin-feedback-result-detail',
    component: () => import('@/modules/class_service_management/pages/feedback/check_feedback/FeedbackResultDetail.vue'), 
    meta: { title: "Chi tiết kết quả Feedback" }
  }
];

export default routes;