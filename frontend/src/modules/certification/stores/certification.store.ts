import { defineStore } from 'pinia';
import { ref } from 'vue';
import { CertificationService } from '../services/certification.service';
import type { CertificateVerifyResponse } from '../models/certification.model';

export const useCertificationStore = defineStore('certification', () => {
  const isVerifying = ref(false);
  const verifyResult = ref<CertificateVerifyResponse | null>(null);

  const verifyCertificate = async (code: string) => {
    if (!code) return;
    
    // Reset state trước khi gọi API mới
    isVerifying.value = true;
    verifyResult.value = null;
    
    try {
      const res = await CertificationService.verifyPublic(code);
      // Xử lý theo chuẩn ApiResponse linh hoạt (bắt cả Axios Response hoặc Object trực tiếp)
      const data = (res as any).data || res; 
      
      if (data.code === 1000 && data.result) {
        // 🔥 ĐIỂM QUAN TRỌNG NHẤT: Ép kiểu và map đúng biến isValid
        verifyResult.value = {
          ...data.result,
          isValid: data.result.valid ?? data.result.isValid
        };
      } else {
        // Trường hợp API trả về code khác 1000 (Ví dụ: Mã đã bị thu hồi)
        verifyResult.value = { 
          isValid: false, 
          message: data.message || 'Mã chứng chỉ không hợp lệ hoặc đã bị thu hồi.' 
        };
      }
    } catch (error: any) {
      // Bắt lỗi 500 hoặc rớt mạng
      verifyResult.value = { 
        isValid: false, 
        message: error.response?.data?.message || 'Không thể kết nối đến máy chủ xác thực.' 
      };
    } finally {
      // Đóng loading
      isVerifying.value = false;
    }
  };

  return { isVerifying, verifyResult, verifyCertificate };
});