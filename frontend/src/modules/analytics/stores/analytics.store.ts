import { defineStore } from 'pinia';
import { ref } from 'vue';
import { AnalyticsService } from '../services/analytics.service';
import type { DashboardOverview } from '../types/analytics.type';
import { ElMessage } from 'element-plus';

export const useAnalyticsStore = defineStore('analytics', () => {
  const data = ref<DashboardOverview | null>(null);
  const loading = ref(false);

  const fetchDashboard = async () => {
    loading.value = true;
    try {
      const res = await AnalyticsService.getDashboardOverview();
      const responseData = (res as any).data || res;
      if (responseData.code === 1000) {
        data.value = responseData.result;
      }
    } catch (error) {
      ElMessage.error("Không thể tải dữ liệu báo cáo!");
      console.error(error);
    } finally {
      loading.value = false;
    }
  };

  return { data, loading, fetchDashboard };
});