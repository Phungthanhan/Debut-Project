import request from '@/shared/services/request';

export interface OverviewReport {
  totalLeads: number;
  totalWonLeads: number;
  totalExpectedRevenue: number;
  totalActualRevenue: number;
}

export interface ConversionRateReport {
  stageId: number;
  stageName: string;
  leadCount: number;
  conversionPercentage: number;
}

export interface LeaderboardRecord {
  staffId: number;
  staffName: string;
  totalWonLeads: number;
  totalRevenue: number;
  rank: number;
}

export interface RoiReport {
  channelName: string;
  budgetSpent: number;
  revenueGenerated: number;
  roiPercentage: number;
}

// 🌟 THÊM MỚI: DTO So sánh Pipeline
export interface PipelineComparisonResponse {
  pipelineName: string;
  totalLeads: number;
  totalRevenue: number;
}

export interface DailyStatResponse {
  date: string;
  leadCount: number;
  revenue: number;
}

const BASE_URL = '/crm/stats';

export const crmDashboardService = {
  getOverview(monthYear: string) {
    return request.get<any, OverviewReport>(`${BASE_URL}/overview`, { params: { monthYear } });
  },
  // Tìm hàm getConversionRate và sửa lại thành:
  getConversionRate(monthYear: string) {
    return request.get<any, ConversionRateReport[]>(`${BASE_URL}/conversion-rate`, { params: { monthYear } });
  },
  getLeaderboard(monthYear: string) {
    return request.get<any, LeaderboardRecord[]>(`${BASE_URL}/leaderboard`, { params: { monthYear } });
  },
  getRoiReport(monthYear: string) {
    return request.get<any, RoiReport[]>(`${BASE_URL}/roi`, { params: { monthYear } });
  },
  // 🌟 THÊM MỚI: Gọi API Pipeline Comparison
  getPipelineComparison(monthYear: string) {
    return request.get<any, PipelineComparisonResponse[]>(`${BASE_URL}/pipeline-comparison`, { params: { monthYear } });
  },
  getDailyStats(monthYear: string) {
    return request.get<any, DailyStatResponse[]>(`${BASE_URL}/daily`, { params: { monthYear } });
  }
};