import request from "@/shared/services/request";

// ==========================================
// MODELS
// ==========================================
export interface RadarScores {
  D: number;
  I: number;
  S: number;
  C: number;
}

export interface DiscSuggestion {
  tone: string;
  dos: string[];
  donts: string[];
}

export interface DiscSuggestionResponse {
  hasDiscResult: boolean;
  discType: string;
  radarScores: RadarScores;
  suggestion: DiscSuggestion;
}

export interface AdaptiveEmailPreview {
  appliedDiscType: string;
  previewSubject: string;
  previewContent: string;
}

export interface SendEmailPayload {
  templateId: number;
  customSubject?: string;
  customContent?: string;
}

export interface CrmTemplate {
    id: number;
    name: string;
}

export interface CrmActivity {
    id: number;
    activityType: string;
    content: string;
    createdAt: string;
}

// ==========================================
// SERVICE
// ==========================================
export const CrmService = {
  getDiscSuggestion(leadId: number) {
    return request.get(`/crm/leads/${leadId}/disc-suggestion`);
  },

  previewAdaptiveEmail(leadId: number, data: { templateId: number }) {
    return request.post(`/crm/leads/${leadId}/emails/preview-adaptive`, data);
  },

  sendAdaptiveEmail(leadId: number, data: SendEmailPayload) {
    return request.post(`/crm/leads/${leadId}/emails/send`, data);
  },

  getTemplates(discType?: string) {
    if (discType) {
      return request.get(`/crm/templates?discType=${discType}`);
    }
    return request.get(`/crm/templates`);
  },

  getActivities(leadId: number) {
    return request.get(`/crm/leads/${leadId}/activities`);
  },
};