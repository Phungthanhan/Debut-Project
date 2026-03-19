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
  type SuggestedPathway // Đã sửa tên import cho khớp với Service của bạn
} from '../services/coaching_group.service';

export const useCoachingGroupStore = defineStore('coachingGroupStore', {
  
  // ==========================
  // STATE
  // ==========================
  state: () => ({
    // Loading states
    loading: false,
    loadingSuggested: false,
    processingDeposit: false,

    // Data Học sinh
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

    // Data Giảng viên
    myAvailabilities: [] as InstructorAvailabilityDto[],
    loadingAvailability: false,
    savingAvailability: false,
    isAvailabilityLoaded: false,
    suggestedPathways: [] as SuggestedPathway[],
isPathwaysLoaded: false,
  }),

  // ==========================
  // ACTIONS
  // ==========================
  actions: {
    
    // 1. Lưu Định hướng (Target Type)
    async submitTargetType(payload: TargetTypeRequest) {
      this.loading = true;
      try {
        const res = await CoachingGroupService.selectTargetType(payload);
        if (res.code === 1000) {
          ElMessage.success('Đã lưu định hướng thành công!');
          this.isBlueprintsLoaded = false; // Reset cache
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
      this.suggestedPathways = res.result || [];
      this.isPathwaysLoaded = true;
    }
  } catch (error) {
    ElMessage.error('Không thể tải lộ trình gợi ý lúc này.');
  } finally {
    this.loadingSuggested = false;
  }
},

    // 3. Xử lý đóng cọc 30%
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

    // 4. Lấy trạng thái hành trình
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

    // 5. Lấy số dư ví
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

    // 6. Thanh toán nốt 70%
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

    // 7. Lấy lịch sử giao dịch ví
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

    // 8. Rút tiền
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

    // 9. Xem trước hoàn tiền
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

    // 10. Xác nhận hủy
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

    // ==========================================
    // ACTIONS DÀNH CHO GIẢNG VIÊN (COACH)
    // ==========================================

    // 11. Lấy lịch rảnh hiện tại của Coach
    // Truyền startDate và endDate (VD: '2026-03-16', '2026-03-22') hoặc rỗng để lấy toàn bộ tương lai
    async fetchMyAvailabilities(force = false, startDate = '', endDate = '') {
      if (this.isAvailabilityLoaded && !force) return;

      this.loadingAvailability = true;
      try {
        // Gọi API với query params startDate, endDate như bạn đã định nghĩa trong service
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

    // 12. Lưu lịch rảnh mới
    async saveAvailabilities(slots: InstructorAvailabilityDto[]) {
      this.savingAvailability = true;
      try {
        // Do backend nhận @RequestBody RegisterAvailabilityRequest { slots: [...] }
        // nên ta gọi qua service (lưu ý service hiện tại đang truyền data trực tiếp,
        // nếu service của bạn đang là: saveAvailabilities(data: InstructorAvailabilityDto[]) 
        // thì ta bọc object { slots: data } để gửi xuống API)
        const payload = { slots: slots };
        
        // *Ghi chú: Nếu hàm service của bạn nhận `data` và gọi thẳng Axios, 
        // hãy đảm bảo bạn truyền payload là { slots: slots } như dưới đây.
        // Tôi ép kiểu 'any' tạm ở đây để bypass Type checking nếu Interface chưa update kịp
        const res = await CoachingGroupService.saveAvailabilities(payload as any);
        
        if (res.code === 1000 || res.code === 200) {
          ElMessage.success('Đã cập nhật lịch rảnh thành công!');
          this.myAvailabilities = slots; // Cập nhật lại UI tạm
          return true;
        }
        return false;
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu lịch rảnh.');
        return false;
      } finally {
        this.savingAvailability = false;
      }
    }
  },

  // ==========================
  // GETTERS
  // ==========================
  getters: {
    // Getter để tìm nhanh 1 Blueprint từ danh sách đã cache
    getPathwayById: (state) => {
  // Nhớ là Backend trả blueprintId nhưng chứa ID của Pathway
  return (id: number) => state.suggestedPathways.find(p => p.blueprintId === id); 
}
  }
});