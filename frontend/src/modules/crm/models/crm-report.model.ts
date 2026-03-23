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

// Model cho Báo cáo của 1 nhân viên
export interface DailyPerformanceResponse {
  overview: OverviewMetrics;
  timeline: ActivityLogDto[];
  wonLeads: WonLeadDto[];
}

// Model cho Báo cáo của toàn Đội
export interface TeamDailySummaryResponse {
  staffId: number;
  staffName: string;
  overview: OverviewMetrics;
}