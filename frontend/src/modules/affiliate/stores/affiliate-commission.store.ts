import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import AffiliateCommissionService, { type CommissionHistoryResponse } from '../services/affiliate-commission.service';

export const useAffiliateCommissionStore = defineStore('affiliateCommissionStore', () => {
  const history = ref<CommissionHistoryResponse[]>([]);
  const loading = ref(false);

  const fetchHistory = async () => {
    loading.value = true;
    try {
      const res = await AffiliateCommissionService.getMyCommissions();
      if (res.code === 1000) {
        history.value = res.result || [];
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi tải lịch sử giao dịch');
    } finally {
      loading.value = false;
    }
  };

  // Tính tổng tiền đã nhận (SETTLED) để khoe lên đầu trang
  const totalSettledAmount = computed(() => {
    return history.value
      .filter(item => item.status === 'SETTLED')
      .reduce((sum, item) => sum + item.net_amount, 0);
  });

  return {
    history,
    loading,
    fetchHistory,
    totalSettledAmount
  };
});