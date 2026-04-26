import request from '@/shared/services/request';

export interface StaffStatusResponse {
  userId: number;
  staffName?: string;
  maxLeadsCapacity: number;
  currentLeadsCount: number;
  isAutoReceive: boolean;
  pipelineConfigs?: { pipelineId: number, maxCapacity: number }[];
}

export interface KpiResponse {
  id?: number;
  salesId: number;
  periodType: string; 
  targetPeriod: string; 
  targetLeads: number;
  targetRevenue: number;
  deadline?: string; 
  status?: string;
  proposedTargetLeads?: number;
  proposedTargetRevenue?: number;
  proposedDeadline?: string;
  reviseReason?: string;
}

export interface PipelineConfigDto {
  pipelineId: number;
  maxCapacity: number;
}

// 🌟 THÊM 2 INTERFACE MỚI
export interface PipelineAssignRequest {
  pipelines: PipelineConfigDto[]; // Đổi từ pipelineIds thành pipelines
  danglingAction?: string | null;
  newAssigneeId?: number | null;
}

export interface RevocationAnalyzeResponse {
  hasRevokedPipelines: boolean;
  affectedLeadsCount: number;
}

export interface StaffPipelineDetail {
  userId: number;
  staffName: string;
  maxCapacity: number;
  currentLeads: number;
  isActive: boolean;
}

export interface PipelineStaffStatResponse {
  pipelineId: number;
  pipelineName: string;
  totalSales: number;
  totalCapacity: number;
  currentTotalLeads: number;
  staffDetails: StaffPipelineDetail[];
}

const BASE_URL = '/crm/manager';

export const crmStaffManagerService = {
  getStaffStatus() {
    return request.get<any, StaffStatusResponse[]>(`${BASE_URL}/staff`);
  },
  toggleStaffStatus(userId: number) {
    return request.patch<any, any>(`${BASE_URL}/staff/${userId}/toggle-status`);
  },
  updateCapacity(userId: number, maxLeadsCapacity: number) {
    return request.patch<any, any>(`${BASE_URL}/staff/${userId}/capacity`, { maxLeadsCapacity });
  },
  
  // 🌟 ĐÃ SỬA THAM SỐ THỨ 2 THÀNH payload
  analyzeRevocation(userId: number, payload: PipelineAssignRequest) {
    return request.post<any, RevocationAnalyzeResponse>(`${BASE_URL}/staff/${userId}/analyze-revocation`, payload);
  },
  
  updateAllowedPipelines(userId: number, payload: PipelineAssignRequest) {
    return request.patch<any, void>(`${BASE_URL}/staff/${userId}/pipelines`, payload);
  },
  
  reassignLeads(payload: { leadIds: number[]; newAssigneeId: number }) {
    return request.post<any, void>(`${BASE_URL}/leads/reassign-bulk`, payload);
  },
  // 🌟 SỬA ĐƯỜNG DẪN VÀ CÁCH TRUYỀN DATA
  distributeAuto(pipelineId: number) {
    return request.post<any, string>(`/crm/leads/pool/distribute-auto`, { pipelineId });
  },

  getKpis(periodType: string, targetPeriod: string) {
    return request.get<any, KpiResponse[]>(`${BASE_URL}/kpis`, { params: { periodType, targetPeriod } });
  },
  createKpi(payload: KpiResponse) {
    return request.post<any, number>(`${BASE_URL}/kpis`, payload);
  },
  updateKpi(id: number, payload: { targetLeads: number; targetRevenue: number; deadline?: string }) {
    return request.put<any, void>(`${BASE_URL}/kpis/${id}`, payload);
  },

  // 🌟 3 API MỚI CHO LUỒNG KPI ENTERPRISE
  importBulkKpis(payload: any) {
    return request.post<any, void>(`${BASE_URL}/kpis/bulk`, payload);
  },
  lockKpis(periodType: string, targetPeriod: string) {
    return request.patch<any, void>(`${BASE_URL}/kpis/lock`, null, { params: { periodType, targetPeriod } });
  },
  reviseKpi(id: number, payload: { targetLeads: number; targetRevenue: number; deadline: string; reason: string }) {
    return request.put<any, void>(`${BASE_URL}/kpis/${id}/revise`, payload);
  },
  getPipelineStaffStats(pipelineId: number) {
    return request.get<any, PipelineStaffStatResponse>(`${BASE_URL}/pipelines/${pipelineId}/staff-stats`);
  },
  // Thêm vào dưới hàm reviseKpi
  cancelKpiRevision(id: number) {
    return request.patch<any, void>(`${BASE_URL}/kpis/${id}/cancel-revise`);
  },
  // API lấy danh sách khách đang chăm
  getActiveLeadsForReassign(userId: number) {
    return request.get<any, any[]>(`${BASE_URL}/staff/${userId}/active-leads`);
  },
  getUsersWithoutRole() {
    return request.get<any, any[]>(`${BASE_URL}/users/no-role`);
  },
  assignRoles(payload: { userIds: number[], roleName: string }) {
    return request.post<any, void>(`${BASE_URL}/roles/assign`, payload);
  },
  searchUsersNoRole(keyword: string) {
    return request.get<any, any>(`${BASE_URL}/users/no-role/search`, { params: { keyword } });
  },
  // API Tự động hóa
  getAutomationRules() {
    return request.get<any, any>(`${BASE_URL}/roles/automation-rules`);
  },
  toggleAutomationRule(ruleId: number, isActive: boolean) {
    return request.post<any, void>(`${BASE_URL}/roles/automation-rules/toggle`, { ruleId, isActive });
  }
};