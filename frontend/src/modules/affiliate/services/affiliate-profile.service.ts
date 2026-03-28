import request from '@/shared/services/request';
import type { ApiResponse } from './affiliate.service'; // Giả định bạn có interface chung này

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
  kycStatus?: string; // Dùng để đọc trạng thái trả về
}

class AffiliateProfileService {
  // Bỏ hẳn /api/v1
  getMyProfile() {
    return request.get<any, ApiResponse<KycUpdateRequest>>('/affiliates/me/profile');
  }

  updateKyc(data: KycUpdateRequest) {
    return request.put<any, ApiResponse<any>>('/affiliates/me/kyc', data);
  }

  // Upload File dùng chung
  uploadFile(file: File, folder: string = 'goalin_kyc') {
    const formData = new FormData();
    formData.append('file', file);
    
    return request.post<any, ApiResponse<string>>(`/files/upload`, formData, {
      params: { folder }, // Dùng params để URL tự nối dạng ?folder=goalin_kyc
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  }
}

export default new AffiliateProfileService();