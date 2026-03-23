// frontend/src/modules/crm/services/crm-kanban.service.ts
import request from '@/shared/services/request';

export interface KanbanTag { id: number; name: string; color: string; }

export interface KanbanCard {
  id: number;
  studentName: string;
  avatar: string;
  totalScore: number;
  leadType: 'HOT' | 'WARM' | 'COLD';
  slaStatus: 'NORMAL' | 'WARNING' | 'VIOLATED';
  version: number;
  tags: KanbanTag[];
}

export interface KanbanStage {
  code: string;
  name: string;
  totalCards: number;
  nextCursor: string | null;
  cards: KanbanCard[];
}

export interface KanbanBoardData {
  stages: KanbanStage[];
}

export const crmKanbanService = {
  // Lấy dữ liệu 20 thẻ đầu tiên cho mỗi cột
  async getBoard(assigneeId?: number): Promise<KanbanBoardData> {
    const res: any = await request.get('/crm/kanban/board', { params: { assigneeId } });
    return res.result || res.data;
  },
  async moveCard(cardId: number, targetStage: string, version: number): Promise<KanbanCard> {
    const res: any = await request.put(`/crm/kanban/cards/${cardId}/move`, {
      target_stage_code: targetStage,
      version: version
    });
    return res.result || res.data;
  }
};