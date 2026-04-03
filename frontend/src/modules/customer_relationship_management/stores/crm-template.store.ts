import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmTemplateService, type CrmTemplateResponse, type CrmTemplateRequest, type AvailableVariable } from '../services/crm-template.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmTemplateStore = defineStore('crmTemplate', () => {
  const appStore = useAppStore();
  
  const templates = ref<CrmTemplateResponse[]>([]);
  const availableVariables = ref<AvailableVariable[]>([]);
  
  // Các trạng thái Loading để UI làm hiệu ứng vô hiệu hóa nút bấm
  const isLoading = ref(false);
  const isSyncing = ref(false);
  const isSaving = ref(false);
  const isTesting = ref(false);

  // 🌟 Hàm tiện ích bóc vỏ dữ liệu chuẩn Enterprise
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  const fetchTemplates = async (channel?: string) => {
    isLoading.value = true;
    try {
      const res: any = await crmTemplateService.getTemplates(channel);
      // 🌟 Áp dụng bóc vỏ an toàn
      templates.value = extractData(res, []);
    } catch (error) {
      appStore.notifyError("Không thể tải danh sách mẫu gửi.");
    } finally {
      isLoading.value = false;
    }
  };

  const fetchVariables = async () => {
    try {
      const res: any = await crmTemplateService.getAvailableVariables();
      // 🌟 Áp dụng bóc vỏ an toàn
      availableVariables.value = extractData(res, []);
    } catch (error) {
      console.error("Lỗi tải biến số", error);
    }
  };

  const syncBrevoAction = async () => {
    isSyncing.value = true;
    try {
      const res: any = await crmTemplateService.syncBrevo();
      // 🌟 Bóc vỏ lấy câu thông báo từ Backend (nếu có)
      appStore.notifySuccess(extractData(res, "Đồng bộ thành công!"));
      await fetchTemplates('EMAIL');
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Đồng bộ thất bại");
    } finally {
      isSyncing.value = false;
    }
  };

  const saveTemplateAction = async (id: number | null, data: CrmTemplateRequest) => {
    isSaving.value = true;
    try {
      if (id) {
        await crmTemplateService.updateTemplate(id, data);
        appStore.notifySuccess("Cập nhật mẫu thành công");
      } else {
        await crmTemplateService.createTemplate(data);
        appStore.notifySuccess("Tạo mẫu mới thành công");
      }
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Lỗi lưu mẫu gửi");
      return false;
    } finally {
      isSaving.value = false;
    }
  };

  const deleteTemplateAction = async (id: number) => {
    try {
      await crmTemplateService.deleteTemplate(id);
      appStore.notifySuccess("Đã xóa mẫu");
      return true;
    } catch (error: any) {
      // 🌟 Bắt lỗi chi tiết từ backend (VD: "Không thể xóa mẫu đang được dùng trong Automation")
      appStore.notifyError(error.response?.data?.message || "Không thể xóa mẫu này");
      return false;
    }
  };

  const testSendAction = async (id: number, recipient: string) => {
    isTesting.value = true;
    try {
      await crmTemplateService.testSend(id, recipient, {});
      appStore.notifySuccess("Đã gửi tin test thành công, vui lòng kiểm tra!");
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || "Gửi test thất bại");
      return false;
    } finally {
      isTesting.value = false;
    }
  };

  return {
    templates, availableVariables, isLoading, isSyncing, isSaving, isTesting,
    fetchTemplates, fetchVariables, syncBrevoAction, saveTemplateAction, deleteTemplateAction, testSendAction
  };
});