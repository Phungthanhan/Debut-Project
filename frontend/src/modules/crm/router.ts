// frontend/src/modules/crm/router.ts
import type { RouteRecordRaw } from 'vue-router';

// 1. Tuyến đường cho Admin (Gắn vào MainLayout)
export const crmAdminRoutes: RouteRecordRaw[] = [
  {
    path: '/crm/settings', // Khi gắn vào MainLayout ("/"), URL sẽ là /crm/settings
    name: 'CrmScoringSettings',
    component: () => import('@/modules/crm/pages/ScoringRuleSettings.vue'),
    meta: {
      title: 'Cấu hình Điểm CRM',
      requiresAuth: true,
    }
  },
  {
      path: '/crm/automation/templates',
      name: 'CrmTemplateStudio',
      component: () => import('@/modules/crm/pages/TemplateStudio.vue'),
      meta: {
        title: 'Thiết Kế Mẫu',
        requiresAuth: true
      }
    },
    {
      path: '/crm/automation/workflows',
      name: 'CrmWorkflowBuilder',
      component: () => import('@/modules/crm/pages/WorkflowBuilder.vue'),
      meta: { title: 'Kịch Bản Tự Động', requiresAuth: true }
    },
    {
    path: '/crm/leads', 
    name: 'CrmLeadTable',
    component: () => import('@/modules/crm/pages/LeadManagementTable.vue'),
    meta: {
      title: 'Danh sách Khách hàng',
      requiresAuth: true
    }
  },
  {
  path: '/crm/reports', 
    name: 'ReportDashboard',
    component: () => import('@/modules/crm/pages/ReportDashboard.vue'),
    meta: {
      title: 'Báo cáo Hiệu suất',
      requiresAuth: true
    }
  },
  // 🌟 THÊM ROUTE MỚI VÀO ĐÂY
  {
    path: '/crm/sales-management',
    name: 'CrmSaleManagement',
    component: () => import('@/modules/crm/pages/SaleManagement.vue'),
    meta: {
      title: 'Quản lý Đội Sale',
      requiresAuth: true,
    }
  }
];

// 2. Tuyến đường cho Sale/Staff (Gắn vào InternalLayout - /portal)
export const crmPortalRoutes: RouteRecordRaw[] = [
  {
    path: '/kanban', // Khi gắn vào InternalLayout ("/portal"), URL sẽ là /portal/kanban
    name: 'CrmKanbanBoard',
    component: () => import('@/modules/crm/pages/KanbanBoard.vue'),
    meta: { 
      title: 'Quản lý Tiến độ (Kanban)',
      requiresAuth: true,
      // Theo BRD: Chỉ Sale (OFFICE_STAFF) và Quản lý mới được thấy bảng Kanban
      roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF'] 
    }
  },
  {
    path: '/team-daily-report',
    name: 'TeamDailyDashboard',
    component: () => import('@/modules/crm/pages/TeamDailyDashboard.vue'),
    meta: { 
      title: 'Báo cáo Ngày của Đội',
      requiresAuth: true,
      roles: ['ADMIN', 'SUPER_ADMIN', 'OFFICE_STAFF'] // Chỉ sếp mới được xem
    }
  },
  
];