import request from '@/shared/services/request';

export interface KanbanStage {
  code: string; // Thực chất là stageId (dạng String)
  name: string;
  totalCards: number;
  nextCursor: string | null;
  cards: KanbanCard[];
}

export interface KanbanCard {
  id: number;
  studentName: string;
  avatar: string | null;
  totalScore: number;
  leadType: string;
  slaStatus: string; // "NORMAL" | "VIOLATED"
  version: number;
}

export interface LostReason {
  id: number;
  reason_text: string;
}

class KanbanService {
  // Lấy dữ liệu Bảng Kanban (Đã ghép pipeline_id như bạn vừa fix)
  getBoard(pipelineId: number, assigneeId?: number) {
    return request.get<any, any>('/crm/kanban/board', { 
      params: { pipeline_id: pipelineId, assignee_id: assigneeId } 
    });
  }

  // Lấy danh sách lý do rớt
  getLostReasons() {
    return request.get<any, any>('/crm/lost-reasons');
  }

  // API Đánh rớt (API 2.13) - Dùng PATCH hoặc PUT tùy thiết kế backend của bạn, ở đây mình giả định bạn dùng POST hoặc PATCH
  markLost(leadId: number, data: { lost_reason_id: number; note: string }) {
    return request.patch<any, any>(`/crm/leads/${leadId}/mark-lost`, data);
  }
}

export default new KanbanService();