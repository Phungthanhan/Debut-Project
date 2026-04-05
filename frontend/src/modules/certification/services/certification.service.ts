import request from '@/modules/auth/utils/request'; // Đảm bảo đúng file request của bạn
import type { CertificateVerifyResponse } from '../models/certification.model';

export const CertificationService = {
  // 1. Lưu cấu hình phôi (Gọi chuẩn vào API mới của CertificateController)
  saveConfig(courseId: number, formData: FormData) {
    return request.post(`/certificates/config/${courseId}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 60000
    });
  },

  // 2. Xác thực public
  verifyPublic(code: string) {
    return request.get<any, { code: number; result: CertificateVerifyResponse; message: string }>(
      `/certificates/public/verify/${code}`
    );
  },

  // 3. Tải PDF
  downloadPdf(code: string) {
    return request.get(`/certificates/download/${code}`, {
      responseType: 'blob' 
    });
  },

  // 4. Lấy danh sách chứng chỉ
  getMyCertificates(userId: number) {
    return request.get<any, { code: number; result: CertificateVerifyResponse[]; message: string }>(
      '/certificates/my-certificates', 
      { params: { userId } }
    );
  },
  getAvailableFonts() {
    return request.get<any, { code: number, result: string[] }>('/certificates/fonts');
  }
};