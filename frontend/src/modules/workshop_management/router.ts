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
      permissions: ["WORKSHOP_CREATE"], 
    },
  },
  
  // 2. ADMIN LIST PROPOSALS
  {
    path: "/admin/workshop-proposals", 
    name: "admin-workshop-proposals",
    component: () => import("./pages/admin/AdminProposalList.vue"),
    meta: {
      title: "Quản lý Đề Xuất",
      requiresAuth: true,
      permissions: ["WORKSHOP_VIEW"], 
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
      permissions: ["WORKSHOP_MANAGE"], 
    },
  },
  
  // 4. WORKSHOP OPERATOR CONFIRM (Trợ giảng xác nhận)
  {
    path: "/workshop-operator-confirm",
    name: "WorkshopOperatorConfirm",
    component: () => import("./pages/instructor/WorkshopOperatorConfirm.vue"),
    meta: {
      title: "Xác nhận hỗ trợ Workshop",
      requiresAuth: true,
    },
  },
];

export default workshopRoutes;