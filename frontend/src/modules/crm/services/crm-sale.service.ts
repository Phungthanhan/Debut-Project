import request from '@/shared/services/request';

export const crmSaleService = {
  // Lấy danh sách nhân viên Sale
  getSalesStaffList() {
    return request.get('/crm/sales-staff');
  },

  // Cập nhật trạng thái tự động nhận khách
  toggleAutoAssign(userId: number, status: boolean) {
    return request.put(`/crm/sales-staff/${userId}/toggle-assign?status=${status}`);
  }
};