import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmPipelineService, type KanbanBoardResponse, type KanbanColumn } from '../services/crm-pipeline.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmPipelineStore = defineStore('crmPipeline', () => {
  const appStore = useAppStore();
  
  const boardData = ref<KanbanBoardResponse | null>(null);
  const isLoading = ref(false);

  // 1. Khởi tạo bảng
  // 1. Khởi tạo bảng
  const fetchKanbanBoard = async (pipelineId: number, filterParams = {}) => {
    isLoading.value = true;
    try {
      const res: any = await crmPipelineService.getKanbanBoard(pipelineId, filterParams);
      
      // 🌟 Lấy object data thực tế (phòng trường hợp Axios interceptor đã bóc tách hoặc chưa)
      const rawData = res.result || res.data || res;
      
      // 🌟 Lấy mảng columns từ trong rawData
      const rawColumns = rawData.columns || [];

      // Khởi tạo các state phục vụ Lazy Load cho từng cột
      const columns = rawColumns.map((col: KanbanColumn) => ({
        ...col,
        currentPage: 0,
        hasMore: col.leads?.length >= 20, 
        isLoadingMore: false
      }));
      
      // Gán lại dữ liệu đã biến đổi
      boardData.value = { 
        ...rawData, 
        columns 
      };

      console.log("Dữ liệu Kanban đã tải:", boardData.value);

    } catch (error: any) {
      // Log lỗi thực tế ra console để debug nhanh hơn
      console.error("Chi tiết lỗi tại Store:", error); 
      appStore.notifyError('Lỗi tải dữ liệu Pipeline: ' + (error.message || 'Lỗi logic code'));
    } finally {
      isLoading.value = false;
    }
  };

  // 2. Cập nhật khi kéo thả
  const moveLeadToStage = async (leadId: number, newStageId: number) => {
    try {
      await crmPipelineService.updateLeadStage(leadId, newStageId);
      appStore.notifySuccess('Đã cập nhật tiến độ khách hàng!');
      // Tổng tiền (totalExpectedRevenue) có thể được tính lại ở Frontend để tránh gọi API nhiều lần
    } catch (error: any) {
      appStore.notifyError('Lỗi khi chuyển bước. Đang khôi phục lại...');
      // Rollback UI nếu API lỗi
      if (boardData.value) fetchKanbanBoard(boardData.value.pipelineId);
    }
  };

  // 3. Cuộn để tải thêm thẻ
  const loadMoreLeads = async (stageId: number, filterParams = {}) => {
    if (!boardData.value) return;
    
    const column = boardData.value.columns.find(c => c.stageId === stageId);
    if (!column || !column.hasMore || column.isLoadingMore) return;

    column.isLoadingMore = true;
    try {
      const nextPage = (column.currentPage || 0) + 1;
      const res: any = await crmPipelineService.getLeadsByStage(stageId, { 
        ...filterParams, page: nextPage, size: 20 
      });
      
      const newLeads = res.result?.content || res.data?.content || [];
      if (newLeads.length > 0) {
        column.leads.push(...newLeads);
        column.currentPage = nextPage;
      }
      
      if (newLeads.length < 20) {
        column.hasMore = false; // Đã chạm đáy
      }
    } catch (error) {
      console.error('Lỗi tải thêm Lead', error);
    } finally {
      column.isLoadingMore = false;
    }
  };

  return {
    boardData,
    isLoading,
    fetchKanbanBoard,
    moveLeadToStage,
    loadMoreLeads
  };
});