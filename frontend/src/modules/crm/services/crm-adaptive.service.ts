// 1. CHỈNH SỬA IMPORT: Gọi cái "request" từ file request.ts thay vì gọi axios gốc
import request from "@/shared/services/request";
import type { SendEmailPayload } from "../models/crm-adaptive.model";

export const CrmService = {
  getDiscSuggestion(leadId: number) {
    // 2. Trả lại đường dẫn gọn gàng ban đầu (Không cần /api/v1 nữa)
    // Và thay chữ axios.get bằng request.get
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
