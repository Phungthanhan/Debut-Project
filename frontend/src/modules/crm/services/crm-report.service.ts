import request from '@/shared/services/request';

const BASE_URL = '/crm/reports';

export const crmReportService = {
  async getInstructorConversion() {
    const res: any = await request.get(`${BASE_URL}/instructor-conversion`);
    return res.result || res.data;
  },

  async getSalePerformance() {
    const res: any = await request.get(`${BASE_URL}/sale-performance`);
    return res.result || res.data;
  },

  async getTagRoi() {
    const res: any = await request.get(`${BASE_URL}/tag-roi`);
    return res.result || res.data;
  }
};