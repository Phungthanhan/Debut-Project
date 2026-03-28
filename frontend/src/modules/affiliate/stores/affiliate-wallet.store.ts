import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import AffiliateWalletService, { type WalletTransactionResponse, type WithdrawRequestPayload } from '../services/affiliate-wallet.service';

export const useAffiliateWalletStore = defineStore('affiliateWalletStore', () => {
  const availableBalance = ref<number>(0);
  const transactions = ref<WalletTransactionResponse[]>([]);
  const loading = ref(false);
  const isSubmitting = ref(false);

  // Lấy số dư ví
  const fetchBalance = async () => {
    loading.value = true;
    try {
      const res = await AffiliateWalletService.getMyBalance();
      // Giả định chuẩn response của ông là res.code === 1000
      if (res.code === 1000 && res.result) {
        availableBalance.value = res.result.availableCredit || 0;
      }
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải thông tin số dư ví');
    } finally {
      loading.value = false;
    }
  };

  // Lấy lịch sử giao dịch
  const fetchTransactions = async () => {
    loading.value = true;
    try {
      const res = await AffiliateWalletService.getTransactionHistory();
      if (res.code === 1000 && res.result) {
        transactions.value = res.result || [];
      }
    } catch (e: any) {
      ElMessage.error('Lỗi khi tải lịch sử giao dịch');
    } finally {
      loading.value = false;
    }
  };

  // Gửi OTP
  const sendOtp = async () => {
    try {
      const res = await AffiliateWalletService.sendOtp();
      if (res.code === 1000) {
        ElMessage.success('Đã gửi mã OTP về Email của bạn!');
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi khi yêu cầu mã OTP');
      return false;
    }
  };

  // Submit Lệnh Rút tiền
  const submitWithdrawal = async (payload: WithdrawRequestPayload) => {
    isSubmitting.value = true;
    try {
      const res = await AffiliateWalletService.requestWithdrawal(payload);
      if (res.code === 1000) {
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi khi tạo lệnh rút tiền');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return {
    availableBalance, transactions, loading, isSubmitting,
    fetchBalance, fetchTransactions, sendOtp, submitWithdrawal
  };
});