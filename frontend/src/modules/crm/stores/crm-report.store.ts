// frontend/src/modules/crm/stores/crm-report.store.ts
import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmReportService } from '../services/crm-report.service';
import { useAppStore } from '@/stores/app.store';
import type { TeamDailySummaryResponse, DailyPerformanceResponse } from '../services/crm-report.service'; // 🌟 Lấy từ Service

export const useCrmReportStore = defineStore('crmReport', () => {
  const appStore = useAppStore();

  const isLoading = ref(false);
  const instructorStats = ref<any[]>([]);
  const saleStats = ref<any[]>([]);
  const tagStats = ref<any[]>([]);

  const teamSummary = ref<TeamDailySummaryResponse[]>([]);
  const staffDetail = ref<DailyPerformanceResponse | null>(null);
  const loadingTeam = ref(false);
  const loadingDetail = ref(false);

  const fetchAllReports = async () => {
    isLoading.value = true;
    try {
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

  const fetchTeamSummary = async (date: string) => {
    loadingTeam.value = true;
    try {
      teamSummary.value = await crmReportService.getTeamDailySummary(date) || [];
    } catch (error: any) {
      console.error(error);
      appStore.notifyError('Lỗi khi tải báo cáo đội Sale');
      teamSummary.value = [];
    } finally {
      loadingTeam.value = false;
    }
  };

  const fetchStaffDetail = async (userId: number, date: string) => {
    loadingDetail.value = true;
    try {
      staffDetail.value = await crmReportService.getStaffDailyPerformance(userId, date) || null;
    } catch (error: any) {
      console.error(error);
      appStore.notifyError('Lỗi khi tải chi tiết nhân viên');
      staffDetail.value = null;
    } finally {
      loadingDetail.value = false;
    }
  };

  return {
    isLoading,
    instructorStats,
    saleStats,
    tagStats,
    teamSummary,
    staffDetail,
    loadingTeam,
    loadingDetail,
    fetchAllReports,
    fetchTeamSummary,
    fetchStaffDetail
  };
});