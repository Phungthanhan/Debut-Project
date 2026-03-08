import { type RouteRecordRaw } from "vue-router";

const workshopRoutes: RouteRecordRaw[] = [
  // 1. INSTRUCTOR
  {
    path: "/instructor/workshops/proposals",
    name: "instructor-workshop-proposals",
    component: () => import("./pages/instructor/WorkshopProposalList.vue"),
    meta: {
      title: "Đề xuất Workshop của tôi",
      requiresAuth: true,
      role: "INSTRUCTOR",
    },
  },
  // 2. ADMIN LIST PROPOSALS
  {
    path: "/admin/workshop-proposals", // Khớp với API của bạn cho dễ nhớ
    name: "admin-workshop-proposals",
    component: () => import("./pages/admin/AdminProposalList.vue"),
    meta: {
      title: "Quản lý Đề Xuất",
      requiresAuth: true,
      role: "OFFICE_ADMIN",
    },
  },

  // 3. ADMIN DETAIL WORKSHOP
  {
    path: "/admin/workshops/:id/setup",
    name: "admin-workshop-detail",
    component: () => import("./pages/admin/AdminWorkshopDetail.vue"),
    meta: {
      title: "Cấu hình & Vận hành Workshop",
      requiresAuth: true,
      role: "OFFICE_ADMIN",
    },
  },
  {
    path: "/workshop-operator-confirm",
    name: "WorkshopOperatorConfirm",
    component: () => import("./pages/instructor/WorkshopOperatorConfirm.vue"),
    meta: {
      title: "Xác nhận hỗ trợ Workshop",
      requiresAuth: true,
      role: "OFFICE_STAFF",
    },
  },
];

export default workshopRoutes;
