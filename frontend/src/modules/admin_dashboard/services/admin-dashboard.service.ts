import request from '@/shared/services/request';

export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

export interface TopPerformer {
  user_id: number;
  full_name: string;
  revenue: number;
}

export interface ManagerDashboardResponse {
  total_team_revenue: number;
  top_performers: TopPerformer[];
}

export interface TeamDailyOverview {
  new_leads_assigned: number;
  leads_won: number;
  leads_lost: number;
  total_activities: number;
  sla_violated: number;
}

export interface TeamDailySummary {
  staff_id: number;
  staff_name: string;
  overview: TeamDailyOverview;
}

class AdminDashboardService {
  // API 5.3: Tổng quan toàn đội & Top Performers
  getTeamDashboard() {
    return request.get<any, ApiResponse<ManagerDashboardResponse>>('/dashboard/managers/team');
  }

  // Lấy báo cáo hàng ngày của từng Sale (Dựa vào hàm getTeamDailySummary ở Backend)
  // Giả định bạn đã map API này ra đường dẫn /crm/reports/team-daily ở Controller
  getTeamDailySummary(date: string) {
    return request.get<any, ApiResponse<TeamDailySummary[]>>('/crm/reports/team-daily', { params: { date } });
  }
}

export default new AdminDashboardService();