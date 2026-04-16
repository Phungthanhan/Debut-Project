import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmAutomationDashboardService, type GlobalMetricsDto, type RecentActivityDto } from '../services/crm-automation-dashboard.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmAutomationDashboardStore = defineStore('crmAutomationDashboard', () => {
  const appStore = useAppStore();
  
  const metrics = ref<GlobalMetricsDto>({
    activeLeadsInWorkflow: 0,
    messagesSentToday: 0,
    totalBlacklisted: 0
  });
  const activities = ref<RecentActivityDto[]>([]);
  
  const isLoading = ref(false);
  const isRefreshingFeed = ref(false);

  // 🌟 Hàm tiện ích giúp bóc vỏ dữ liệu thông minh (Chống lỗi cho cả Array và Object)
  const extractData = (res: any, fallbackValue: any) => {
    if (!res) return fallbackValue;
    if (Array.isArray(res)) return res; // Nếu là mảng trực tiếp (Code cũ)
    return res.data || res.result || fallbackValue; // Nếu là ApiResponse (Code mới)
  };

  const fetchDashboardData = async () => {
    isLoading.value = true;
    try {
      const [metricsRes, activitiesRes]: any = await Promise.all([
        crmAutomationDashboardService.getMetrics(),
        crmAutomationDashboardService.getRecentActivities()
      ]);
      
      // 🌟 Sử dụng hàm extractData để bóc vỏ an toàn
      metrics.value = extractData(metricsRes, metrics.value);
      activities.value = extractData(activitiesRes, []);
      
    } catch (error) {
      appStore.notifyError("Không thể tải dữ liệu Tổng đài.");
    } finally {
      isLoading.value = false;
    }
  };

  const refreshActivitiesSilently = async () => {
    isRefreshingFeed.value = true;
    try {
      const activitiesRes: any = await crmAutomationDashboardService.getRecentActivities();
      // 🌟 Sử dụng hàm extractData
      activities.value = extractData(activitiesRes, []);
    } catch (error) {
      console.error("Lỗi refresh feed", error);
    } finally {
      isRefreshingFeed.value = false;
    }
  };

  return {
    metrics, activities, isLoading, isRefreshingFeed,
    fetchDashboardData, refreshActivitiesSilently
  };
});