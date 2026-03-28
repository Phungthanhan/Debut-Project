import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import KanbanService, { type KanbanStage, type LostReason } from '../services/kanban.service';
// import { Client } from '@stomp/stompjs'; // Bỏ comment nếu dự án bạn dùng StompJS

export const useKanbanStore = defineStore('kanbanStore', () => {
  const stages = ref<KanbanStage[]>([]);
  const loading = ref(false);
  const lostReasons = ref<LostReason[]>([]);

  // Lấy dữ liệu bảng Kanban
  const fetchBoard = async (pipelineId: number) => {
    loading.value = true;
    try {
      const res = await KanbanService.getBoard(pipelineId);
      if (res.code === 1000 || res.code === 200) {
        stages.value = res.result.stages || [];
      }
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải bảng Kanban');
    } finally {
      loading.value = false;
    }
  };

  // Lấy danh sách lý do thất bại
  const fetchLostReasons = async () => {
    try {
      const res = await KanbanService.getLostReasons();
      if (res.code === 1000) lostReasons.value = res.result || [];
    } catch (e) {
      console.error('Lỗi lấy lý do thất bại', e);
    }
  };

  // Gửi lệnh kéo thả qua WebSocket (Real-time)
  const moveCardWs = (cardId: number, targetStageCode: string, version: number) => {
    // 🔥 GIẢ LẬP: Cập nhật UI ngay lập tức (Optimistic UI) cho cảm giác mượt mà
    let movedCard = null;
    let oldStageCode = '';
    
    // Tìm và gỡ thẻ khỏi cột cũ
    for (const stage of stages.value) {
      const cardIdx = stage.cards.findIndex(c => c.id === cardId);
      if (cardIdx !== -1) {
        movedCard = stage.cards.splice(cardIdx, 1)[0];
        stage.totalCards--;
        oldStageCode = stage.code;
        break;
      }
    }

    // Nhét thẻ vào cột mới
    if (movedCard) {
      const targetStage = stages.value.find(s => s.code === targetStageCode);
      if (targetStage) {
        targetStage.cards.unshift(movedCard);
        targetStage.totalCards++;
      }
    }

    // 🚀 THỰC TẾ: Bắn message qua WebSocket ở đây
    /*
    stompClient.publish({
      destination: '/app/move-card',
      body: JSON.stringify({ cardId, targetStageCode, currentVersion: version })
    });
    */
  };

  return {
    stages, loading, lostReasons,
    fetchBoard, fetchLostReasons, moveCardWs
  };
});