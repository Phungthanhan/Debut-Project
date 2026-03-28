import { defineStore } from 'pinia';
import { ref } from 'vue';
import { 
  crmDashboardService, 
  type OverviewReport, 
  type ConversionRateReport, 
  type LeaderboardRecord, 
  type RoiReport,
  type PipelineComparisonResponse,
  type DailyStatResponse // 🌟 Import type
} from '../services/crm-dashboard.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmDashboardStore = defineStore('crmDashboard', () => {
  const appStore = useAppStore();
  
  const overview = ref<OverviewReport | null>(null);
  const funnelData = ref<ConversionRateReport[]>([]);
  const leaderboard = ref<LeaderboardRecord[]>([]);
  const roiData = ref<RoiReport[]>([]);
  const pipelineComparison = ref<PipelineComparisonResponse[]>([]); // 🌟 Thêm State
  
  const isLoading = ref(false);
  const dailyStats = ref<DailyStatResponse[]>([]);

  const fetchDashboardData = async (monthYear: string) => {
    isLoading.value = true;
    try {
      // 🌟 Thêm getPipelineComparison vào Promise.all
      const [overviewRes, funnelRes, boardRes, roiRes, pipelineRes, dailyRes] = await Promise.all([
      crmDashboardService.getOverview(monthYear),
      crmDashboardService.getConversionRate(monthYear),
      crmDashboardService.getLeaderboard(monthYear),
      crmDashboardService.getRoiReport(monthYear),
      crmDashboardService.getPipelineComparison(monthYear),
      crmDashboardService.getDailyStats(monthYear) // <--- MỚI
    ]);

      // Tương thích với ApiResponse chuẩn của bạn (nằm trong .result)
      overview.value = (overviewRes as any).result || overviewRes;
      funnelData.value = (funnelRes as any).result || [];
      leaderboard.value = (boardRes as any).result || [];
      roiData.value = (roiRes as any).result || [];
      dailyStats.value = (dailyRes as any).result || [];
      pipelineComparison.value = (pipelineRes as any).result || [];
      
    } catch (error) {
      appStore.notifyError('Lỗi tải dữ liệu báo cáo Dashboard');
    } finally {
      isLoading.value = false;
    }
  };

  return {
    overview,
    funnelData,
    leaderboard,
    roiData,
    pipelineComparison, // 🌟 Export state
    isLoading,
    dailyStats,
    fetchDashboardData
  };
});