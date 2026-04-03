import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadService } from '../services/crm-lead.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadStore = defineStore('crmLead', () => {
  const appStore = useAppStore();
  
  const leads = ref<any[]>([]);
  const totalElements = ref(0);
  const isLoading = ref(false);
  const isSubmitting = ref(false);
  const poolSummaries = ref<any[]>([]); 

  // 🌟 [THÊM MỚI]: State phục vụ QuickCaptureDrawer
  const isCapturingLead = ref(false);
  const availableTags = ref<any[]>([]);

  const fetchLeads = async (params: any) => {
    isLoading.value = true;
    try {
      const res: any = await crmLeadService.searchLeads(params);
      const data = res.result || res.data || res; 
      leads.value = data.content || data.items || [];
      totalElements.value = data.totalElements || data.total_elements || 0;
    } catch (error) { appStore.notifyError('Lỗi tải danh sách Khách hàng'); } 
    finally { isLoading.value = false; }
  };

  const createNewLead = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadService.createLead(payload);
      appStore.notifySuccess('Thêm Khách hàng mới thành công!');
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi tạo khách hàng');
      return false;
    } finally { isSubmitting.value = false; }
  };

  const fetchPoolSummaries = async () => {
    try {
      const res: any = await crmLeadService.getPoolSummaries();
      poolSummaries.value = res.result || res.data || [];
    } catch (error) { console.error("Lỗi tải tóm tắt Ao"); }
  };

  // 🌟 STEP 1: Phân tích file
  const analyzeImportAction = async (file: File) => {
    isSubmitting.value = true;
    try {
      const res: any = await crmLeadService.analyzeImport(file);
      return res.result || res.data;
    } catch (error: any) {
      appStore.notifyError('Lỗi phân tích file Excel. Vui lòng kiểm tra lại định dạng.');
      return null;
    } finally { isSubmitting.value = false; }
  };

  // 🌟 STEP 2: Chốt nạp dữ liệu
  const confirmImportAction = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await crmLeadService.confirmImport(payload);
      appStore.notifySuccess('🎉 Đã nạp dữ liệu khách hàng thành công!');
      await fetchPoolSummaries(); 
      return true;
    } catch (error: any) {
      appStore.notifyError('Lỗi trong quá trình nạp dữ liệu vào hệ thống.');
      return false;
    } finally { isSubmitting.value = false; }
  };

  const moveLeadsPipelineAction = async (pipelineId: number, leadIds: number[]) => {
    isSubmitting.value = true;
    try {
      await crmLeadService.moveLeadsToPipeline(pipelineId, { leadIds });
      appStore.notifySuccess(`Đã chuyển thành công ${leadIds.length} khách hàng sang luồng mới!`);
      await fetchPoolSummaries(); // Cập nhật lại số lượng trên các thẻ Ao chung
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi chuyển luồng khách hàng');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // ==========================================
  // 🌟 [THÊM MỚI]: ACTIONS CHO QUICK CAPTURE
  // ==========================================
  const fetchTags = async () => {
    try {
      const res: any = await crmLeadService.getTags();
      if (res.code === 1000 || res.code === 200) {
        availableTags.value = res.result || [];
      }
    } catch (error) {
      console.error('Lỗi tải danh sách Tags CRM:', error);
    }
  };

  const quickCaptureLead = async (payload: any) => {
    isCapturingLead.value = true;
    try {
      const res: any = await crmLeadService.quickCaptureLead(payload);
      if (res.code === 1000 || res.code === 200) {
        appStore.notifySuccess('Đã bắn Lead cho đội Sale thành công! 🚀');
        return res;
      }
      return Promise.reject(res);
    } catch (error: any) {
      console.error(error);
      // Ném lỗi ra để QuickCaptureDrawer.vue bắt và hiển thị lỗi 400
      throw error; 
    } finally {
      isCapturingLead.value = false;
    }
  };

  // Nhớ export tất cả ra để Component xài được
  return {
    leads, totalElements, isLoading, isSubmitting, poolSummaries,
    isCapturingLead, availableTags, // <-- Export state mới
    fetchLeads, createNewLead, fetchPoolSummaries,
    analyzeImportAction, confirmImportAction, moveLeadsPipelineAction,
    fetchTags, quickCaptureLead     // <-- Export action mới
  };
});