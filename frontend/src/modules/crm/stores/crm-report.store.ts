import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmReportService } from '../services/crm-report.service';
import { useAppStore } from '@/stores/app.store';
import type { TeamDailySummaryResponse, DailyPerformanceResponse } from '../models/crm-report.model';

export const useCrmReportStore = defineStore('crmReport', () => {
  const appStore = useAppStore();

  const isLoading = ref(false);
  const instructorStats = ref<any[]>([]);
  const saleStats = ref<any[]>([]);
  const tagStats = ref<any[]>([]);

  // 🔥 THÊM MỚI: State cho Báo cáo Ngày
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

  // 🔥 THÊM MỚI: Action tải báo cáo Đội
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

  // 🔥 THÊM MỚI: Action tải chi tiết Nhân viên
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
    // Trả ra các state mới
    teamSummary,
    staffDetail,
    loadingTeam,
    loadingDetail,
    // Trả ra các action
    fetchAllReports,
    fetchTeamSummary,
    fetchStaffDetail
  };
});