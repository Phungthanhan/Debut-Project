import request from '@/shared/services/request';

const BASE_URL = '/admin/gamification/badges';

export const adminGamificationService = {
  // Lấy danh sách
  getAllBadges() {
    return request.get<any, any>(BASE_URL);
  },
  // Thêm mới
  createBadge(payload: { name: string; description: string; iconUrl: string }) {
    return request.post<any, any>(BASE_URL, payload);
  },
  // Sửa
  updateBadge(id: number, payload: { name: string; description: string; iconUrl: string }) {
    return request.put<any, any>(`${BASE_URL}/${id}`, payload);
  },
  // Xóa
  deleteBadge(id: number) {
    return request.delete<any, any>(`${BASE_URL}/${id}`);
  },
  // Trao tay
  awardBadge(userId: number, badgeId: number) {
    return request.post<any, any>(`${BASE_URL}/award?userId=${userId}&badgeId=${badgeId}`);
  }
};