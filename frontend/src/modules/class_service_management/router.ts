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
    path: "/admin/coaching-sessions",
    name: "admin-coaching",
    component: () =>
      import("@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue"),
  },
  {
    path: "/admin/classes/:id/feedbacks",
    name: "admin-class-feedbacks",
    component: () =>
      import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
    meta: { title: "Kết quả Feedback Lớp học" },
  },

  {
    path: "/admin/instructors/:id/feedbacks",
    name: "admin-instructor-feedbacks",
    component: () =>
      import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
    meta: { title: "Kết quả Feedback Giảng viên" },
  },

  {
    path: "/admin/feedback-results/:id",
    name: "admin-feedback-result-detail",
    component: () =>
      import("@/modules/class_service_management/pages/feedback/check_feedback/FeedbackResultDetail.vue"),
    meta: { title: "Chi tiết kết quả Feedback" },
  },

  // Route danh sách lớp
  {
    path: "/admin/classes",
    name: "ClassList",
    component: () =>
      import("@/modules/class_service_management/pages/ClassList.vue"),
    meta: {
      title: "Danh sách Lớp học",
      requiresAuth: true,
    },
  },
  {
    path: "/admin/classes/create",
    name: "CreateClass",
    // Dùng import() động để không cần import cứng ở đầu file
    component: () =>
      import("@/modules/class_service_management/pages/CreateClassPage.vue"),
    meta: {
      title: "Tạo Lớp học mới",
      requiresAuth: true,
    },
  },
  {
    path: "/admin/classes/:id/edit", // :id là tham số động
    name: "EditClass",
    component: () =>
      import("@/modules/class_service_management/pages/CreateClassPage.vue"),
    meta: { title: "Cập nhật Lớp học", requiresAuth: true },
  },
  {
    path: "/operator/coaching-confirm",
    name: "OperatorConfirm",
    component: () => import("@/modules/class_service_management/pages/coaching_1_1/OperatorConfirm.vue"), 
    meta: { requiresAuth: true }, 
  }
];

export default routes;
