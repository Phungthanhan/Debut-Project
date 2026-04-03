import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmSalesDashboardService, type SalesDashboardResponse } from '../services/crm-sales-dashboard.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmSalesDashboardStore = defineStore('crmSalesDashboard', () => {
  const appStore = useAppStore();
  
  const dashboardData = ref<SalesDashboardResponse | null>(null);
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  const fetchDashboardData = async () => {
    isLoading.value = true;
    try {
      const res: any = await crmSalesDashboardService.getDashboardData();
      dashboardData.value = res.result || res.data;
    } catch (error: any) {
      console.error("Lỗi lấy dữ liệu Dashboard:", error);
      appStore.notifyError("Không thể tải dữ liệu Dashboard. Vui lòng thử lại.");
    } finally {
      isLoading.value = false;
    }
  };

  const approveKpiAction = async (kpiId: number) => {
    isSubmitting.value = true;
    try {
      await crmSalesDashboardService.approveKpi(kpiId);
      appStore.notifySuccess("Đã chấp nhận chỉ tiêu mới!");
      await fetchDashboardData(); // Tải lại Dashboard
    } catch (e: any) {
      appStore.notifyError("Lỗi khi xác nhận KPI");
    } finally { isSubmitting.value = false; }
  };

  const rejectKpiAction = async (kpiId: number) => {
    isSubmitting.value = true;
    try {
      await crmSalesDashboardService.rejectKpi(kpiId);
      appStore.notifySuccess("Đã từ chối chỉ tiêu mới!");
      await fetchDashboardData(); 
    } catch (e: any) {
      appStore.notifyError("Lỗi khi từ chối KPI");
    } finally { isSubmitting.value = false; }
  };

  return {
    dashboardData, isLoading, isSubmitting, // 🌟 Export thêm
    fetchDashboardData, approveKpiAction, rejectKpiAction // 🌟 Export thêm
  };
});