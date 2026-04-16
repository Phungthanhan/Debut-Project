import request from '@/shared/services/request';

// --- INTERFACES ---
export interface CrmSegmentResponse {
  id: number;
  name: string;
  description: string;
  filtersJson: Record<string, any>;
  isActive: boolean;
  updatedAt: string;
}

export interface CrmSegmentRequest {
  name: string;
  description: string;
  filtersJson: Record<string, any>;
  isActive: boolean;
}

export interface LeadPreviewDto {
  id: number;
  name: string;
  phone: string;
  stageId: number;
  assignedTo: number | null;
}

// --- MAIN API: QUẢN LÝ PHÂN KHÚC ---
export const crmSegmentService = {
  getSegments() {
    return request.get<any, CrmSegmentResponse[]>('/crm/automation/segments');
  },
  getSegmentById(id: number) {
    return request.get<any, CrmSegmentResponse>(`/crm/automation/segments/${id}`);
  },
  createSegment(data: CrmSegmentRequest) {
    return request.post<any, CrmSegmentResponse>('/crm/automation/segments', data);
  },
  updateSegment(id: number, data: CrmSegmentRequest) {
    return request.put<any, CrmSegmentResponse>(`/crm/automation/segments/${id}`, data);
  },
  deleteSegment(id: number) {
    return request.delete<any, void>(`/crm/automation/segments/${id}`);
  },
  previewSegment(filtersJson: Record<string, any>) {
    return request.post<any, LeadPreviewDto[]>('/crm/automation/segments/preview', filtersJson);
  }
};

// --- MASTER DATA API: LẤY DỮ LIỆU ĐỔ VÀO DROPDOWN LỌC ---
export const crmMasterDataService = {
  getPipelines() {
    return request.get('/crm/settings/pipelines');
  },
  getStagesByPipeline(pipelineId: number) {
    return request.get(`/crm/settings/pipelines/${pipelineId}/stages`);
  },
  getTags() {
    return request.get('/crm/settings/tags');
  },
  getLeadSources() {
    return request.get('/crm/settings/lead-sources');
  },
  getStaffs() {
    return request.get('/crm/manager/staff');
  },
  getLeadIdsBySegment(id: number) {
    return request.get<any, any>(`/crm/automation/segments/${id}/lead-ids`);
  },
  
  exportSegmentExcel(id: number) {
    // 🌟 Quan trọng: Thêm { responseType: 'blob' } để tải file nhị phân
    return request.get(`/crm/automation/segments/${id}/export`, { responseType: 'blob' });
  }
};