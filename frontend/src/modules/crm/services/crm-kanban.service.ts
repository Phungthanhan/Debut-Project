import request from '@/shared/services/request';
import type { KanbanBoardData, KanbanCard } from '../models/crm-kanban.model';

const BASE_URL = '/crm/kanban';

export const crmKanbanService = {
  
  /**
   * API-CRM-201: Lấy dữ liệu bảng Kanban (Khởi tạo)
   * @param assigneeId (Optional) ID của Sale đang đăng nhập để lọc thẻ của riêng họ
   */
  async getBoard(assigneeId?: number): Promise<KanbanBoardData> {
    const res: any = await request.get(`${BASE_URL}/board`, { 
      params: { assigneeId } 
    });
    return res.result || res.data;
  },

  /**
   * API-CRM-202: Di chuyển thẻ (Kéo thả Drag & Drop)
   * @param cardId ID của Lead cần di chuyển
   * @param targetStage Mã cột đích (VD: 'CONTACTING')
   * @param version Phiên bản hiện tại của thẻ (Optimistic Locking)
   */
 async moveCard(cardId: number, targetStageCode: string, version: number): Promise<KanbanCard> {
    const res: any = await request.put(`${BASE_URL}/cards/${cardId}/move`, {
      "target_stage_code": targetStageCode, 
      "version": version
    });
    
    return res.result || res.data;
  },
  // Gọi API tải thêm thẻ cho 1 cột cụ thể
  async loadMoreCards(stageCode: string, page: number): Promise<KanbanCard[]> {
    const res: any = await request.get(`${BASE_URL}/cards/load-more`, {
      params: { stageCode, page, limit: 20 }
    });
    return res.result || res.data;
  }
};