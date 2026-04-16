import request from '@/shared/services/request';

// --- INTERFACES ---
export interface AnalyticsChartDto {
  date: string;
  delivered: number;
  opens: number;
  clicks: number;
  failed: number;
}

export interface CampaignInteractionDto {
  id: number;
  leadId: number;
  leadName: string;
  interactionType: string;
  interactedAt: string;
}

export interface FailedEnrollmentDto {
  id: number;
  leadId: number;
  leadName: string;
  status: string;
  errorMessage: string;
  failedAt: string;
}

export const crmCampaignReportService = {
  // 1. Lấy dữ liệu biểu đồ
  getAnalyticsChart(id: number, startDate: string, endDate: string) {
    return request.get<any, AnalyticsChartDto[]>(`/crm/automation/campaigns/${id}/analytics-chart`, {
      params: { startDate, endDate }
    });
  },

  // 2. Lấy log tương tác mới nhất
  getRecentInteractions(id: number) {
    return request.get<any, CampaignInteractionDto[]>(`/crm/automation/campaigns/${id}/interactions`);
  },

  // 3. Lấy danh sách khách đang kẹt/lỗi (Giả định có API này để list ra bảng Cứu hộ)
  getFailedEnrollments(id: number) {
    return request.get<any, FailedEnrollmentDto[]>(`/crm/automation/campaigns/${id}/enrollments/failed`);
  },

  // 4. Action Cứu hộ hàng loạt
  retryAllFailed(id: number) {
    return request.post<any, string>(`/crm/automation/campaigns/${id}/retry-failed`);
  },
  cancelEnrollment(campaignId: number, enrollmentId: number) {
    return request.delete(`/crm/automation/campaigns/${campaignId}/enrollments/${enrollmentId}`);
  }
};