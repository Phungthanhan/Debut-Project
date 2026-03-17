import request from '@/shared/services/request';

// DTO & HÀM CỦA NGÀY 5 (TEMPLATE STUDIO)
export interface CreateTemplateDto {
  name: string;
  type: string;
  content: string;
  variables: string[];
}

// DTO & HÀM CỦA NGÀY 6 (WORKFLOW BUILDER)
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
  // Gọi API Ngày 5
  createTemplate(data: CreateTemplateDto) {
    return request.post('/crm/templates', data);
  },
  
  // Gọi API Ngày 6
  createWorkflow(data: CreateWorkflowDto) {
    return request.post('/crm/workflows', data);
  },
  // Thêm hàm lấy danh sách Template thật
  getTemplates() {
    return request.get('/crm/templates');
  },
  // 🌟 THÊM HÀM NÀY ĐỂ LẤY DANH SÁCH TAG
  getTags() {
    return request.get('/crm/tags');
  }
};