import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AdminCommissionService, { type AdminTransactionResponse } from '../services/admin-commission.service';

export const useAdminCommissionStore = defineStore('adminCommissionStore', () => {
  const transactions = ref<AdminTransactionResponse[]>([]);
  const totalElements = ref(0);
  const loading = ref(false);
  const settling = ref(false);

  const fetchTransactions = async (params: { page: number; size: number; status?: string }) => {
    loading.value = true;
    try {
      const res = await AdminCommissionService.getTransactions(params);
      if (res.code === 1000) {
        transactions.value = res.result.content || [];
        totalElements.value = res.result.total_elements || 0;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi tải sổ cái hoa hồng');
    } finally {
      loading.value = false;
    }
  };

  // Logic duyệt 1 giao dịch
  const settleSingle = async (id: number) => {
    settling.value = true;
    try {
      const res = await AdminCommissionService.settleTransaction(id);
      if (res.code === 1000) {
        ElMessage.success(`Đã duyệt thanh toán #${id}`);
        return true;
      }
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || `Lỗi duyệt giao dịch #${id}`);
    } finally {
      settling.value = false;
    }
    return false;
  };

  // Logic duyệt hàng loạt (Chạy Promise.allSettled để không bị ngắt quãng nếu có 1 lỗi)
  const bulkSettle = async (ids: number[]) => {
    if (ids.length === 0) return false;
    settling.value = true;
    
    try {
      const promises = ids.map(id => AdminCommissionService.settleTransaction(id));
      const results = await Promise.allSettled(promises);
      
      const successCount = results.filter(r => r.status === 'fulfilled').length;
      const failCount = ids.length - successCount;
      
      if (successCount > 0) {
        ElMessage.success(`Đã duyệt thành công ${successCount} giao dịch!`);
      }
      if (failCount > 0) {
        ElMessage.warning(`Có ${failCount} giao dịch thất bại hoặc đã được duyệt trước đó.`);
      }
      return true;
    } catch (e) {
      ElMessage.error('Lỗi khi thực hiện duyệt hàng loạt');
      return false;
    } finally {
      settling.value = false;
    }
  };

  return { 
    transactions, totalElements, loading, settling, 
    fetchTransactions, settleSingle, bulkSettle 
  };
});