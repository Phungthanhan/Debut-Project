import request from '@/shared/services/request';

// --- INTERFACES ---
export interface KpiSummary {
  targetRevenue: number;
  actualRevenue: number;
  targetLeads: number;
  actualLeads: number;
}

export interface LeadHint {
  leadId: number;
  studentName: string;
  phone: string;
  expectedRevenue: number;
  expectedClosingDate: string;
  lastInteractionAt: string;
  daysStale: number;
}

export interface KpiSummary {
  kpiId: number;
  status: string;
  targetRevenue: number;
  actualRevenue: number;
  targetLeads: number;
  actualLeads: number;
  proposedTargetRevenue?: number;
  proposedTargetLeads?: number;
  reviseReason?: string;
}

export interface SalesDashboardResponse {
  kpi: KpiSummary;
  upcomingLeads: LeadHint[];
  staleLeads: LeadHint[];
}

export const crmSalesDashboardService = {
  getDashboardData() {
    // Gọi đúng vào Endpoint Controller bác vừa tạo
    return request.get<any, SalesDashboardResponse>('/crm/leads/dashboard'); 
  },

  approveKpi(kpiId: number) {
    return request.patch<any, void>(`/crm/manager/kpis/${kpiId}/approve`);
  },
  rejectKpi(kpiId: number) {
    return request.patch<any, void>(`/crm/manager/kpis/${kpiId}/reject`);
  }
};