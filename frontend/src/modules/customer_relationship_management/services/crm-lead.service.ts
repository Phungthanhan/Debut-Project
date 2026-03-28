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
  }
};