import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmAutomationService } from '../services/crm-automation.service';
import type { CreateTemplateDto, CreateWorkflowDto } from '../services/crm-automation.service';
import { ElMessage } from 'element-plus';

export const useCrmAutomationStore = defineStore('crmAutomation', () => {
  const isSubmitting = ref(false);

  // HÀM NGÀY 5
  const createTemplate = async (data: CreateTemplateDto) => {
    isSubmitting.value = true;
    try {
      const response = await crmAutomationService.createTemplate(data);
      ElMessage.success('🎉 Lưu Template thành công tuyệt đối!');
      return response.data;
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Có lỗi xảy ra khi lưu Template!';
      ElMessage.error(msg);
      throw error;
    } finally {
      isSubmitting.value = false;
    }
  };
  
  // HÀM NGÀY 6
  const createWorkflow = async (data: CreateWorkflowDto) => {
    isSubmitting.value = true;
    try {
      const response = await crmAutomationService.createWorkflow(data);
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
    createTemplate, // Đã mở khóa export hàm này
    createWorkflow 
  };
});