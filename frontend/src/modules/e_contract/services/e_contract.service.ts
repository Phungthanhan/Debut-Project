import request from '@/shared/services/request';
import type { BulkAssignPayload, SignContractPayload } from '../types/e_contract.type';

export const EContractService = {
  // ================= ADMIN =================
  createTemplate(formData: FormData) {
    return request.post('/admin/e-contracts/templates', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      transformRequest: [(data, headers) => { 
        delete headers['Content-Type']; 
        return data; 
      }]
    });
  },

  bulkAssign(payload: BulkAssignPayload) {
    return request.post('/admin/e-contracts/assign/bulk', payload);
  },

  // ĐÃ FIX LỖI 405 Ở ĐÂY (Đổi thành /more-templates)
  getTemplates() {
    return request.get('/admin/e-contracts/more-templates');
  },

  getContractList() {
    return request.get('/admin/e-contracts/list');
  },

  // ================= USER =================
  getPendingContracts() {
    return request.get('/e-contracts/pending');
  },

  signContract(payload: SignContractPayload) {
    return request.post('/e-contracts/sign', payload);
  },

  // Dùng Native Fetch để stream PDF (Né Axios interceptor)
  async streamPdf(templateCode: string): Promise<Blob> {
    const token = localStorage.getItem('token') || localStorage.getItem('accessToken');
    const baseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
    
    const response = await fetch(`${baseUrl}/api/v1/e-contracts/templates/${templateCode}/stream`, {
      method: 'GET',
      headers: { Authorization: `Bearer ${token}` }
    });

    if (!response.ok) {
      throw new Error(`Lỗi HTTP: ${response.status}`);
    }
    return await response.blob();
  }
};