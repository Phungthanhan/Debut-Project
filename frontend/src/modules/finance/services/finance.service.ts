import request from '@/shared/services/request';
import type { FinanceDashboardData } from '../models/finance.model';

const BASE_URL = '/finance';

export const financeService = {
  async getDashboard(startDate: string, endDate: string, groupBy: string): Promise<FinanceDashboardData> {
    // Ép kiểu 'any' cho response nếu file request.ts của bạn có dùng interceptor tự động unwrap
    const res: any = await request.get(`${BASE_URL}/dashboard`, {
      params: { startDate, endDate, groupBy }
    });
    return res.data?.result || res.result || res.data;
  },

  getExportCsvUrl(startDate: string, endDate: string): string {
    return `${import.meta.env.VITE_API_BASE_URL}${BASE_URL}/export?startDate=${startDate}&endDate=${endDate}`;
  }
};