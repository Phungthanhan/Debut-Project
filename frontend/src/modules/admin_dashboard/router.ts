import type { RouteRecordRaw } from 'vue-router';

export const adminDashboardRoutes: RouteRecordRaw[] = [
  {
    path: 'team-dashboard', // Sẽ thành /admin/team-dashboard
    name: 'AdminTeamDashboard',
    component: () => import('./pages/TeamDashboardPage.vue'),
    meta: { 
      title: 'Tổng quan Doanh Thu', 
      requiresAuth: true,
      requiresStaff: true,
      permissions: ['ADMIN_DASHBOARD_VIEW'] 
    }
  },
  {
    path: 'commission-ledger', // Sẽ thành /admin/commission-ledger
    name: 'AdminCommissionLedger',
    component: () => import('./pages/CommissionLedgerPage.vue'),
    meta: { 
      title: 'Sổ cái Hoa hồng', 
      requiresAuth: true,
      requiresStaff: true,
      permissions: ['ADMIN_COMMISSION_UPDATE'] // Quyền Kế toán/Admin
    }
  },
  {
    path: 'lead-distribution', 
    name: 'AdminLeadDistribution',
    component: () => import('./pages/LeadDistributionPage.vue'),
    meta: { 
      title: 'Điều phối Khách hàng', 
      requiresAuth: true,
      requiresStaff: true,
      permissions: ['ADMIN_CRM_MANAGE'] // Quyền Quản lý CRM
    }
  },
  {
    path: 'system-settings', 
    name: 'AdminSystemSettings',
    component: () => import('./pages/SystemSettingsPage.vue'),
    meta: { 
      title: 'Cấu hình Hệ thống', 
      requiresAuth: true,
      requiresStaff: true,
      permissions: ['SUPER_ADMIN'] // Thường cấu hình lõi chỉ dành cho Quản lý cấp cao
    }
  }
];