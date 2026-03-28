import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import CrmsReportService, { type DailyPerformanceResponse } from '../services/crms-report.service';

export const useCrmsReportStore = defineStore('crmsReportStore', () => {
  const dailyData = ref<DailyPerformanceResponse | null>(null);
  const loading = ref(false);

  const fetchDailyData = async (date: string) => {
    loading.value = true;
    try {
      const res = await CrmsReportService.getDailyPerformance(date);
      if (res.code === 1000) {
        dailyData.value = res.result;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải báo cáo hiệu suất');
    } finally {
      loading.value = false;
    }
  };

  return { dailyData, loading, fetchDailyData };
});