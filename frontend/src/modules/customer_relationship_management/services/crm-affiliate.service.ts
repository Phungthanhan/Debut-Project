import request from '@/shared/services/request';

const BASE_URL = '/crm/affiliate/leads';

export const crmAffiliateService = {
  // 1. Yêu cầu gửi mã OTP
  requestOtp(payload: { studentIdentifier: string }) {
    return request.post<any, string>(`${BASE_URL}/request-otp`, payload);
  },

  // 2. Xác nhận OTP và tạo Lead
  verifyAndAddLead(payload: { studentIdentifier: string; otpCode: string; serviceId : number }) {
    return request.post<any, number>(`${BASE_URL}/verify-and-add`, payload);
  }
};