// frontend/src/modules/crm/stores/crm-automation.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmAutomationService } from '../services/crm-automation.service';
import type { CreateWorkflowDto } from '../services/crm-automation.service'; // 🌟 Lấy từ Service
import { ElMessage } from 'element-plus';

export const useCrmAutomationStore = defineStore('crmAutomation', () => {
  const isSubmitting = ref(false); 
  const isSyncing = ref(false);    

  const syncTemplates = async () => {
    isSyncing.value = true;
    try {
      await crmAutomationService.syncBrevoTemplates();
      ElMessage.success('🎉 Đồng bộ dữ liệu từ Brevo thành công!');
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Có lỗi xảy ra khi đồng bộ từ Brevo!';
      ElMessage.error(msg);
      throw error;
    } finally {
      isSyncing.value = false;
    }
  };
  
  const createWorkflow = async (data: CreateWorkflowDto) => {
    isSubmitting.value = true;
    try {
      const response: any = await crmAutomationService.createWorkflow(data);
      ElMessage.success('🚀 Kích hoạt Kịch bản tự động thành công!');
      return response.data;
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Có lỗi xảy ra khi lưu Kịch bản!';
      ElMessage.error(msg);
      throw error;
    } finally {
      isSubmitting.value = false;
    }
  };

  return { 
    isSubmitting, 
    isSyncing, 
    syncTemplates, 
    createWorkflow 
  };
});