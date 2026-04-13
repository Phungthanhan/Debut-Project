import { type RouteRecordRaw } from "vue-router";

export const instructorWorkshop: RouteRecordRaw[] = [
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
]
export const workshopRoutes: RouteRecordRaw[] = [
  // 1. INSTRUCTOR
  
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
];

export default workshopRoutes;