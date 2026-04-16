import { RouterView } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';

// =====================================================================
// 1. NHÓM ROUTE DÀNH CHO ADMIN / QUẢN LÝ (Gắn vào Admin Layout)
// Prefix tự động khi gắn vào router tổng sẽ là: /admin/crm/...
// =====================================================================
export const crmAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'crm',
    component: RouterView,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: 'crm/dashboard' },
      
      // --- Quản lý chung ---
      {
        path: 'dashboard',
        name: 'CrmManagerDashboard',
        component: () => import('./pages/CrmDashboardPage.vue'),
        meta: {
          title: 'Báo cáo Kinh doanh',
          permissions: ['CRM_REPORT_VIEW']
        }
      },
      {
        path: 'leads',
        name: 'CrmLeadTable',
        component: () => import('./pages/LeadManagementTable.vue'),
        meta: {
          title: 'Danh sách Khách hàng',
          permissions: ['CRM_LEAD_VIEW']
        }
      },
      {
        path: 'staff-management',
        name: 'CrmStaffManager',
        component: () => import('./pages/CrmStaffManagerPage.vue'),
        meta: {
          title: 'Quản lý Đội Sale & KPI',
          permissions: ['CRM_MANAGER_STAFF']
        }
      },
      {
        path: 'staff-workspace/:id',
        name: 'CrmStaffWorkspace',
        component: () => import('./pages/CrmStaffWorkspace.vue'),
        meta: {
          title: 'Giám sát Bàn Làm Việc',
          permissions: ['CRM_MANAGER_STAFF'] // Quyền quản lý staff
        }
      },
      {
        path: 'settings',
        name: 'CrmSystemSettings',
        component: () => import('./pages/CrmSettingsPage.vue'),
        meta: {
          title: 'Cấu hình CRM',
          permissions: ['CRM_SETTING_VIEW']
        }
      },

      // --- Quản lý Automation ---
      {
        path: 'automation/templates',
        name: 'CrmTemplateManager',
        component: () => import('./pages/CrmTemplatePage.vue'),
        meta: {
          title: 'Quản lý Mẫu Giao Tiếp',
          permissions: ['CRM_AUTOMATION_VIEW']
        }
      },
      {
        path: 'automation/segments',
        name: 'CrmSegmentManager',
        component: () => import('./pages/CrmSegmentPage.vue'),
        meta: {
          title: 'Phân Khúc Khách Hàng',
          permissions: ['CRM_AUTOMATION_VIEW']
        }
      },
      {
        path: 'automation/campaigns',
        name: 'CrmCampaignManager',
        component: () => import('./pages/CrmCampaignListPage.vue'),
        meta: {
          title: 'Quản lý Kịch Bản',
          permissions: ['CRM_AUTOMATION_VIEW']
        }
      },
      {
        path: 'automation/campaigns/:id/builder',
        name: 'CrmWorkflowBuilder',
        component: () => import('./pages/CrmWorkflowBuilderPage.vue'),
        meta: { 
          title: 'Thiết kế Sơ đồ', 
          permissions: ['CRM_AUTOMATION_MANAGE'] // Cần quyền Manage để thiết kế
        }
      },
      {
        path: 'automation/campaigns/:id/report',
        name: 'CrmCampaignReport',
        component: () => import('./pages/CrmCampaignReportPage.vue'),
        meta: { 
          title: 'Báo cáo Chiến dịch', 
          permissions: ['CRM_AUTOMATION_VIEW'] 
        }
      },
      {
        path: 'automation/blacklist',
        name: 'CrmBlacklistManager',
        component: () => import('./pages/CrmBlacklistPage.vue'),
        meta: {
          title: 'Danh sách đen (Blacklist)',
          permissions: ['CRM_AUTOMATION_VIEW']
        }
      },
      {
        path: 'automation/dashboard',
        name: 'CrmAutomationDashboard',
        component: () => import('./pages/CrmAutomationDashboardPage.vue'),
        meta: {
          title: 'Tổng đài Automation',
          permissions: ['CRM_AUTOMATION_VIEW']
        }
      },
      {
        path: 'automation/settings',
        name: 'CrmIntegrationSettings',
        component: () => import('./pages/CrmIntegrationSettingsPage.vue'),
        meta: {
          title: 'Cấu hình Tích hợp',
          permissions: ['CRM_AUTOMATION_MANAGE']
        }
      }
    ]
  }
];

// =====================================================================
// 2. NHÓM ROUTE DÀNH CHO SALE / CTV THAO TÁC (Gắn vào Internal Layout)
// Prefix tự động khi gắn vào router tổng sẽ là: /portal/crm/...
// =====================================================================
export const crmPortalRoutes: RouteRecordRaw[] = [
  {
    path: 'crm',
    component: RouterView,
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: 'crm/kanban' },

      {
        path: 'kanban',
        name: 'CrmSmartKanban',
        component: () => import('./pages/SmartKanbanPage.vue'),
        meta: { 
          title: 'Smart Kanban 🎯', 
          permissions: ['CRM_PIPELINE_VIEW']
        }
      },
      {
        path: 'pool', // Chỗ này tạm không dùng nhưng vẫn setup chuẩn quyền
        name: 'CrmLeadPool',
        component: () => import('./pages/CrmLeadPoolPage.vue'),
        meta: { 
          title: 'Ao Khách hàng', 
          permissions: ['CRM_POOL_VIEW']
        }
      },
      {
        path: 'tasks',
        name: 'CrmTaskManager',
        component: () => import('./pages/CrmTaskPage.vue'),
        meta: { 
          title: 'Nhiệm vụ & Nhắc hẹn', 
          permissions: ['CRM_TASK_VIEW']
        }
      },
      {
        path: 'dashboard',
        name: 'CrmSalesDashboard',
        component: () => import('./pages/SalesDashboardPage.vue'),
        meta: { 
          title: 'Sales Dashboard 🚀', 
          permissions: ['CRM_DASHBOARD_VIEW']
        }
      },
      {
        path: 'affiliate/add-lead', // Chỗ này tạm thời không dùng
        name: 'CrmAffiliateInput',
        component: () => import('./pages/CrmAffiliateInputPage.vue'),
        meta: { 
          title: 'Thêm Khách hàng mới', 
          permissions: ['CRM_AFFILIATE_ACCESS'] // Chỉ CTV mới có quyền này
        }
      }
    ]
  }
];

// =====================================================================
// 3. NHÓM ROUTE PUBLIC (Không đăng nhập)
// =====================================================================
export const crmPublicRoutes: RouteRecordRaw[] = [
  {
    // Để path ở root ('/unsubscribe') để link gửi qua email ngắn gọn, sạch sẽ
    path: '/unsubscribe', 
    name: 'CrmUnsubscribePublic',
    component: () => import('./pages/UnsubscribePage.vue'),
    meta: {
      title: 'Hủy đăng ký nhận tin',
      requiresAuth: false // Không yêu cầu đăng nhập, không có permissions
    }
  }
];