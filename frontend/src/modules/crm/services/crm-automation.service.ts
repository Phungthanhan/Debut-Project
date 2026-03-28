import request from '@/shared/services/request';

// ==========================================
// MODELS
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

// ==========================================
// SERVICE
// ==========================================
export const crmAutomationService = {
  syncBrevoTemplates() {
    return request.post('/crm/templates/sync');
  },
  
  getTemplates() {
    return request.get('/crm/templates');
  },

  createWorkflow(data: CreateWorkflowDto) {
    return request.post('/crm/workflows', data);
  },

  getTags() {
    return request.get('/crm/tags');
  }
};