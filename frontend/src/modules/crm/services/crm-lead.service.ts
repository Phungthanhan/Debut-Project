import request from '@/shared/services/request';

const BASE_URL = '/crm/leads';

export const crmLeadService = {
  async quickCapture(payload: any): Promise<any> {
    const res: any = await request.post(`${BASE_URL}/quick-capture`, payload);
    return res.result || res.data;
  },
  
  async getSalesStaffList() {
    const res: any = await request.get(`${BASE_URL}/sales-staff`);
    return res;
  },

  async assignLeadManually(leadId: number, payload: { saleId: number }) {
    const res: any = await request.put(`${BASE_URL}/${leadId}/assign`, payload);
    return res;
  },

  async getAllLeads() {
    const res: any = await request.get(BASE_URL);
    return res;
  }
};