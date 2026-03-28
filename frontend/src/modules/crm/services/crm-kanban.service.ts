import request from '@/shared/services/request';

// ==========================================
// MODELS
// ==========================================
export enum LeadType {
  HOT = 'HOT',
  WARM = 'WARM',
  COLD = 'COLD'
}

export enum SlaStatus {
  NORMAL = 'NORMAL',
  WARNING = 'WARNING',
  VIOLATED = 'VIOLATED'
}

export interface KanbanTag {
  id: number;
  name: string;
  color: string;
}

export interface KanbanCard {
  id: number;
  studentName: string;
  avatar?: string;
  phone?: string;
  email?: string;
  totalScore: number;
  leadType: LeadType; // HOT, WARM, COLD
  slaStatus: SlaStatus; // NORMAL, WARNING, VIOLATED
  slaDeadline?: string; // ISO string, ví dụ: "2026-03-18T15:30:00Z"
  version?: number;
  tags: { id: number; name: string; color: string }[];
  isFlashing?: boolean; 
}

export interface KanbanStage {
  code: string; // Sử dụng stageId (dạng String: "1", "2")
  name: string;
  totalCards: number;
  nextCursor: string | null;
  cards: KanbanCard[];
  isLoadingMore?: boolean;
}

export interface KanbanBoardData {
  stages: KanbanStage[];
}

// ==========================================
// SERVICE
// ==========================================
const BASE_URL = '/crm/kanban';

export const crmKanbanService = {
  
  async getBoard(assigneeId?: number): Promise<KanbanBoardData> {
    const res: any = await request.get(`${BASE_URL}/board`, { 
      params: { assigneeId } 
    });
    return res.result || res.data;
  },

 async moveCard(cardId: number, targetStageCode: string, version: number): Promise<KanbanCard> {
    const res: any = await request.put(`${BASE_URL}/cards/${cardId}/move`, {
      "target_stage_code": targetStageCode, 
      "version": version
    });
    
    return res.result || res.data;
  },

  async loadMoreCards(stageCode: string, page: number): Promise<KanbanCard[]> {
    const res: any = await request.get(`${BASE_URL}/cards/load-more`, {
      params: { stageCode, page, limit: 20 }
    });
    return res.result || res.data;
  }
};