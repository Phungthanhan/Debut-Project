import request from '@/shared/services/request';

const BASE_URL = '/crm/leads';

export const crmLeadService = {
  searchLeads(params: any) {
    return request.get<any, any>(BASE_URL, { params });
  },

  createLead(payload: any) {
    return request.post<any, number>(BASE_URL, payload);
  },

  getPoolSummaries() {
    return request.get<any, any>(`${BASE_URL}/pool/summaries`);
  },

  // 🌟 API 1: Chỉ gửi file lên để Backend phân tích (Không lưu DB)
  analyzeImport(file: File) {
    const formData = new FormData();
    formData.append('file', file);

    return request.post<any, any>(`${BASE_URL}/pool/import/analyze`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  },

  // 🌟 API 2: Gửi quyết định của Admin (Bỏ qua/Đè) xuống để lưu chính thức
  confirmImport(payload: any) {
    return request.post<any, any>(`${BASE_URL}/pool/import/confirm`, payload);
  },

  // ==========================================
  // 🌟 THÊM 2 API CHO TÍNH NĂNG XUẤT EXCEL OTP
  // ==========================================
  requestLostLeadsOtp() {
    return request.post<any, any>('/crm/manager/lost-leads/export/request-otp');
  },

  downloadLostLeads(params: { startDate: string, endDate: string, otp: string }) {
    return request.get<any, any>('/crm/manager/lost-leads/export/download', { params });
  },

  moveLeadsToPipeline(pipelineId: number, payload: { leadIds: number[] }) {
    return request.post<any, void>(`/crm/leads/pool/move-pipeline`, payload, { 
      params: { newPipelineId: pipelineId } 
    });
  },
  // 🌟 THÊM API NÀY ĐỂ LẤY THỐNG KÊ BIỂU ĐỒ
  getLostReasonStats(params: { startDate: string, endDate: string }) {
    return request.get<any, any>('/crm/manager/lost-leads/stats', { params });
  },
  downloadWonLeads(params: { startDate: string, endDate: string, otp: string }) {
    return request.get<any, any>('/crm/manager/won-leads/export/download', { params });
  },
  distributeAuto(pipelineId: number) {
    return request.post<any, string>(`${BASE_URL}/pool/distribute-auto`, { pipelineId });
  },
  addTagToLead(leadId: number, tagId: number) {
    return request.post<any, void>(`${BASE_URL}/${leadId}/tags`, { tagId });
  },
  removeTagFromLead(leadId: number, tagId: number) {
    return request.delete<any, void>(`${BASE_URL}/${leadId}/tags/${tagId}`);
  },
  // 🌟 [MỚI] API Tạo Lead nhanh từ màn hình giảng viên
  quickCaptureLead(data: any) {
    return request.post<any, any>('/crm/leads/quick-capture', data);
  },

  // 🌟 [MỚI] API Lấy danh sách nhãn (Tag) phục vụ Drawer
  getTags() {
    return request.get<any, any>('/crm/tags');
  },
  downloadImportTemplate() {
    return request.get('/crm/leads/import/template', { responseType: 'blob' });
  },

  exportLeadsToExcel(params: any) {
    return request.get('/crm/leads/export', { params, responseType: 'blob' });
  },
  // Gọi API Chia số thủ công
  distributeManual(payload: { leadIds: number[]; distribution: Record<number, number> }) {
    return request.post<any, void>('/crm/leads/pool/distribute-manual', payload);
  },
  getCurrentSaleKpi() {
    return request.get<any, any>('/crm/leads/kpi/current');
  },

  // 🌟 [MỚI] TÍNH NĂNG KANBAN: Chuyển bước hàng loạt
  bulkUpdateStage(payload: { leadIds: number[], targetStageId: number }) {
    return request.patch<any, number>('/crm/leads/bulk/stage', payload);
  },
};