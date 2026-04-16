import type { RouteRecordRaw } from "vue-router";

const routes: RouteRecordRaw[] = [
  // --- MODULE DỊCH VỤ ---
  {
    path: "/admin/service-packages",
    name: "admin-service-packages",
    component: () => import("./pages/service_package/ServicePackageList.vue"),
    meta: {
      title: "Quản lý Gói dịch vụ",
      requiresAuth: true,
      permissions: ["SERVICE_PACKAGE_VIEW"]
    },
  },

  // --- MODULE FEEDBACK FORM ---
  {
    path: "/admin/feedback-dashboard",
    name: "admin-feedback-dashboard",
    component: () => import("./pages/feedback/FeedbackDashboard.vue"),
    meta: {
      title: "Thống kê Form Feedback",
      requiresAuth: true,
      permissions: ["FEEDBACK_FORM_VIEW"]
    },
  },
  {
    path: "/admin/feedback-forms",
    name: "admin-feedback-forms",
    component: () => import("./pages/feedback/FeedbackFormList.vue"),
    meta: {
      title: "Quản lý Form Feedback",
      requiresAuth: true,
      permissions: ["FEEDBACK_FORM_VIEW"]
    },
  },
  {
    path: "/admin/feedback-forms/:id",
    name: "admin-feedback-detail",
    component: () => import("./pages/feedback/FeedbackFormDetail.vue"),
    meta: {
      title: "Chi tiết Form Feedback",
      requiresAuth: true,
      permissions: ["FEEDBACK_FORM_VIEW"]
    },
  },

  // --- MODULE COACHING ---
  {
    path: "/admin/coaching-sessions",
    name: "admin-coaching",
    component: () => import("@/modules/class_service_management/pages/coaching_1_1/CoachingList.vue"),
    meta: {
      title: "Quản lý Coaching 1-1",
      requiresAuth: true,
      permissions: ["COACHING_VIEW"]
    },
  },

  // --- MODULE FEEDBACK RESULT (KẾT QUẢ) ---
  {
    path: "/admin/classes/:id/feedbacks",
    name: "admin-class-feedbacks",
    component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
    meta: {
      title: "Kết quả Feedback Lớp học",
      requiresAuth: true,
      permissions: ["FEEDBACK_RESULT_VIEW"]
    },
  },
  {
    path: "/admin/instructors/:id/feedbacks",
    name: "admin-instructor-feedbacks",
    component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/ClassFeedbackList.vue"),
    meta: {
      title: "Kết quả Feedback Giảng viên",
      requiresAuth: true,
      permissions: ["FEEDBACK_RESULT_VIEW"]
    },
  },
  {
    path: "/admin/feedback-results/:id",
    name: "admin-feedback-result-detail",
    component: () => import("@/modules/class_service_management/pages/feedback/check_feedback/FeedbackResultDetail.vue"),
    meta: {
      title: "Chi tiết kết quả Feedback",
      requiresAuth: true,
      permissions: ["FEEDBACK_RESULT_VIEW"]
    },
  },

  // --- MODULE LỚP HỌC (CLASS) ---
  {
    path: "/admin/classes",
    name: "ClassList",
    component: () => import("@/modules/class_service_management/pages/ClassList.vue"),
    meta: {
      title: "Danh sách Lớp học",
      requiresAuth: true,
      permissions: ["CLASS_VIEW"]
    },
  },
  {
    path: "/admin/classes/create",
    name: "CreateClass",
    component: () => import("@/modules/class_service_management/pages/CreateClassPage.vue"),
    meta: {
      title: "Tạo Lớp học mới",
      requiresAuth: true,
      permissions: ["CLASS_CREATE"] // 🛠️ Riêng tạo mới thì cần quyền CREATE
    },
  },
  {
    path: "/admin/classes/:id/edit",
    name: "EditClass",
    component: () => import("@/modules/class_service_management/pages/CreateClassPage.vue"),
    meta: {
      title: "Cập nhật Lớp học",
      requiresAuth: true,
      permissions: ["CLASS_UPDATE"] // 🛠️ Riêng sửa thì cần quyền UPDATE
    },
  },
];

export default routes;
