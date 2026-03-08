// frontend/src/modules/system_governance/router/index.ts
import type { RouteRecordRaw } from "vue-router";

// 1. Import các components (như bạn đã viết)
// Layout chính cho Admin (có Sidebar, Header riêng)
const AdminLayout = () => import("@/layouts/AdminLayout.vue");

// Các trang con
const AdminUserView = () =>
  import("@/modules/system_governance/pages/AdminUserView.vue");
const RolePermissionView = () =>
  import("@/modules/system_governance/pages/RolePermissionView.vue");
const AuditLogView = () =>
  import("@/modules/system_governance/pages/AuditLogView.vue");
const SystemConfigView = () =>
  import("@/modules/system_governance/pages/SystemConfigView.vue");
const ReferralView = () =>
  import("@/modules/system_governance/pages/ReferralView.vue");
const MasterRecoveryView = () =>
  import("@/modules/system_governance/pages/MasterRecoveryView.vue");

// 2. Định nghĩa mảng Routes
const superAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'dashboard', // THÊM MỚI ĐỂ HẾT LỖI
    name: 'AdminDashboard',
    component: () => import("@/modules/dashboard/pages/StaffDashboard.vue"), // Hoặc view dashboard của bạn
    meta: { title: 'Dashboard Quản trị' }
  },
  {
    path: 'admins', // Đổi từ 'users' thành 'admins' cho khớp Sidebar 
    name: 'AdminUsers',
    component: AdminUserView,
    meta: { title: 'Quản lý người dùng' }
  },
  {
    path: "roles", // -> /super-admin/roles
    name: "AdminRoles",
    component: RolePermissionView,
    meta: { title: "Phân quyền & Vai trò" },
  },
  {
    path: "audit-logs", // -> /super-admin/audit-logs
    name: "AdminAuditLogs",
    component: AuditLogView,
    meta: { title: "Nhật ký hệ thống" },
  },
  {
    path: 'system-config', // ĐỔI TỪ 'settings' THÀNH 'system-config' 
    name: 'AdminSettings',
    component: SystemConfigView,
    meta: { title: 'Cấu hình hệ thống' }
  },
  {
    path: "referrals", // -> /super-admin/referrals
    name: "AdminReferrals",
    component: ReferralView,
    meta: { title: "Quản lý giới thiệu" },
  },
  {
    path: "emergency-vault-recovery-access",
    name: "MasterRecovery",
    component: MasterRecoveryView,
    meta: {
      title: "Hệ thống Phục hồi Khẩn cấp",
      // Quan trọng: Cho phép truy cập mà không cần login
      // vì Recovery Key dùng khi mất account Admin
      requiresAuth: false,
    },
  },
];

export default superAdminRoutes;
