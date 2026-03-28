import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AffiliateService, { type AffiliateStatsResponse } from '../services/affiliate.service';

export const useAffiliateStore = defineStore('affiliateStore', () => {
  const stats = ref<AffiliateStatsResponse>({
    total_leads: 0,
    conversion_rate: 0,
    pending_commission: 0
  });
  const loadingStats = ref(false);

  const fetchDashboardStats = async () => {
    loadingStats.value = true;
    try {
      const res = await AffiliateService.getDashboardStats();
      if (res.code === 1000) {
        stats.value = res.result;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi khi tải dữ liệu thống kê');
    } finally {
      loadingStats.value = false;
    }
  };

  return {
    stats,
    loadingStats,
    fetchDashboardStats
  };
});