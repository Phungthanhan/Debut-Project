import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmPipelineService, type KanbanBoardResponse, type KanbanColumn } from '../services/crm-pipeline.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmPipelineStore = defineStore('crmPipeline', () => {
  const appStore = useAppStore();
  
  const boardData = ref<KanbanBoardResponse | null>(null);
  const isLoading = ref(false);
  const myPipelines = ref<any[]>([]);

  const fetchKanbanBoard = async (pipelineId: number, filterParams = {}) => {
    isLoading.value = true;
    try {
      const res: any = await crmPipelineService.getKanbanBoard(pipelineId, filterParams);
      const rawData = res.result || res.data || res;
      const rawColumns = rawData.columns || [];

      const columns = rawColumns.map((col: KanbanColumn) => ({
        ...col,
        currentPage: 0,
        hasMore: col.leads?.length >= 20, 
        isLoadingMore: false
      }));
      
      boardData.value = { ...rawData, columns };
    } catch (error: any) {
      appStore.notifyError('Lỗi tải dữ liệu Pipeline: ' + (error.message || 'Lỗi logic code'));
    } finally {
      isLoading.value = false;
    }
  };

  // 🌟 SỬA LẠI THAM SỐ NHẬN VÀO (Đổi newStageId thành cục payload)
  const moveLeadToStage = async (leadId: number, payload: any) => {
    try {
      await crmPipelineService.updateLeadStage(leadId, payload);
      appStore.notifySuccess('Đã cập nhật tiến độ khách hàng!');
    } catch (error: any) {
      appStore.notifyError('Lỗi khi chuyển bước. Đang khôi phục lại...');
      if (boardData.value) fetchKanbanBoard(boardData.value.pipelineId);
    }
  };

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
        column.hasMore = false; 
      }
    } catch (error) {
      console.error('Lỗi tải thêm Lead', error);
    } finally {
      column.isLoadingMore = false;
    }
  };

  const fetchMyPipelines = async () => {
    try {
      const res: any = await crmPipelineService.getMyPipelines();
      myPipelines.value = res.result || res.data || [];
    } catch (error) {
      console.error('Lỗi tải danh sách Pipeline của tôi', error);
    }
  };

  

  return {
    boardData, isLoading, myPipelines,
    fetchKanbanBoard, moveLeadToStage, loadMoreLeads, fetchMyPipelines
  };
});