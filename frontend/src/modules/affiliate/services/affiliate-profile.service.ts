import request from '@/shared/services/request';
import type { ApiResponse } from './affiliate.service';

export interface KycUpdateRequest {
  fullName: string;
  phone: string;
  idCardNumber: string;
  taxCode: string;
  bankName: string;
  bankAccountNumber: string;
  bankAccountName: string;
  bankBranch: string;
  idCardFrontUrl: string;
  idCardBackUrl: string;
  kycStatus?: string; 
}

class AffiliateProfileService {
  getMyProfile() {
    return request.get<any, ApiResponse<KycUpdateRequest>>('/affiliates/me/profile');
  }

  updateKyc(data: KycUpdateRequest) {
    return request.put<any, ApiResponse<any>>('/affiliates/me/kyc', data);
  }

  // 🛠️ ĐÃ SỬA: Bổ sung logic xử lý URL trả về từ Cloudinary
  async uploadFile(file: File, folder: string = 'goalin/affiliate_kyc'): Promise<string> {
    const formData = new FormData();
    formData.append('file', file);
    formData.append('folder', folder); 

    try {
      const res: any = await request.post('/files/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      });

      let cloudUrl = "";
      
      if (typeof res === 'string') {
        cloudUrl = res;
      } else if (res?.result) {
        cloudUrl = res.result;
      } else if (res?.data?.result) {
        cloudUrl = res.data.result;
      } else if (res?.url) {
        cloudUrl = res.url;
      } else if (res?.data?.url) {
        cloudUrl = res.data.url;
      } else if (typeof res?.data === 'string') {
        cloudUrl = res.data;
      } else if (res?.message && res.message.startsWith("http")) {
        cloudUrl = res.message;
      } else if (res?.data?.message && res.data.message.startsWith("http")) {
        cloudUrl = res.data.message;
      }

      if (!cloudUrl || !cloudUrl.startsWith("http")) {
          console.error("Lỗi trích xuất URL Affiliate KYC:", res);
          throw new Error("Không nhận được đường dẫn ảnh từ máy chủ");
      }

      return cloudUrl;
    } catch (error) {
      console.error("Lỗi upload ảnh KYC:", error);
      throw error;
    }
  }
}

export default new AffiliateProfileService();