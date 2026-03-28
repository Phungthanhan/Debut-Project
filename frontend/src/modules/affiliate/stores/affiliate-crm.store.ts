import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AffiliateCrmService, { type PipelineResponse, type StageResponse, type LeadListResponse } from '../services/affiliate-crm.service';

export const useAffiliateCrmStore = defineStore('affiliateCrmStore', () => {
  const pipelines = ref<PipelineResponse[]>([]);
  const stages = ref<StageResponse[]>([]);
  const leads = ref<LeadListResponse[]>([]);
  
  const currentPipelineId = ref<number | null>(null);
  const loadingBoard = ref(false);

  // Khởi tạo Board: Load Phễu -> Chọn Phễu 1 -> Load Cột -> Load Thẻ
  const initBoard = async () => {
    loadingBoard.value = true;
    try {
      const res = await AffiliateCrmService.getPipelines();
      if (res.code === 1000 && res.result.length > 0) {
        pipelines.value = res.result;
        currentPipelineId.value = res.result[0]!.id;
        await loadBoardData(currentPipelineId.value);
      }
    } catch (e) {
      ElMessage.error('Không thể tải dữ liệu phễu bán hàng');
    } finally {
      loadingBoard.value = false;
    }
  };

  const loadBoardData = async (pipelineId: number) => {
    loadingBoard.value = true;
    try {
      const [stageRes, leadRes] = await Promise.all([
        AffiliateCrmService.getStages(pipelineId),
        AffiliateCrmService.getLeads(pipelineId)
      ]);
      if (stageRes.code === 1000) stages.value = stageRes.result;
      if (leadRes.code === 1000) leads.value = leadRes.result;
    } catch (e) {
      ElMessage.error('Lỗi khi tải dữ liệu bảng Kanban');
    } finally {
      loadingBoard.value = false;
    }
  };

  const changePipeline = async (pipelineId: number) => {
    currentPipelineId.value = pipelineId;
    await loadBoardData(pipelineId);
  };

  return {
    pipelines, stages, leads, currentPipelineId, loadingBoard,
    initBoard, loadBoardData, changePipeline
  };
});