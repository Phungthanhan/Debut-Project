import request from '@/shared/services/request';

export const crmSaleService = {
  // Lấy danh sách nhân viên Sale
  getSalesStaffList() {
    return request.get('/crm/sales-staff');
  },

  // Cập nhật trạng thái tự động nhận khách
  toggleAutoAssign(userId: number, status: boolean) {
    return request.put(`/crm/sales-staff/${userId}/toggle-assign?status=${status}`);
  },
  // 🌟 3. THÊM HÀM NÀY ĐỂ FIX LỖI (Lấy Báo cáo năng suất cá nhân)
// Sửa tham số thành (userId, date) để khớp với API Backend và nơi gọi
getSalePerformance(userId: number, date: string) {
  return request.get(`/crm/reports/daily-performance?user_id=${userId}&date=${date}`);
}
};