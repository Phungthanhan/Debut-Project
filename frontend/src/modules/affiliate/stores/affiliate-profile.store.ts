import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AffiliateProfileService, { type KycUpdateRequest } from '../services/affiliate-profile.service';

export const useAffiliateProfileStore = defineStore('affiliateProfileStore', () => {
  // State
  const profile = ref<KycUpdateRequest | null>(null);
  const kycStatus = ref<string>('PENDING');
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  // Actions
  const fetchProfile = async () => {
    isLoading.value = true;
    try {
      const res = await AffiliateProfileService.getMyProfile();
      // Giả định res.code === 1000 là success theo format dự án của bạn
      if (res.code === 1000 && res.result) {
        profile.value = res.result;
        kycStatus.value = res.result.kycStatus || 'PENDING';
      }
    } catch (e) {
      console.error('Lỗi khi tải hồ sơ cá nhân:', e);
      ElMessage.error('Không thể tải dữ liệu hồ sơ');
    } finally {
      isLoading.value = false;
    }
  };

  const submitKyc = async (data: KycUpdateRequest) => {
    isSubmitting.value = true;
    try {
      const res = await AffiliateProfileService.updateKyc(data);
      if (res.code === 1000) {
        ElMessage.success('Đã gửi hồ sơ thành công! Đang chờ Kế toán duyệt.');
        kycStatus.value = 'SUBMITTED';
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi khi gửi hồ sơ KYC');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return {
    profile, 
    kycStatus, 
    isLoading, 
    isSubmitting,
    fetchProfile, 
    submitKyc
  };
});