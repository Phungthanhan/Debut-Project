// frontend/src/modules/finance/router.ts
import type { RouteRecordRaw } from "vue-router";

// 1. Nhóm Route dành cho Admin/Kế toán (Yêu cầu quyền FINANCE_VIEW)
export const adminFinanceRoutes: RouteRecordRaw[] = [
  {
    path: "/finance/dashboard",
    name: "FinanceDashboard",
    component: () => import("@/modules/finance/pages/FinanceDashboardView.vue"),
    meta: {
      title: "Báo cáo Tài chính",
      requiresAuth: true,
      permissions: ["FINANCE_VIEW"] 
    },
  },
  {
    path: "finance/settlement", // URL: /admin/finance/settlement
    name: "FinanceSettlement",
    component: () => import("@/modules/finance/pages/FinanceSettlement.vue"),
    meta: {
      title: "Đối soát Hoa hồng",
      requiresAuth: true,
      permissions: ["CRM_CONFIG_VIEW"] // Tùy chỉnh quyền kế toán tại đây
    },
  }
];

// 2. Nhóm Route dành riêng cho Học viên (Không yêu cầu quyền đặc biệt, chỉ cần login)
export const studentFinanceRoutes: RouteRecordRaw[] = [
  {
    path: "payment-history", // Đường dẫn cuối sẽ là: /enrollment/payment-history
    name: "StudentPaymentHistory",
    component: () => import("@/modules/finance/pages/StudentPaymentHistory.vue"),
    meta: {
      title: "Lịch sử thanh toán",
      requiresAuth: true,
      roles: ["STUDENT", "SUPER_ADMIN"] // Cho phép học sinh và Super Admin vào xem
    },
  }
];

// Để tương thích ngược với code cũ ở file router chính (import financeRoutes)
export default adminFinanceRoutes;