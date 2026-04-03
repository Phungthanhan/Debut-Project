import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmIntegrationService } from '../services/crm-integration.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmIntegrationStore = defineStore('crmIntegration', () => {
  const appStore = useAppStore();
  
  // State lưu trữ các Key
  const configs = ref({
    BREVO_API_KEY: '',
    ZALO_APP_ID: '',
    ZALO_SECRET_KEY: '',
    ZALO_OA_ID: ''
  });
  
  const isLoading = ref(false);
  const isSaving = ref<Record<string, boolean>>({}); // Loading riêng cho từng nút Save
  const isTestingBrevo = ref(false);

  // 🌟 Hàm tiện ích bóc vỏ dữ liệu (Đồng bộ toàn dự án)
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data !== undefined ? res.data : (res.result !== undefined ? res.result : fallbackValue);
  };

  // Khởi tạo lấy tất cả cấu hình
  const fetchAllConfigs = async () => {
    isLoading.value = true;
    try {
      const keys = Object.keys(configs.value);
      for (const key of keys) {
        // Gọi API, nếu lỗi (404 chưa có config) thì trả về null thay vì object rườm rà
        const res: any = await crmIntegrationService.getConfig(key).catch(() => null);
        
        // Bóc vỏ an toàn, lấy ra object config { value: '...' }
        const configData = extractData(res, { value: '' });
        
        // Gán vào state
        (configs.value as any)[key] = configData.value || '';
      }
    } catch (error) {
      console.error("Lỗi khi tải cấu hình", error);
    } finally {
      isLoading.value = false;
    }
  };

  const saveConfigAction = async (key: string, value: string) => {
    isSaving.value[key] = true;
    try {
      await crmIntegrationService.updateConfig(key, value);
      appStore.notifySuccess(`Đã lưu cấu hình [${key}] thành công!`);
    } catch (error: any) {
      // 🌟 Lấy câu báo lỗi chi tiết từ backend nếu có
      const errorMsg = error.response?.data?.message || `Lỗi khi lưu cấu hình [${key}].`;
      appStore.notifyError(errorMsg);
    } finally {
      isSaving.value[key] = false;
    }
  };

  const testBrevoAction = async (apiKey: string) => {
    if (!apiKey) {
      appStore.notifyWarning("Vui lòng nhập API Key trước khi test.");
      return;
    }
    
    isTestingBrevo.value = true;
    try {
      const res: any = await crmIntegrationService.testBrevoConnection(apiKey);
      // 🌟 Bóc vỏ an toàn khi hiển thị thông báo
      appStore.notifySuccess(extractData(res, "Kết nối Brevo thành công! API Key hợp lệ."));
    } catch (error: any) {
      // Bắt lỗi chi tiết
      const errorMsg = error.response?.data?.message || "Kết nối Brevo thất bại. Vui lòng kiểm tra lại Key.";
      appStore.notifyError(errorMsg);
    } finally {
      isTestingBrevo.value = false;
    }
  };

  return {
    configs, isLoading, isSaving, isTestingBrevo,
    fetchAllConfigs, saveConfigAction, testBrevoAction
  };
});