import request from '@/modules/auth/utils/request';
import type { FinanceDashboardData } from '../models/finance.model';

const BASE_URL = '/finance';

export const financeService = {
  async getDashboard(startDate: string, endDate: string, groupBy: string): Promise<FinanceDashboardData> {
    const res: any = await request.get(`${BASE_URL}/dashboard`, {
      params: { startDate, endDate, groupBy }
    });
    return res.data?.result || res.result || res;
  },

  getExportCsvUrl(startDate: string, endDate: string): string {
    const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';
    return `${baseUrl}${BASE_URL}/export?startDate=${startDate}&endDate=${endDate}`;
  }
};