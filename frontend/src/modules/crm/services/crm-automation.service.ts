import request from '@/shared/services/request';

// ==========================================
// DTO & HÀM CỦA WORKFLOW BUILDER (Giữ nguyên)
// ==========================================
export interface TriggerDto {
  type: string;
  condition: string;
}

export interface ActionDto {
  type: string;
  templateId?: number | null;
  delayMinutes: number;
}

export interface CreateWorkflowDto {
  ruleName: string;
  trigger: TriggerDto;
  action: ActionDto;
}

export const crmAutomationService = {
  // 🌟 [MỚI] Gọi API Đồng bộ danh sách Template từ Brevo
  syncBrevoTemplates() {
    return request.post('/crm/templates/sync');
  },
  
  // Lấy danh sách Template (Đã đồng bộ) từ Database Goalin
  getTemplates() {
    return request.get('/crm/templates');
  },

  // Gọi API Kích hoạt kịch bản Workflow
  createWorkflow(data: CreateWorkflowDto) {
    return request.post('/crm/workflows', data);
  },

  // Lấy danh sách Tag
  getTags() {
    return request.get('/crm/tags');
  }
};