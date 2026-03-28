import request from '@/shared/services/request';

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface LeadDetailResponse {
  id: number;
  pipeline_id: number;
  stage_id: number;
  custom_data: Record<string, any>;
  utm_source: string;
}

export interface LeadHistoryResponse {
  old_stage_id: number | null;
  new_stage_id: number;
  created_at: string;
}

class CrmsLeadService {
  // API 2.10: Xem chi tiết Khách hàng
  getLeadDetail(leadId: number) {
    return request.get<any, ApiResponse<LeadDetailResponse>>(`/crm/leads/${leadId}`);
  }

  // API 2.11: Cập nhật thông tin (Sale Note, etc.)
  updateLeadCustomData(leadId: number, data: { custom_data: Record<string, any> }) {
    return request.put<any, ApiResponse<any>>(`/crm/leads/${leadId}`, data);
  }

  // API 2.14: Xem lịch sử kéo thả của thẻ
  getLeadHistories(leadId: number) {
    return request.get<any, ApiResponse<LeadHistoryResponse[]>>(`/crm/leads/${leadId}/histories`);
  }

  // (Mock) API Chốt đơn cũ
  convertLead(leadId: number, data: { class_id: number; final_price: number }) {
    return request.post<any, ApiResponse<any>>(`/crm/leads/${leadId}/convert`, data);
  }
}

export default new CrmsLeadService();