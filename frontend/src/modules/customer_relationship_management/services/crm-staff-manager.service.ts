import request from '@/shared/services/request';

export interface StaffStatusResponse {
  userId: number;
  staffName?: string;
  maxLeadsCapacity: number;
  currentLeadsCount: number;
  isAutoReceive: boolean;
  allowedPipelineIds?: number[]; // 🌟 Thêm mảng này
}

export interface KpiResponse {
  id?: number;
  salesId: number;
  periodType: string;   // <-- Thêm mới
  targetPeriod: string; // <-- Đổi từ targetMonth thành cái này
  targetLeads: number;
  targetRevenue: number;
  deadline?: string; 
}

const BASE_URL = '/crm/manager';

export const crmStaffManagerService = {
  // --- QUẢN LÝ SỨC TẢI & TRẠNG THÁI ---
  getStaffStatus() {
    return request.get<any, StaffStatusResponse[]>(`${BASE_URL}/staff`);
  },
  toggleStaffStatus(userId: number) {
    return request.patch<any, any>(`${BASE_URL}/staff/${userId}/toggle-status`);
  },
  updateCapacity(userId: number, maxLeadsCapacity: number) {
    return request.patch<any, any>(`${BASE_URL}/staff/${userId}/capacity`, { maxLeadsCapacity });
  },
  
  // 🌟 API MỚI: Cập nhật luồng cho Sale
  updateAllowedPipelines(userId: number, pipelineIds: number[]) {
    return request.patch<any, any>(`${BASE_URL}/staff/${userId}/pipelines`, { pipelineIds });
  },
  
  // --- ĐIỀU CHUYỂN & CHIA SỐ ---
  reassignLeads(payload: { leadIds: number[]; newAssigneeId: number }) {
    return request.post<any, any>(`${BASE_URL}/leads/reassign-bulk`, payload);
  },
  distributeAuto(pipelineId: number) {
    return request.post<any, string>(`/crm/leads/pool/distribute-auto/${pipelineId}`);
  },

  // --- QUẢN LÝ KPI ---
  getKpis(periodType: string, targetPeriod: string) {
    return request.get<any, KpiResponse[]>(`${BASE_URL}/kpis`, { 
      params: { periodType, targetPeriod } 
    });
  },
  createKpi(payload: KpiResponse) {
    return request.post<any, number>(`${BASE_URL}/kpis`, payload);
  },
  updateKpi(id: number, payload: { targetLeads: number; targetRevenue: number; deadline?: string }) {
    return request.put<any, any>(`${BASE_URL}/kpis/${id}`, payload);
  }
};