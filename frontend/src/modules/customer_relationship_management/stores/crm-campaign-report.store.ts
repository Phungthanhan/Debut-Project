import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { crmCampaignReportService, type AnalyticsChartDto, type CampaignInteractionDto, type FailedEnrollmentDto } from '../services/crm-campaign-report.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmCampaignReportStore = defineStore('crmCampaignReport', () => {
  const appStore = useAppStore();
  
  const chartData = ref<AnalyticsChartDto[]>([]);
  const interactions = ref<CampaignInteractionDto[]>([]);
  const failedEnrollments = ref<FailedEnrollmentDto[]>([]);
  
  const isLoading = ref(false);
  const isRetrying = ref(false);

  // Tính toán số liệu tổng cho Phễu (Funnel)
  const funnelSummary = computed(() => {
    return chartData.value.reduce((acc, curr) => {
      acc.delivered += curr.delivered;
      acc.opens += curr.opens;
      acc.clicks += curr.clicks;
      acc.failed += curr.failed;
      return acc;
    }, { delivered: 0, opens: 0, clicks: 0, failed: 0 });
  });

  // 🌟 Hàm tiện ích giúp bóc vỏ dữ liệu thông minh
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res;
    return res.data || res.result || fallbackValue;
  };

  const fetchDashboardData = async (campaignId: number, startDate: string, endDate: string) => {
    isLoading.value = true;
    try {
      // 🌟 Đã bọc .catch() cho cả 3 API và trả về mảng rỗng trực tiếp []
      const [chartRes, intRes, failRes]: any = await Promise.all([
        crmCampaignReportService.getAnalyticsChart(campaignId, startDate, endDate).catch(() => []),
        crmCampaignReportService.getRecentInteractions(campaignId).catch(() => []),
        crmCampaignReportService.getFailedEnrollments(campaignId).catch(() => [])
      ]);
      
      // 🌟 Dùng extractData để gán giá trị an toàn
      chartData.value = extractData(chartRes, []);
      interactions.value = extractData(intRes, []);
      failedEnrollments.value = extractData(failRes, []);
      
    } catch (error) {
      appStore.notifyError("Lỗi hệ thống khi tải báo cáo chiến dịch.");
    } finally {
      isLoading.value = false;
    }
  };

  const retryFailedAction = async (campaignId: number) => {
    isRetrying.value = true;
    try {
      const res: any = await crmCampaignReportService.retryAllFailed(campaignId);
      appStore.notifySuccess(extractData(res, "Đã đưa các tiến trình lỗi vào hàng đợi chạy lại."));
      
      // 🌟 Bóc vỏ an toàn khi load lại list lỗi
      const failRes: any = await crmCampaignReportService.getFailedEnrollments(campaignId);
      failedEnrollments.value = extractData(failRes, []);
    } catch (error) {
      appStore.notifyError("Lỗi khi kích hoạt chạy lại.");
    } finally {
      isRetrying.value = false;
    }
  };

  const cancelEnrollmentAction = async (campaignId: number, enrollmentId: number) => {
    try {
      await crmCampaignReportService.cancelEnrollment(campaignId, enrollmentId);
      appStore.notifySuccess('Đã rút khách hàng này khỏi kịch bản!');
      
      // Load lại danh sách lỗi hiện tại (Lọc bỏ thằng vừa xóa ra khỏi mảng trên UI cho mượt)
      failedEnrollments.value = failedEnrollments.value.filter(e => e.id !== enrollmentId);
      
      return true;
    } catch (e: any) {
      appStore.notifyError(e.response?.data?.message || 'Lỗi khi rút khách hàng.');
      return false;
    }
  };

  return {
    chartData, interactions, failedEnrollments, funnelSummary, isLoading, isRetrying,
    fetchDashboardData, retryFailedAction, cancelEnrollmentAction
  };
});