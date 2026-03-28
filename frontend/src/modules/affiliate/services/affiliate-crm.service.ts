import request from '@/shared/services/request';
import type { ApiResponse } from './affiliate.service';

export interface PipelineResponse {
  id: number;
  name: string;
  is_active: boolean;
}

export interface StageResponse {
  id: number;
  name: string;
  order_index: number;
  color: string;
}

export interface LeadListResponse {
  id: number;
  stage_id: number;
  custom_data: Record<string, any>;
}

export interface LeadDetailResponse {
  id: number;
  pipeline_id: number;
  stage_id: number;
  custom_data: Record<string, any>;
  utm_source: string;
}

class AffiliateCrmService {
  // 2.1 Lấy danh sách Phễu
  getPipelines() {
    return request.get<any, ApiResponse<PipelineResponse[]>>('/crm/pipelines');
  }
  // 2.3 Lấy cấu trúc Cột của 1 Phễu
  getStages(pipelineId: number) {
    return request.get<any, ApiResponse<StageResponse[]>>(`/crm/pipelines/${pipelineId}/stages`);
  }
  // 2.9 Lấy danh sách Khách hàng
  getLeads(pipelineId: number) {
    return request.get<any, ApiResponse<LeadListResponse[]>>('/crm/leads', { params: { pipeline_id: pipelineId } });
  }
  // 2.10 Xem chi tiết
  getLeadDetail(leadId: number) {
    return request.get<any, ApiResponse<LeadDetailResponse>>(`/crm/leads/${leadId}`);
  }
  // 2.8 Tạo Lead thủ công (CTV tự điền form)
  createLead(data: { pipeline_id: number, student_name: string, phone: string, utm_source: string, custom_data: any }) {
    return request.post<any, ApiResponse<any>>('/crm/leads', data);
  }
  // 2.11 Cập nhật Ghi chú vào custom_data
  updateLead(leadId: number, data: { custom_data: any }) {
    return request.put<any, ApiResponse<any>>(`/crm/leads/${leadId}`, data);
  }
}

export default new AffiliateCrmService();