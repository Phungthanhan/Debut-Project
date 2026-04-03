import request from '@/shared/services/request';

// --- INTERFACES ---
export interface GlobalMetricsDto {
  activeLeadsInWorkflow: number;
  messagesSentToday: number;
  totalBlacklisted: number;
}

export interface RecentActivityDto {
  id: number;
  leadId: number;
  leadName: string;
  interactionType: string;
  interactedAt: string;
  description?: string;
}

export const crmAutomationDashboardService = {
  getMetrics() {
    return request.get<any, GlobalMetricsDto>('/crm/automation/admin/dashboard/metrics');
  },

  getRecentActivities() {
    return request.get<any, RecentActivityDto[]>('/crm/automation/admin/dashboard/recent-activities');
  }
};