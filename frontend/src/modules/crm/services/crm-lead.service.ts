import request from '@/shared/services/request';
const BASE_URL = '/crm/leads';

export const crmLeadService = {
  async quickCapture(payload: any): Promise<any> {
    const res: any = await request.post(`${BASE_URL}/quick-capture`, payload);
    return res.result || res.data;
  }
};