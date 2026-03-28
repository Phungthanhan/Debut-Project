import request from '@/shared/services/request';

// ==========================================
// MODELS
// ==========================================
export interface OverviewMetrics {
  newLeadsAssigned: number;
  leadsWon: number;
  leadsLost: number;
  totalActivities: number;
  slaViolated: number;
}

export interface ActivityLogDto {
  id: number;
  activityType: string;
  outcome: string | null;
  content: string;
  createdAt: string;
}

export interface WonLeadDto {
  leadId: number;
  studentId: number;
  totalScore: number;
  leadType: string;
  closedAt: string;
}

export interface DailyPerformanceResponse {
  overview: OverviewMetrics;
  timeline: ActivityLogDto[];
  wonLeads: WonLeadDto[];
}

export interface TeamDailySummaryResponse {
  staffId: number;
  staffName: string;
  overview: OverviewMetrics;
}

// ==========================================
// SERVICE
// ==========================================
const BASE_URL = '/crm/reports';

export const crmReportService = {
  async getInstructorConversion() {
    const res: any = await request.get(`${BASE_URL}/instructor-conversion`);
    return res.result || res.data;
  },

  async getSalePerformance() {
    const res: any = await request.get(`${BASE_URL}/sale-performance`);
    return res.result || res.data;
  },

  async getTagRoi() {
    const res: any = await request.get(`${BASE_URL}/tag-roi`);
    return res.result || res.data;
  },

  async getTeamDailySummary(date: string) {
    const res: any = await request.get(`${BASE_URL}/team-daily-summary`, { params: { date } });
    return res.result || res.data;
  },

  async getStaffDailyPerformance(userId: number, date: string) {
    const res: any = await request.get(`${BASE_URL}/daily-performance`, { params: { user_id: userId, date } });
    return res.result || res.data;
  }
};