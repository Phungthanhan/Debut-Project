import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AdminDashboardService, { type ManagerDashboardResponse, type TeamDailySummary } from '../services/admin-dashboard.service';

export const useAdminDashboardStore = defineStore('adminDashboardStore', () => {
  const dashboardStats = ref<ManagerDashboardResponse | null>(null);
  const teamDaily = ref<TeamDailySummary[]>([]);
  const loading = ref(false);

  const fetchDashboardData = async (date: string) => {
    loading.value = true;
    try {
      // Gọi song song 2 API để tiết kiệm thời gian
      const [statsRes, dailyRes] = await Promise.all([
        AdminDashboardService.getTeamDashboard(),
        AdminDashboardService.getTeamDailySummary(date)
      ]);

      if (statsRes.code === 1000) dashboardStats.value = statsRes.result;
      if (dailyRes.code === 1000) teamDaily.value = dailyRes.result;
    } catch (e: any) {  
      ElMessage.error('Lỗi tải dữ liệu quản trị');
    } finally {
      loading.value = false;
    }
  };

  return { dashboardStats, teamDaily, loading, fetchDashboardData };
});