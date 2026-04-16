import request from '@/shared/services/request';

export const crmPublicService = {
  /**
   * Gọi API hủy đăng ký (Gửi kèm leadId và token lấy từ URL)
   */
  unsubscribe(leadId: number, token: string) {
    // Lưu ý: Đảm bảo Backend đã cấu hình không chặn Auth cho path /public/* này
    return request.post<any, any>('/public/unsubscribe/process', { leadId, token });
  },

  /**
   * Gửi lý do hủy đăng ký
   */
  submitReason(leadId: number, token: string, reason: string) {
    return request.post<any, any>('/public/unsubscribe/reason', { leadId, token, reason });
  }
};