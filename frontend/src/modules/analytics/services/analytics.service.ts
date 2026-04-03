import request from '@/shared/services/request';
import type { DashboardOverview } from '../types/analytics.type';

export const AnalyticsService = {
  getDashboardOverview() {
    return request.get<any, { code: number; result: DashboardOverview }>('/admin/analytics/dashboard');
  }
};