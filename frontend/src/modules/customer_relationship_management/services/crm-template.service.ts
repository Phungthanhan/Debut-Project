import request from '@/shared/services/request';

// --- INTERFACES ---
export interface CrmTemplateResponse {
  id: number;
  name: string;
  type: string;
  channel: string;
  requiredVariables: string[];
  providerTemplateId: string;
  subject: string;
  isActive: boolean;
  lastSyncedAt: string;
  createdAt: string;
}

export interface CrmTemplateRequest {
  name: string;
  type: string;
  channel: string;
  requiredVariables: string[];
  providerTemplateId: string;
  subject?: string;
  isActive: boolean;
}

export interface AvailableVariable {
  key: string;
  description: string;
}

export const crmTemplateService = {
  getTemplates(channel?: string) {
    return request.get<any, CrmTemplateResponse[]>('/crm/automation/templates', { params: { channel } });
  },

  createTemplate(data: CrmTemplateRequest) {
    return request.post<any, CrmTemplateResponse>('/crm/automation/templates', data);
  },

  updateTemplate(id: number, data: CrmTemplateRequest) {
    return request.put<any, CrmTemplateResponse>(`/crm/automation/templates/${id}`, data);
  },

  deleteTemplate(id: number) {
    return request.delete<any, void>(`/crm/automation/templates/${id}`);
  },

  syncBrevo() {
    return request.post<any, string>('/crm/automation/templates/sync-brevo');
  },

  syncZalo() {
    return request.post<any, string>('/crm/automation/templates/sync-zalo');
  },

  testSend(id: number, recipient: string, testVariables: Record<string, string>) {
    return request.post<any, void>(`/crm/automation/templates/${id}/test-send`, {
      recipient,
      testVariables
    });
  },

  getAvailableVariables() {
    return request.get<any, AvailableVariable[]>('/crm/automation/available-variables');
  }
};