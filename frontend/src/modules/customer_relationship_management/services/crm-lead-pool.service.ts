import request from '@/shared/services/request';

const BASE_URL = '/crm/leads/pool';

export const crmLeadPoolService = {
  // 1. Lấy danh sách khách hàng vô chủ trong Ao
  getUnassignedLeads(params: any) {
    return request.get<any, any>(`${BASE_URL}/unassigned`, { params });
  },

  // 2. Sale nhận hàng loạt Lead đã tick chọn
  claimBulkLeads(leadIds: number[]) {
    return request.post<any, any>(`${BASE_URL}/claim-bulk`, { leadIds });
  }
};