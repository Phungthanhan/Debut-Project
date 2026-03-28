import { defineStore } from 'pinia';
import { financeService } from '../services/finance.service';
import type { FinanceDashboardData } from '../models/finance.model';
import { ElMessage } from 'element-plus';

export const useFinanceStore = defineStore('finance', {
  state: () => ({
    isLoading: false,
    dashboardData: null as FinanceDashboardData | null,
  }),
  
  actions: {
    async fetchDashboard(startDate: string, endDate: string, groupBy = 'month') {
      this.isLoading = true;
      try {
        this.dashboardData = await financeService.getDashboard(startDate, endDate, groupBy);
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || error.message || 'Lỗi tải dữ liệu tài chính');
        this.dashboardData = null;
      } finally {
        this.isLoading = false;
      }
    },

    exportCsv(startDate: string, endDate: string) {
      ElMessage.info('Đang tải file CSV...');
      const url = financeService.getExportCsvUrl(startDate, endDate);
      window.open(url, '_blank');
    }
  }
});