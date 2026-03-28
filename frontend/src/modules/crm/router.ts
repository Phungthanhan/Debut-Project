// frontend/src/modules/crm/router.ts
import type { RouteRecordRaw } from 'vue-router';

// =====================================================================
// 1. NHÓM ROUTE DÀNH CHO ADMIN / QUẢN LÝ (Gắn vào Admin Layout)
// =====================================================================
export const crmAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'crm/settings',
    name: 'CrmScoringSettings',
    component: () => import('@/modules/crm/pages/ScoringRuleSettings.vue'),
    meta: {
      title: 'Cấu hình Điểm CRM',
      requiresAuth: true,
    }
  },
  {
    path: 'crm/automation/templates',
    name: 'CrmTemplateStudio',
    component: () => import('@/modules/crm/pages/TemplateStudio.vue'),
    meta: {
      title: 'Thiết Kế Mẫu',
      requiresAuth: true
    }
  },
  {
    path: 'crm/automation/workflows',
    name: 'CrmWorkflowBuilder',
    component: () => import('@/modules/crm/pages/WorkflowBuilder.vue'),
    meta: { 
      title: 'Kịch Bản Tự Động', 
      requiresAuth: true 
    }
  },
  {
    path: 'crm/leads', //ko co du lieu
    name: 'CrmLeadTable',
    component: () => import('@/modules/crm/pages/LeadManagementTable.vue'),
    meta: {
      title: 'Danh sách Khách hàng',
      requiresAuth: true
    }
  },
  {
    path: 'crm/reports', 
    name: 'ReportDashboard',
    component: () => import('@/modules/crm/pages/ReportDashboard.vue'),
    meta: {
      title: 'Báo cáo Hiệu suất',
      requiresAuth: true
    }
  },
  {
    path: 'crm/sales-management',
    name: 'CrmSaleManagement',
    component: () => import('@/modules/crm/pages/SaleManagement.vue'),
    meta: {
      title: 'Quản lý Đội Sale',
      requiresAuth: true,
    }
  }
];

// =====================================================================
// 2. NHÓM ROUTE DÀNH CHO SALE / STAFF THA0 TÁC (Gắn vào /portal)
// =====================================================================
export const crmPortalRoutes: RouteRecordRaw[] = [
  {
    path: 'kanban', // trang nay khong co phan hoi gi
    name: 'SmartKanbanBoard',
    component: () => import('@/modules/crm/pages/SmartKanbanPage.vue'),
    meta: { 
      title: 'Smart Kanban 🎯', 
      requiresAuth: true,
      requiresStaff: true, // Chỉ nhân viên mới được vào
      permissions: ['CRM_LEAD_UPDATE'] // Yêu cầu quyền thao tác
    }
  },
  {
    path: 'leads/:id', // Đường dẫn thực tế: /portal/leads/123
    name: 'LeadDetailWorkspace',
    component: () => import('@/modules/crm/pages/LeadDetailWorkspacePage.vue'),
    meta: { 
      title: 'Chi tiết & Chăm sóc Khách hàng', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'performance', // Đường dẫn thực tế: /portal/performance
    name: 'MyPerformanceDashboard',
    component: () => import('@/modules/crm/pages/MyPerformancePage.vue'),
    meta: { 
      title: 'Báo cáo Cá nhân', 
      requiresAuth: true,
      requiresStaff: true 
    }
  },
  {
    path: 'team-daily-report', // Đường dẫn thực tế: /portal/team-daily-report
    name: 'TeamDailyDashboard',
    component: () => import('@/modules/crm/pages/TeamDailyDashboard.vue'),
    meta: { 
      title: 'Báo cáo Ngày của Đội',
      requiresAuth: true,
      requiresStaff: true,
    }
  }
];