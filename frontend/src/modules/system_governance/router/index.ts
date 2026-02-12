// frontend/src/modules/system_governance/router/index.ts
import type { RouteRecordRaw } from 'vue-router';

const AdminUserView = () => import('@/modules/system_governance/pages/AdminUserView.vue');
const RolePermissionView = () => import('@/modules/system_governance/pages/RolePermissionView.vue');
const AuditLogView = () => import('@/modules/system_governance/pages/AuditLogView.vue');
const SystemConfigView = () => import('@/modules/system_governance/pages/SystemConfigView.vue');
const ReferralView = () => import('@/modules/system_governance/pages/ReferralView.vue');

const superAdminRoutes: RouteRecordRaw[] = [
      {
        // ✅ Đã sửa từ 'users' -> 'admins' để khớp với trình duyệt của bạn
        path: 'admins', 
        name: 'AdminUsers',
        component: AdminUserView,
        meta: { title: 'Quản lý người dùng' }
      },
      {
        path: 'roles',
        name: 'AdminRoles',
        component: RolePermissionView,
        meta: { title: 'Phân quyền & Vai trò' }
      },
      {
        path: 'audit-logs',
        name: 'AdminAuditLogs',
        component: AuditLogView,
        meta: { title: 'Nhật ký hệ thống' }
      },
      {
        // ✅ Đã sửa từ 'settings' -> 'system-config'
        path: 'system-config', 
        name: 'AdminSettings',
        component: SystemConfigView,
        meta: { title: 'Cấu hình hệ thống' }
      },
      {
        path: 'referrals',
        name: 'AdminReferrals',
        component: ReferralView,
        meta: { title: 'Quản lý giới thiệu' }
      }
    ];

export default superAdminRoutes;