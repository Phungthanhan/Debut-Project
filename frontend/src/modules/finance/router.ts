import type { RouteRecordRaw } from "vue-router";

const financeRoutes: RouteRecordRaw[] = [
  {
    path: "finance/dashboard",
    name: "FinanceDashboard",
    component: () => import("@/modules/finance/pages/FinanceDashboardView.vue"),
    meta: {
      title: "Báo cáo Tài chính",
      requiresAuth: true,
      permissions: ["FINANCE_VIEW"] 
    },
  }
];

export default financeRoutes;