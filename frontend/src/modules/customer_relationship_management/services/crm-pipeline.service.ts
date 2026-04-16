import request from '@/shared/services/request';

// ==========================================
// MODELS (Interface)
// ==========================================
export interface LeadListResponse {
  id: number;
  studentId?: number;
  studentName?: string; 
  stageId: number;
  expectedRevenue: number;
  assignedTo: number;
  utmSource: string;
  createdAt: string;
}

export interface KanbanColumn {
  stageId: number;
  stageName: string;
  color: string;
  probability: number;
  totalExpectedRevenue: number;
  totalLeadsCount: number;
  isWonStage?: boolean;  // 🌟 THÊM CỜ WON
  isLostStage?: boolean; // 🌟 THÊM CỜ LOST
  leads: LeadListResponse[];
  currentPage?: number;
  hasMore?: boolean;
  isLoadingMore?: boolean;
}

export interface KanbanBoardResponse {
  pipelineId: number;
  pipelineName: string;
  columns: KanbanColumn[];
}

// ==========================================
// SERVICE
// ==========================================
const BASE_URL = '/crm';

export const crmPipelineService = {
  getKanbanBoard(pipelineId: number, params?: any) {
    return request.get<any, KanbanBoardResponse>(`${BASE_URL}/pipelines/${pipelineId}/board`, { params });
  },

  getLeadsByStage(stageId: number, params: { page: number; size: number; [key: string]: any }) {
    return request.get<any, any>(`${BASE_URL}/pipelines/stages/${stageId}/leads`, { params });
  },

  // 🌟 SỬA LẠI ĐỂ NHẬN CẢ CỤC PAYLOAD (Gồm stageId, actualRevenue, lostReasonId...)
  updateLeadStage(leadId: number, payload: any) {
    return request.patch<any, any>(`${BASE_URL}/leads/${leadId}/stage`, payload);
  },

  getMyPipelines() {
    return request.get<any, any>(`${BASE_URL}/pipelines/my-pipelines`);
  }
};