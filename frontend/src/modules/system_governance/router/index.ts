// frontend/src/modules/system_governance/router/index.ts
import type { RouteRecordRaw } from "vue-router";

// 1. Import các components (như bạn đã viết)
const AdminLayout = () => import("@/layouts/AdminLayout.vue");

const AdminUserView = () =>
  import("@/modules/system_governance/pages/AdminUserView.vue");
const RolePermissionView = () =>
  import("@/modules/system_governance/pages/RolePermissionView.vue");
const AuditLogView = () =>
  import("@/modules/system_governance/pages/AuditLogView.vue");
const SystemConfigView = () =>
  import("@/modules/system_governance/pages/SystemConfigView.vue");
const MasterRecoveryView = () =>
  import("@/modules/system_governance/pages/MasterRecoveryView.vue");
const ReferralCampaign =() =>
  import("@/modules/referral/pages/ReferralCampaignManager.vue");

// 2. Định nghĩa mảng Routes
const superAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'dashboard', // 🌟 Đã xóa dấu "/"
    name: 'AdminDashboard',
    component: () => import("@/modules/dashboard/pages/SuperAdminDashboard.vue"), 
    meta: { title: 'Dashboard Quản trị' }
  },
  {
    path: 'admins', // 🌟 Đã xóa dấu "/"
    name: 'AdminUsers',
    component: AdminUserView,
    meta: { title: 'Quản lý người dùng' }
  },
  {
    path: "roles", // 🌟 Đã xóa dấu "/" -> Sẽ tự nối thành /super-admin/roles
    name: "AdminRoles",
    component: RolePermissionView,
    meta: { title: "Phân quyền & Vai trò" },
  },
  {
    path: "audit-logs", // 🌟 Đã xóa dấu "/"
    name: "AdminAuditLogs",
    component: AuditLogView,
    meta: { title: "Nhật ký hệ thống" },
  },
  {
    path: 'system-config', // 🌟 Đã xóa dấu "/"
    name: 'AdminSettings',
    component: SystemConfigView,
    meta: { title: 'Cấu hình hệ thống' }
  },
  {
    path: "referrals", // 🌟 Đã xóa dấu "/"
    name: "AdminReferrals",
    component: ReferralCampaign,
    meta: { title: "Quản lý giới thiệu" },
  },
  {
    // Đưa ra thành đường dẫn Absolute vì trang này không cần đăng nhập 
    // (Nên tách nó ra khỏi layout Super Admin ở file gốc, xem hướng dẫn bên dưới)
    path: "/emergency-vault-recovery-access", 
    name: "MasterRecovery",
    component: MasterRecoveryView,
    meta: {
      title: "Hệ thống Phục hồi Khẩn cấp",
      requiresAuth: false,
    },
  },
];

export default superAdminRoutes;
