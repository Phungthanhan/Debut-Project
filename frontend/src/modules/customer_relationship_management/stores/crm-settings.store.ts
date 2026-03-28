import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmSettingService, type PipelineDto, type StageDto, type LostReasonDto, type LeadSourceDto } from '../services/crm-settings.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmSettingsStore = defineStore('crmSettings', () => {
  const appStore = useAppStore();
  
  const pipelines = ref<PipelineDto[]>([]);
  const leadSources = ref<LeadSourceDto[]>([]); // 🌟 THÊM STATE NÀY
  const stages = ref<StageDto[]>([]);
  const lostReasons = ref<LostReasonDto[]>([]);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  // --- PIPELINES ---
  const fetchPipelines = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSettingService.getPipelines();
      pipelines.value = res.result || res.data || [];
    } catch (e) { appStore.notifyError('Lỗi tải danh sách Pipeline'); } 
    finally { isLoading.value = false; }
  };

  const savePipeline = async (data: PipelineDto) => {
    isSubmitting.value = true;
    try {
      data.id ? await crmSettingService.updatePipeline(data.id, data) : await crmSettingService.createPipeline(data);
      appStore.notifySuccess('Lưu Pipeline thành công');
      await fetchPipelines();
      return true;
    } catch (e) { appStore.notifyError('Lỗi lưu Pipeline'); return false; } 
    finally { isSubmitting.value = false; }
  };

  // --- STAGES ---
  const fetchStages = async (pipelineId: number) => {
    isLoading.value = true;
    try {
      const res: any = await crmSettingService.getStages(pipelineId);
      stages.value = res.result || res.data || [];
    } catch (e) { appStore.notifyError('Lỗi tải danh sách Cột (Stages)'); } 
    finally { isLoading.value = false; }
  };

  const saveStage = async (data: StageDto) => {
    isSubmitting.value = true;
    try {
      data.id ? await crmSettingService.updateStage(data.id, data) : await crmSettingService.createStage(data);
      appStore.notifySuccess('Lưu bước bán hàng thành công');
      await fetchStages(data.pipelineId);
      return true;
    } catch (e) { appStore.notifyError('Lỗi lưu bước bán hàng'); return false; } 
    finally { isSubmitting.value = false; }
  };

  // --- LOST REASONS ---
  const fetchLostReasons = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSettingService.getLostReasons();
      lostReasons.value = res.result || res.data || [];
    } catch (e) { appStore.notifyError('Lỗi tải Lý do thất bại'); } 
    finally { isLoading.value = false; }
  };

  const saveLostReason = async (data: LostReasonDto) => {
    isSubmitting.value = true;
    try {
      data.id ? await crmSettingService.updateLostReason(data.id, data) : await crmSettingService.createLostReason(data);
      appStore.notifySuccess('Lưu lý do thành công');
      await fetchLostReasons();
      return true;
    } catch (e) { appStore.notifyError('Lỗi lưu lý do'); return false; } 
    finally { isSubmitting.value = false; }
  };

  const deletePipelineAction = async (id: number, fallbackId: number) => {
    isSubmitting.value = true;
    try {
      await crmSettingService.deletePipeline(id, fallbackId);
      appStore.notifySuccess('Đã xóa luồng cũ và di tản khách hàng thành công!');
      await fetchPipelines(); // Tải lại danh sách
      return true;
    } catch (e: any) {
      appStore.notifyError(e.response?.data?.message || 'Lỗi khi xóa luồng');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // 🌟 THÊM HÀM FETCH NGUỒN KHÁCH HÀNG
  const fetchLeadSources = async () => {
    try {
      const res: any = await crmSettingService.getActiveLeadSources();
      leadSources.value = res.result || res.data || [];
    } catch (e) { 
      console.error('Lỗi tải danh sách Nguồn khách hàng'); 
    } 
  };

  return {
    pipelines, stages, lostReasons, isLoading, isSubmitting, leadSources,
    fetchPipelines, savePipeline, fetchStages, saveStage, fetchLostReasons, saveLostReason, deletePipelineAction, fetchLeadSources
  };
});