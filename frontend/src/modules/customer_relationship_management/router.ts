import type { RouteRecordRaw } from 'vue-router';

// =====================================================================
// 1. NHÓM ROUTE DÀNH CHO ADMIN / QUẢN LÝ (Gắn vào Admin Layout)
// Prefix tự động khi gắn vào router tổng sẽ là: /admin/crm/...
// =====================================================================
export const crmAdminRoutes: RouteRecordRaw[] = [
  {
    path: 'crm/dashboard', //tạm ổn
    name: 'CrmManagerDashboard',
    component: () => import('./pages/CrmDashboardPage.vue'),
    meta: {
      title: 'Báo cáo Kinh doanh',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/leads',
    name: 'CrmLeadTable',
    component: () => import('./pages/LeadManagementTable.vue'),
    meta: {
      title: 'Danh sách Khách hàng',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/staff-management',
    name: 'CrmStaffManager',
    component: () => import('./pages/CrmStaffManagerPage.vue'),
    meta: {
      title: 'Quản lý Đội Sale & KPI',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/staff-workspace/:id',
    name: 'CrmStaffWorkspace',
    component: () => import('./pages/CrmStaffWorkspace.vue'),
    meta: {
      title: 'Giám sát Bàn Làm Việc',
      requiresAuth: true,
      requiresManager: true // Chỉ sếp mới được vào
    }
  },
  {
    path: 'crm/settings',
    name: 'CrmSystemSettings',
    component: () => import('./pages/CrmSettingsPage.vue'),
    meta: {
      title: 'Cấu hình CRM',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  //check tu day xuong nhe
  {
    path: 'crm/automation/templates',
    name: 'CrmTemplateManager',
    component: () => import('./pages/CrmTemplatePage.vue'),
    meta: {
      title: 'Quản lý Mẫu Giao Tiếp',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/automation/segments',
    name: 'CrmSegmentManager',
    component: () => import('./pages/CrmSegmentPage.vue'),
    meta: {
      title: 'Phân Khúc Khách Hàng',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/automation/campaigns',
    name: 'CrmCampaignManager',
    component: () => import('./pages/CrmCampaignListPage.vue'),
    meta: {
      title: 'Quản lý Kịch Bản',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  // Kéo rào trước 2 route này cho các bài sau:
  {
    path: 'crm/automation/campaigns/:id/builder',
    name: 'CrmWorkflowBuilder',
    component: () => import('./pages/CrmWorkflowBuilderPage.vue'), // Sẽ code tiếp theo
    meta: { title: 'Thiết kế Sơ đồ', requiresAuth: true, requiresStaff: true }
  },
  {
    path: 'crm/automation/campaigns/:id/report',
    name: 'CrmCampaignReport',
    component: () => import('./pages/CrmCampaignReportPage.vue'), // Sẽ code sau Builder
    meta: { title: 'Báo cáo Chiến dịch', requiresAuth: true, requiresStaff: true }
  },
  {
    path: 'crm/automation/blacklist',
    name: 'CrmBlacklistManager',
    component: () => import('./pages/CrmBlacklistPage.vue'),
    meta: {
      title: 'Danh sách đen (Blacklist)',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/automation/dashboard',
    name: 'CrmAutomationDashboard',
    component: () => import('./pages/CrmAutomationDashboardPage.vue'),
    meta: {
      title: 'Tổng đài Automation',
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/automation/settings',
    name: 'CrmIntegrationSettings',
    component: () => import('./pages/CrmIntegrationSettingsPage.vue'),
    meta: {
      title: 'Cấu hình Tích hợp',
      requiresAuth: true,
      requiresStaff: true
    }
  },
];

// =====================================================================
// 2. NHÓM ROUTE DÀNH CHO SALE / CTV THAO TÁC (Gắn vào Internal Layout)
// Prefix tự động khi gắn vào router tổng sẽ là: /portal/crm/...
// =====================================================================
export const crmPortalRoutes: RouteRecordRaw[] = [
  {
    path: 'crm/kanban',
    name: 'CrmSmartKanban',
    component: () => import('./pages/SmartKanbanPage.vue'),
    meta: { 
      title: 'Smart Kanban 🎯', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/pool', // cái này tạm không dùng
    name: 'CrmLeadPool', //lỗi hồ sơ sale không tồn tại, không lấy được khách, nhưng khách đã nằm trong luồng mà vẫn lấy được???
    component: () => import('./pages/CrmLeadPoolPage.vue'),
    meta: { 
      title: 'Ao Khách hàng', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/tasks',
    name: 'CrmTaskManager', //lỗi tải danh sách công việc
    component: () => import('./pages/CrmTaskPage.vue'),
    meta: { 
      title: 'Nhiệm vụ & Nhắc hẹn', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  {
    path: 'crm/dashboard', // URL truy cập
    name: 'CrmSalesDashboard',
    component: () => import('./pages/SalesDashboardPage.vue'),
    meta: { 
      title: 'Sales Dashboard 🚀', 
      requiresAuth: true,
      requiresStaff: true
    }
  },
  // Route dành cho Cộng tác viên nhập khách
  {
    path: 'crm/affiliate/add-lead', // chỗ này chưa đúng lắm vì tôi tưởng tượng nó là một giao diện mà ctv sẽ nhập email hoặc sdt vào để bên kia nhận otp và nhập otp vào là được, nó nên được tích hợp vào một màn nào đó
    name: 'CrmAffiliateInput', // chỗ này tạm thời không dùng
    component: () => import('./pages/CrmAffiliateInputPage.vue'),
    meta: { 
      title: 'Thêm Khách hàng mới', 
      requiresAuth: true,
      requiresStaff: true // Nếu CTV được coi là staff nội bộ, nếu không thì bỏ
    }
  }
];

export const crmPublicRoutes: RouteRecordRaw[] = [
  {
    // Để path ở root ('/unsubscribe') để link gửi qua email ngắn gọn, sạch sẽ
    path: '/unsubscribe', 
    name: 'CrmUnsubscribePublic',
    component: () => import('./pages/UnsubscribePage.vue'),
    meta: {
      title: 'Hủy đăng ký nhận tin',
      requiresAuth: false // 🌟 Báo cho Navigation Guard biết không cần check Login
    }
  }
];