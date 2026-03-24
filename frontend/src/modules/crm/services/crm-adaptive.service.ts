import request from "@/shared/services/request";
import type { SendEmailPayload } from "../models/crm-adaptive.model";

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