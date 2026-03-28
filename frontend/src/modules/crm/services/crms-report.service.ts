import request from '@/shared/services/request';
import type { ApiResponse } from './crms-lead.service';

export interface OverviewMetrics {
  new_leads_assigned: number;
  leads_won: number;
  leads_lost: number;
  total_activities: number;
  sla_violated: number;
}

export interface ActivityLog {
  id: number;
  activity_type: string;
  outcome: string | null;
  content: string;
  created_at: string;
}

export interface WonLead {
  lead_id: number;
  student_id: number | null;
  total_score: number;
  lead_type: string;
  closed_at: string;
}

export interface DailyPerformanceResponse {
  overview: OverviewMetrics;
  timeline: ActivityLog[];
  won_leads: WonLead[];
}

class CrmsReportService {
  // Lấy báo cáo hiệu suất cá nhân theo ngày (Gọi API dựa trên CrmReportService của Backend)
  // URL giả định tùy thuộc vào Controller của bạn
  getDailyPerformance(date: string) {
    return request.get<any, ApiResponse<DailyPerformanceResponse>>('/crm/reports/team-daily-summary', { 
      params: { date } 
    });
  }
}

export default new CrmsReportService();