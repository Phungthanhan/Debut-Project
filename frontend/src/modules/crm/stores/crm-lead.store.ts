// frontend/src/modules/crm/stores/crm-lead.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmLeadService } from '../services/crm-lead.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmLeadStore = defineStore('crmLead', () => {
  const appStore = useAppStore();
  const isSubmitting = ref(false);

  const quickCapture = async (payload: any) => {
    isSubmitting.value = true;
    try {
      const result = await crmLeadService.quickCapture(payload);
      // Báo thành công bằng hệ thống Notify chung của dự án
      appStore.notifySuccess('🚀 Đã phân tích điểm và bắn Lead thành công!');
      return result;
    } catch (error: any) {
      const errorMsg = error.response?.data?.message || 'Có lỗi xảy ra khi tạo Lead';
      appStore.notifyError(errorMsg);
      throw error; // Ném lỗi ra để component biết mà không đóng Drawer
    } finally {
      isSubmitting.value = false;
    }
  };

  return { isSubmitting, quickCapture };
});