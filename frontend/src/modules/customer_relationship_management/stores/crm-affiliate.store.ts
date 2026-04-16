import { defineStore } from 'pinia';
import { ref } from 'vue';
import { crmAffiliateService } from '../services/crm-affiliate.service';
import { useAppStore } from '@/stores/app.store';

export const useCrmAffiliateStore = defineStore('crmAffiliate', () => {
  const appStore = useAppStore();
  
  const isLoading = ref(false);
  const isOtpSent = ref(false); // Trạng thái chuyển sang bước nhập mã
  const isSuccess = ref(false); // Trạng thái đã thêm thành công
  
  const requestOtp = async (identifier: string) => {
    isLoading.value = true;
    try {
      await crmAffiliateService.requestOtp({ studentIdentifier: identifier });
      appStore.notifySuccess('Đã gửi mã xác nhận (OTP) đến học sinh!');
      isOtpSent.value = true;
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi hệ thống. Không thể gửi OTP.');
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const verifyAndAdd = async (identifier: string, otpCode: string, serviceId: number) => {
    isLoading.value = true;
    try {
      // 🌟 Truyền đủ bộ 3: Ai - Mã gì - Mua cái gì
      await crmAffiliateService.verifyAndAddLead({ 
        studentIdentifier: identifier, 
        otpCode,
        serviceId 
      });
      appStore.notifySuccess('Thêm khách hàng thành công!');
      isSuccess.value = true;
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Mã OTP không chính xác');
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const resetFlow = () => {
    isOtpSent.value = false;
    isSuccess.value = false;
  };

  return {
    isLoading,
    isOtpSent,
    isSuccess,
    requestOtp,
    verifyAndAdd,
    resetFlow
  };
});