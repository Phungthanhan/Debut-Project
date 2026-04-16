import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AdminSettingsService from '../services/admin-settings.service';

export const useAdminSettingsStore = defineStore('adminSettingsStore', () => {
  const loading = ref(false);

  // Lưu tạm dữ liệu cho UI (thực tế bạn sẽ gọi thêm các hàm GET danh sách để hiển thị)
  const kpiList = ref<any[]>([]);
  
  const fetchKpis = async () => {
    loading.value = true;
    try {
      const res = await AdminSettingsService.getKpiDefinitions();
      if (res.code === 1000) kpiList.value = res.result || [];
    } catch (e) {
      ElMessage.error('Lỗi tải danh sách KPI');
    } finally {
      loading.value = false;
    }
  };

  // Các hàm Submit (Dùng chung try-catch cho gọn)
  const executeApi = async (apiCall: Promise<any>, successMsg: string) => {
    loading.value = true;
    try {
      const res = await apiCall;
      if (res.code === 1000 || res.code === 200) {
        ElMessage.success(successMsg);
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Có lỗi xảy ra khi lưu cấu hình');
    } finally {
      loading.value = false;
    }
    return false;
  };

  return { loading, kpiList, fetchKpis, executeApi };
});