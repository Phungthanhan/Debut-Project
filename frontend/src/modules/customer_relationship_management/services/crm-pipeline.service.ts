import request from '@/shared/services/request';

// ==========================================
// MODELS (Interface)
// ==========================================
export interface LeadListResponse {
  id: number;
  studentId?: number;
  studentName?: string; // Tên hiển thị trên thẻ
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
  leads: LeadListResponse[];
  // Props UI Frontend phục vụ Lazy Load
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
  // Tải toàn bộ bảng (kèm 20 leads đầu tiên)
  getKanbanBoard(pipelineId: number, params?: any) {
    return request.get<any, KanbanBoardResponse>(`${BASE_URL}/pipelines/${pipelineId}/board`, { params });
  },

  // Tải thêm lead cho 1 cột khi cuộn (Lazy load)
  getLeadsByStage(stageId: number, params: { page: number; size: number; [key: string]: any }) {
    return request.get<any, any>(`${BASE_URL}/pipelines/stages/${stageId}/leads`, { params });
  },

  // Kéo thả chuyển bước
  updateLeadStage(leadId: number, stageId: number) {
    return request.patch<any, any>(`${BASE_URL}/leads/${leadId}/stage`, { stageId });
  }
};