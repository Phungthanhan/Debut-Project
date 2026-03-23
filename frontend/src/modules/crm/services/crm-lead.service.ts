// frontend/src/modules/crm/services/crm-lead.service.ts
import request from '@/shared/services/request';

const BASE_URL = '/crm/leads';

export const crmLeadService = {
  // 1. Tạo Lead nhanh
  async quickCapture(payload: any): Promise<any> {
    const res: any = await request.post(`${BASE_URL}/quick-capture`, payload);
    return res.result || res.data;
  },
  
  // 2. Lấy danh sách nhân viên Sale
  async getSalesStaffList() {
    // ĐÃ SỬA: Dùng request thay vì axios
    const res: any = await request.get(`${BASE_URL}/sales-staff`);
    return res;
  },

  // 3. API Admin gán Lead thủ công
  async assignLeadManually(leadId: number, payload: { saleId: number }) {
    // ĐÃ SỬA: Dùng request thay vì axios
    const res: any = await request.put(`${BASE_URL}/${leadId}/assign`, payload);
    return res;
  },

  // 4. Lấy danh sách toàn bộ Lead
  async getAllLeads() {
    // Dùng request chuẩn
    const res: any = await request.get(BASE_URL);
    return res;
  }
};