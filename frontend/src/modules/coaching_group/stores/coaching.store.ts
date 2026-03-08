import { defineStore } from 'pinia';
import CoachingService, { type CoachingConfigResponse, type MyRequestStatusResponse } from '../services/coaching.service';
import { ElMessage } from 'element-plus';

export const useCoachingStore = defineStore('coaching', {
  state: () => ({
    config: null as CoachingConfigResponse | null,
    loading: false,
    submitting: false,
    paymentLoading: false, // Quản lý loading khi đang lấy link VNPAY
    myRequest: null as MyRequestStatusResponse | null,
  }),

  actions: {
    async fetchConfig() {
      if (this.config) return;
      this.loading = true;
      try {
        const res = await CoachingService.getConfigMetadata();
        if (res.code === 1000) this.config = res.result;
      } catch (error) {
        console.error("Lỗi API:", error);
      } finally {
        this.loading = false;
      }
    },

    async submitRegistration(form: any) {
      this.submitting = true;
      try {
        const res = await CoachingService.submitRequest(form);
        if (res.code === 1000) {
          ElMessage.success(res.result.message);
          return true;
        }
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || 'Đăng ký thất bại.');
        return false;
      } finally {
        this.submitting = false;
      }
    },

    async fetchMyRequest() {
      this.loading = true;
      try {
        const res = await CoachingService.getMyRequestStatus();
        if (res.code === 1000) this.myRequest = res.result;
      } catch (error) {
        console.error(error);
      } finally {
        this.loading = false;
      }
    },

    // 🔥 ĐÂY LÀ HÀM SẾP ĐANG THIẾU
    async getDepositUrl(requestId: number) {
      this.paymentLoading = true;
      try {
        // Gọi Service để lấy URL từ Backend
        const paymentUrl = await CoachingService.getDepositPaymentUrl(requestId);
        return paymentUrl; 
      } catch (error) {
        console.error("Lỗi tạo thanh toán:", error);
        ElMessage.error("Không thể khởi tạo thanh toán.");
        return null;
      } finally {
        this.paymentLoading = false;
      }
    },

    async cancelMyRequest(requestId: number, reason: string) {
      try {
        const res = await CoachingService.cancelRequest(requestId, reason);
        if (res.code === 1000) {
          ElMessage.success('Đã hủy yêu cầu thành công');
          await this.fetchMyRequest();
          return true;
        }
      } catch (error) {
        ElMessage.error('Hủy thất bại');
        return false;
      }
    },
    // 🔥 [MỚI] Hàm lấy link thanh toán nốt (Finalize)
    async getFinalizeUrl(requestId: number) {
      this.paymentLoading = true;
      try {
        // Gọi Service (đã định nghĩa ở bước trước)
        const paymentUrl = await CoachingService.getFinalizePaymentUrl(requestId);
        return paymentUrl;
      } catch (error) {
        console.error("Lỗi tạo thanh toán Finalize:", error);
        ElMessage.error("Không thể khởi tạo thanh toán.");
        return null;
      } finally {
        this.paymentLoading = false;
      }
    }
  }
});