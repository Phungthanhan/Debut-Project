import request from '@/shared/services/request';

export const crmSaleService = {
  getSalesStaffList() {
    return request.get('/crm/sales-staff');
  },

  toggleAutoAssign(userId: number, status: boolean) {
    return request.put(`/crm/sales-staff/${userId}/toggle-assign?status=${status}`);
  },

  getSalePerformance(userId: number, date: string) {
    return request.get(`/crm/reports/daily-performance?user_id=${userId}&date=${date}`);
  }
};