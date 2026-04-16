import { defineStore } from 'pinia';
import { ElMessage } from 'element-plus';
import CoachingGroupService, { 
  type TargetTypeRequest,
  type JourneyStatusResponse,
  type DepositRequest,
  type WalletTransactionResponse,
  type WithdrawRequest,
  type CancelPreviewResponse,
  type InstructorAvailabilityDto,
  type SuggestedPathwayDto 
} from '../services/coaching_group.service';
import { fa } from 'element-plus/es/locale/index.mjs';

export const useCoachingGroupStore = defineStore('coachingGroupStore', {
  
  // ==========================
  // STATE
  // ==========================
  state: () => ({
    loading: false,
    loadingSuggested: false,
    processingDeposit: false,

    isBlueprintsLoaded: false,
    journeyStatus: null as JourneyStatusResponse | null,
    walletBalance: 0,
    processingFinalPayment: false,
    transactions: [] as WalletTransactionResponse[],
    loadingTransactions: false,
    withdrawing: false,
    refundPreview: null as CancelPreviewResponse | null,
    loadingPreview: false,
    cancelingClass: false,

    myAvailabilities: [] as InstructorAvailabilityDto[],
    loadingAvailability: false,
    savingAvailability: false,
    isAvailabilityLoaded: false,
    
    suggestedPathways: [] as SuggestedPathwayDto[],
    isPathwaysLoaded: false,
  }),

  // ==========================
  // ACTIONS
  // ==========================
  actions: {
    
    async submitTargetType(payload: TargetTypeRequest) {
      this.loading = true;
      try {
        const res = await CoachingGroupService.selectTargetType(payload);
        if (res.code === 1000) {
          ElMessage.success('Đã lưu định hướng thành công!');
          this.isBlueprintsLoaded = false; 
          return true;
        }
        return false;
      } catch (error: any) {
        console.error(error);
        ElMessage.error(error.response?.data?.message || 'Có lỗi xảy ra khi lưu định hướng.');
        return false;
      } finally {
        this.loading = false;
      }
    },

    async fetchSuggestedPathways(force = false) {
      if (this.isPathwaysLoaded && !force) return;
      this.loadingSuggested = true;
      try {
        const res = await CoachingGroupService.getSuggestedPathways();
        if (res.code === 1000) {
          // 🔥 ĐÃ FIX LỖI TYPO Ở ĐÂY (trước đó bác ghi là this.SuggestedPathwayDto)
          this.suggestedPathways = res.result || [];
          this.isPathwaysLoaded = true;
        }
      } catch (error) {
        ElMessage.error('Không thể tải lộ trình gợi ý lúc này.');
      } finally {
        this.loadingSuggested = false;
      }
    },

    async processDeposit(pathwayId: number, payload: DepositRequest) {
      this.processingDeposit = true;
      try {
        const res = await CoachingGroupService.submitDeposit(pathwayId, payload);
        if (res.code === 1000 || res.code === 200) {
          return res.result; 
        }
        return null;
      } catch (error: any) {
        console.error(error);
        ElMessage.error(error.response?.data?.message || 'Thanh toán cọc thất bại.');
        return null;
      } finally {
        this.processingDeposit = false;
      }
    },

    async fetchJourneyStatus() {
      this.loading = true;
      try {
        const res = await CoachingGroupService.getJourneyStatus();
        if (res.code === 1000 || res.code === 200) {
          this.journeyStatus = res.result;
        }
      } catch (error) {
        console.error('Lỗi tải trạng thái:', error);
      } finally {
        this.loading = false;
      }
    },

    async fetchWalletBalance() {
      try {
        const res = await CoachingGroupService.getWalletBalance();
        if (res.code === 1000 || res.code === 200) {
          this.walletBalance = res.result.availableCredit || (res.result as any).available_credit || 0;
        }
      } catch (error) {
        console.error('Lỗi tải số dư ví:', error);
      }
    },

    async processFinalPayment(matchedClassId: number, useCredit: boolean) {
      this.processingFinalPayment = true;
      try {
        const res = await CoachingGroupService.submitFinalPayment(matchedClassId, { useCredit });
        if (res.code === 1000 || res.code === 200) {
          return res.result; 
        }
        return null;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Thanh toán thất bại.');
        return null;
      } finally {
        this.processingFinalPayment = false;
      }
    },

    async fetchTransactions() {
      this.loadingTransactions = true;
      try {
        const res = await CoachingGroupService.getWalletTransactions();
        if (res.code === 1000 || res.code === 200) {
          this.transactions = res.result || [];
        }
      } catch (error) {
        console.error('Lỗi tải lịch sử giao dịch:', error);
      } finally {
        this.loadingTransactions = false;
      }
    },

    async requestWithdrawal(payload: WithdrawRequest) {
      this.withdrawing = true;
      try {
        const res = await CoachingGroupService.requestWithdrawal(payload);
        if (res.code === 1000 || res.code === 200) {
          ElMessage.success('Đã gửi yêu cầu rút tiền thành công. Vui lòng chờ kế toán duyệt!');
          await this.fetchWalletBalance();
          await this.fetchTransactions();
          return true;
        }
        return false;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Không thể gửi yêu cầu rút tiền.');
        return false;
      } finally {
        this.withdrawing = false;
      }
    },

    async fetchRefundPreview(classId: number) {
      this.loadingPreview = true;
      try {
        const res = await CoachingGroupService.previewCancelRefund(classId);
        if (res.code === 1000 || res.code === 200) {
          this.refundPreview = res.result;
        }
      } catch (error: any) {
        console.error('Lỗi tải preview hoàn tiền:', error);
        ElMessage.error(error.response?.data?.message || 'Không thể lấy thông tin hoàn tiền.');
      } finally {
        this.loadingPreview = false;
      }
    },

    async confirmCancelAndRefund(classId: number) {
      this.cancelingClass = true;
      try {
        const res = await CoachingGroupService.submitCancelRefund(classId);
        if (res.code === 1000 || res.code === 200) {
          ElMessage.success('Đã hủy lớp thành công. Tiền hoàn đã được chuyển vào Ví tín dụng.');
          return true;
        }
        return false;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Lỗi khi hủy lớp.');
        return false;
      } finally {
        this.cancelingClass = false;
      }
    },

    async fetchMyAvailabilities(force = false, startDate = '', endDate = '') {
      if (this.isAvailabilityLoaded && !force) return;

      this.loadingAvailability = true;
      try {
        const res = await CoachingGroupService.getAvailabilitiesByDateRange(startDate, endDate);
        if (res.code === 1000 || res.code === 200) {
          this.myAvailabilities = res.result || [];
          this.isAvailabilityLoaded = true;
        }
      } catch (error) {
        console.error('Lỗi tải lịch rảnh:', error);
        ElMessage.error('Không thể tải lịch làm việc lúc này.');
      } finally {
        this.loadingAvailability = false;
      }
    },

    async saveAvailabilities(slots: InstructorAvailabilityDto[]) {
      this.savingAvailability = true;
      try {
        const payload = { slots: slots };
        const res = await CoachingGroupService.saveAvailabilities(payload as any);
        
        if (res.code === 1000 || res.code === 200) {
          ElMessage.success('Đã cập nhật lịch rảnh thành công!');
          this.myAvailabilities = slots; 
          return true;
        }
        return false;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu lịch rảnh.');
        return false;
      } finally {
        this.savingAvailability = false;
      }
    },
    // 🔥 BỔ SUNG: Action xử lý gửi OTP
    async sendWithdrawalOtp() {
      // Có thể thêm loading state nếu bác muốn: this.sendingOtp = true;
      try {
        const res = await CoachingGroupService.sendWithdrawalOtp();
        if (res.code === 1000 || res.code === 200) {
          return true;
        }
        return false;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Không thể gửi mã OTP lúc này.');
        return false;
      }
    },
  },

  // ==========================
  // GETTERS
  // ==========================
  getters: {
    // 🔥 ĐÃ FIX LOGIC: Tìm theo id HOẶC blueprintId để an toàn 100%
    getPathwayById: (state) => {
      return (id: number) => state.suggestedPathways.find(p => p.id === id || p.blueprintId === id); 
    }
  }
});