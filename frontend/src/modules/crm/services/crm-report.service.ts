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
  },

  // 🔥 THÊM MỚI: API Lấy báo cáo tổng quan của Đội
  async getTeamDailySummary(date: string) {
    const res: any = await request.get(`${BASE_URL}/team-daily-summary`, { params: { date } });
    return res.result || res.data;
  },

  // 🔥 THÊM MỚI: API Lấy báo cáo chi tiết 1 nhân viên
  async getStaffDailyPerformance(userId: number, date: string) {
    const res: any = await request.get(`${BASE_URL}/daily-performance`, { params: { user_id: userId, date } });
    return res.result || res.data;
  }
};