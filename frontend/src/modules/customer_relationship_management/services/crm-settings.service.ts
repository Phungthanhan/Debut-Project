import request from '@/shared/services/request';

// --- INTERFACES ---
export interface PipelineDto {
  id?: number;
  name: string;
  isActive?: boolean;
  webhookToken?: string;
}

export interface StageDto {
  id?: number;
  pipelineId: number;
  name: string;
  color: string;
  orderIndex: number;
  probability: number;
  isWonStage?: boolean; // 🌟 THÊM DÒNG NÀY
  isLostStage?: boolean; // 🌟 THÊM DÒNG NÀY
}

export interface LeadSourceDto {
  id: number;
  name: string;
  code: string;
}

export interface LostReasonDto {
  id?: number;
  name: string;
  isActive?: boolean;
}

export interface TagDto {
  id?: number;
  code: string;
  name: string;
  color: string;
  isActive?: boolean;
}

const BASE_URL = '/crm/settings';
const BASE_TAG_URL = '/crm/tags';

export const crmSettingService = {
  // --- PIPELINES ---
  getPipelines() { return request.get<any, PipelineDto[]>(`${BASE_URL}/pipelines`); },
  createPipeline(data: PipelineDto) { return request.post<any, number>(`${BASE_URL}/pipelines`, data); },
  updatePipeline(id: number, data: PipelineDto) { return request.put<any, any>(`${BASE_URL}/pipelines/${id}`, data); },
  // 🌟 Đã sửa: Cho phép fallbackPipelineId là optional (không bắt buộc)
  deletePipeline(id: number, fallbackPipelineId?: number) { 
    return request.delete<any, any>(`${BASE_URL}/pipelines/${id}`, { 
      params: fallbackPipelineId ? { fallbackPipelineId } : undefined 
    }); 
  },

  // 🌟 API MỚI: Đếm số lượng khách hàng trong luồng
  countLeadsInPipeline(id: number) { 
    return request.get<any, number>(`${BASE_URL}/pipelines/${id}/leads/count`); 
  },

  // --- STAGES ---
  getStages(pipelineId: number) { return request.get<any, StageDto[]>(`${BASE_URL}/pipelines/${pipelineId}/stages`); },
  createStage(data: StageDto) { return request.post<any, number>(`${BASE_URL}/stages`, data); },
  updateStage(id: number, data: StageDto) { return request.put<any, any>(`${BASE_URL}/stages/${id}`, data); },
  deleteStage(id: number) { return request.delete<any, any>(`${BASE_URL}/stages/${id}`); },

  // --- LOST REASONS ---
  getLostReasons() { return request.get<any, LostReasonDto[]>(`${BASE_URL}/lost-reasons`); },
  createLostReason(data: LostReasonDto) { return request.post<any, number>(`${BASE_URL}/lost-reasons`, data); },
  updateLostReason(id: number, data: LostReasonDto) { return request.put<any, any>(`${BASE_URL}/lost-reasons/${id}`, data); },
  deleteLostReason(id: number) { return request.delete<any, any>(`${BASE_URL}/lost-reasons/${id}`); },
  getActiveLeadSources() { 
    return request.get<any, LeadSourceDto[]>(`${BASE_URL}/lead-sources`); 
  },
  getAllTags() { 
    return request.get<any, TagDto[]>(`${BASE_URL}/tags`); 
  },
  createTag(data: TagDto) { 
    return request.post<any, number>(`${BASE_URL}/tags`, data); 
  },
  updateTag(id: number, data: TagDto) { 
    return request.put<any, any>(`${BASE_URL}/tags/${id}`, data); 
  },
  toggleTagStatus(id: number) { 
    return request.patch<any, any>(`${BASE_URL}/tags/${id}/toggle`); 
  },

  // ==========================================
  // 🌟 LẤY TAG ĐANG BẬT - CHO SALE DÙNG
  // ==========================================
  getActiveTags() {
    return request.get<any, TagDto[]>(`${BASE_TAG_URL}/active`);
  }
  
};