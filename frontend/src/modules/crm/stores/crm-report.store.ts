import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmReportService } from '../services/crm-report.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmReportStore = defineStore('crmReport', () => {
  const appStore = useAppStore();

  const isLoading = ref(false);
  const instructorStats = ref<any[]>([]);
  const saleStats = ref<any[]>([]);
  const tagStats = ref<any[]>([]);

  const fetchAllReports = async () => {
    isLoading.value = true;
    try {
      // Gọi 3 API cùng lúc để tăng tốc độ load trang (Chạy song song)
      const [instructors, sales, tags] = await Promise.all([
        crmReportService.getInstructorConversion(),
        crmReportService.getSalePerformance(),
        crmReportService.getTagRoi()
      ]);

      instructorStats.value = instructors || [];
      saleStats.value = sales || [];
      tagStats.value = tags || [];
    } catch (error: any) {
      console.error(error);
      appStore.notifyError('Lỗi khi tải dữ liệu báo cáo CRM');
    } finally {
      isLoading.value = false;
    }
  };

  return {
    isLoading,
    instructorStats,
    saleStats,
    tagStats,
    fetchAllReports
  };
});