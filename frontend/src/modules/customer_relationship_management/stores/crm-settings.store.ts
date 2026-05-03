import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmSettingService, type PipelineDto, type StageDto, type LostReasonDto, type LeadSourceDto, type TagDto } from '../services/crm-settings.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmSettingsStore = defineStore('crmSettings', () => {
  const appStore = useAppStore();
  
  const pipelines = ref<PipelineDto[]>([]);
  const leadSources = ref<LeadSourceDto[]>([]); // 🌟 THÊM STATE NÀY
  const stages = ref<StageDto[]>([]);
  const lostReasons = ref<LostReasonDto[]>([]);

  const tags = ref<TagDto[]>([]);
  const activeTags = ref<TagDto[]>([]); // Dành cho Sale gắn nhãn
  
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

  // 🌟 Action MỚI: Xóa Cột
  const deleteStageAction = async (id: number, pipelineId: number) => {
    try {
      await crmSettingService.deleteStage(id);
      appStore.notifySuccess('Đã xóa Cột thành công');
      await fetchStages(pipelineId);
      return true;
    } catch (e: any) {
      appStore.notifyError(e.response?.data?.message || 'Lỗi xóa Cột (có thể đang có khách trong cột này)');
      return false;
    }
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

  // 🌟 Action MỚI: Đếm số Lead
  const countLeadsInPipelineAction = async (id: number) => {
    try {
      const res: any = await crmSettingService.countLeadsInPipeline(id);
      return res.result ?? res.data ?? 0;
    } catch (e) {
      console.error('Lỗi khi đếm lead trong pipeline', e);
      return 0; 
    }
  };

  // 🌟 Đã sửa: fallbackId là optional
  const deletePipelineAction = async (id: number, fallbackId?: number) => {
    isSubmitting.value = true;
    try {
      await crmSettingService.deletePipeline(id, fallbackId);
      appStore.notifySuccess(fallbackId ? 'Đã xóa luồng và di tản khách hàng!' : 'Đã xóa luồng thành công!');
      
      // 🌟 LỖI NẰM Ở ĐÂY NÀY BẠN: GỌI LẠI HÀM NÀY ĐỂ BẢNG TỰ LOAD LẠI SAU KHI XÓA
      await fetchPipelines(); 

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

  const fetchAllTags = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSettingService.getAllTags();
      tags.value = res.result || res.data || [];
    } catch (e) { appStore.notifyError('Lỗi tải danh mục Nhãn'); } 
    finally { isLoading.value = false; }
  };

  const fetchActiveTags = async () => {
    try {
      const res: any = await crmSettingService.getActiveTags();
      activeTags.value = res.result || res.data || [];
    } catch (e) { console.error('Lỗi tải danh mục Nhãn để Sale chọn'); } 
  };

  const saveTagAction = async (data: TagDto) => {
    isSubmitting.value = true;
    try {
      data.id ? await crmSettingService.updateTag(data.id, data) : await crmSettingService.createTag(data);
      appStore.notifySuccess('Lưu Nhãn thành công');
      await fetchAllTags();
      return true;
    } catch (e: any) { 
      appStore.notifyError(e.response?.data?.message || 'Lỗi lưu Nhãn'); 
      return false; 
    } finally { isSubmitting.value = false; }
  };

  const toggleTagStatusAction = async (id: number) => {
    try {
      await crmSettingService.toggleTagStatus(id);
      appStore.notifySuccess('Đã đổi trạng thái Nhãn');
      return true;
    } catch (e) { appStore.notifyError('Lỗi đổi trạng thái Nhãn'); return false; }
  };

  // Thêm hàm này vào trong useCrmSettingsStore, trước câu lệnh return
const copyWebhookAction = async (pipelineId: number, token?: string) => {
  if (!token) {
    appStore.notifyError("Luồng này chưa được cấp Token bảo mật. Vui lòng kiểm tra lại!");
    return false;
  }

  // Domain API (Thay bằng URL Backend thực tế trên Production)
  const baseUrl = window.location.origin.includes('localhost') 
    ? 'http://localhost:8080' 
    : 'https://api.goalin.vn'; 
    
  const webhookUrl = `${baseUrl}/api/v1/public/webhooks/pipelines/${pipelineId}/catch?token=${token}`;
  console.log(webhookUrl)
  try {
    await navigator.clipboard.writeText(webhookUrl);
    appStore.notifySuccess(`Đã copy Webhook của luồng #${pipelineId} vào khay nhớ tạm!`);
    return true;
  } catch (err) {
    appStore.notifyError("Trình duyệt không hỗ trợ copy tự động. Vui lòng cấp quyền.");
    return false;
  }
};

  return {
    pipelines, stages, lostReasons, isLoading, isSubmitting, leadSources,
    tags, activeTags, // Xuất biến
    fetchPipelines, savePipeline, fetchStages, saveStage, fetchLostReasons, saveLostReason, deletePipelineAction, fetchLeadSources,
    fetchAllTags, fetchActiveTags, saveTagAction, toggleTagStatusAction, deleteStageAction, countLeadsInPipelineAction, copyWebhookAction
  };
});