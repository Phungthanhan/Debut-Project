// frontend/src/modules/crm/router.ts
import type { RouteRecordRaw } from 'vue-router';

// 1. Tuyến đường cho Admin (Gắn vào MainLayout)
export const crmAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'crm/settings', // Khi gắn vào MainLayout ("/"), URL sẽ là /crm/settings
    name: 'CrmScoringSettings',
    component: () => import('@/modules/crm/pages/ScoringRuleSettings.vue'),
    meta: {
      title: 'Cấu hình Điểm CRM',
      requiresAuth: true,
      // roles: ['ADMIN', 'SUPER_ADMIN'] // Chỉ cấp Quản lý mới được sửa điểm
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
    path: 'crm/leads', 
    name: 'CrmLeadTable',
    component: () => import('@/modules/crm/pages/LeadManagementTable.vue'),
    meta: {
      title: 'Danh sách Khách hàng',
      requiresAuth: true
    }
  },
];

// 2. Tuyến đường cho Sale/Giảng viên (Gắn vào InternalLayout - /portal)
export const crmPortalRoutes: RouteRecordRaw[] = [
  // Ngày mai chúng ta sẽ code trang Kanban Board và đưa vào mảng này:
  // {
  //   path: 'kanban', // URL sẽ là /portal/kanban
  //   name: 'CrmKanbanBoard',
  //   component: () => import('@/modules/crm/pages/KanbanBoard.vue'),
  //   meta: { title: 'Quản lý Tiến độ (Kanban)' }
  // }
];