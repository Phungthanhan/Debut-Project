import { defineStore } from "pinia";
import InteractionService from "../service/interactionService";
import type {
  Program,
  Enrollment,
  PaymentTransaction,
  RefundRequest,
  Feedback,
  SurveySubmitDTO,
  ComplaintRequest,
  RefundRequestDTO,
} from "../service/interactionService";
import { ElMessage } from "element-plus";

export const useInteractionStore = defineStore("interaction", {
  state: () => ({
    // Community State
    programs: [] as Program[],
    selectedProgram: null as any,
    enrollmentStatuses: {} as Record<number, string>, // Cache trạng thái đăng ký { id: status }

    // My Activity State
    myEnrollments: [] as Enrollment[],
    myTransactions: [] as PaymentTransaction[],
    myRefunds: [] as RefundRequest[],
    myFeedbacks: [] as Feedback[],

    // Loading State
    loading: false,
  }),

  actions: {
    // --- 1. COMMUNITY ACTIONS ---
    async fetchPrograms() {
      this.loading = true;
      try {
        const res: any = await InteractionService.getPrograms();
        this.programs = res.result || [];

        // Sau khi lấy list, tự động check status cho từng bài (Lazy check)
        this.programs.forEach((p) => this.checkStatus(p.id));
      } catch (error) {
        console.error(error);
        this.programs = [];
      } finally {
        this.loading = false;
      }
    },

    async fetchProgramDetail(id: number) {
      this.loading = true;
      try {
        const res: any = await InteractionService.getProgramDetail(id);
        this.selectedProgram = res.result;
      } catch (error) {
        ElMessage.error("Không thể tải thông tin chi tiết!");
        this.selectedProgram = null;
      } finally {
        this.loading = false;
      }
    },

    async checkStatus(programId: number) {
      try {
        const res: any =
          await InteractionService.checkEnrollmentStatus(programId);
        // Cập nhật vào state map
        this.enrollmentStatuses[programId] = res.result;
        return res.result; // Trả về để dùng ngay nếu cần
      } catch (e) {
        return null;
      }
    },

    async enrollProgram(programId: number) {
      try {
        // Check lại status lần cuối
        const currentStatus = await this.checkStatus(programId);
        if (
          currentStatus &&
          !["NOT_ENROLLED", "CANCELLED"].includes(currentStatus.toUpperCase())
        ) {
          ElMessage.warning("Bạn đã đăng ký chương trình này rồi!");
          return false;
        }

        await InteractionService.enroll(programId);
        ElMessage.success("Đăng ký thành công!");

        // Update status ngay lập tức (Optimistic update)
        this.enrollmentStatuses[programId] = "REGISTERED";
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Đăng ký thất bại");
        return false;
      }
    },

    async cancelEnrollment(enrollmentId: number) {
      try {
        await InteractionService.cancelEnrollment(enrollmentId);
        ElMessage.success("Đã hủy đăng ký thành công.");
        // Refresh list
        await this.fetchMyEnrollments();
        return true;
      } catch (e: any) {
        ElMessage.error(
          e.response?.data?.message || "Không thể hủy vào lúc này.",
        );
        return false;
      }
    },

    // --- 2. MY ACTIVITY ACTIONS ---
    async fetchMyEnrollments() {
      try {
        const res: any = await InteractionService.getMyEnrollments();
        this.myEnrollments = res.result || [];
      } catch (e) {
        console.error(e);
      }
    },

    async fetchMyTransactions() {
      try {
        const res: any = await InteractionService.getMyTransactions();
        this.myTransactions = res.result || [];
      } catch (e) {
        console.error(e);
      }
    },

    async fetchMyRefunds() {
      try {
        const res: any = await InteractionService.getMyRefunds();
        this.myRefunds = res.result || [];
      } catch (e) {
        console.error(e);
      }
    },

    async fetchMyFeedbacks() {
      try {
        const res: any = await InteractionService.getMyFeedbacks();
        this.myFeedbacks = res.result || [];
      } catch (e) {
        console.error(e);
      }
    },

    // --- 3. INTERACTION / FEEDBACK ACTIONS ---
    async submitSurvey(data: SurveySubmitDTO) {
      try {
        await InteractionService.submitSurvey(data);
        ElMessage.success("Cảm ơn đánh giá của bạn!");
        return true;
      } catch (e: any) {
        ElMessage.error(
          "Lỗi Server: " + (e.response?.data?.message || "Gửi thất bại"),
        );
        throw e; // Ném lỗi để component xử lý loading/close modal
      }
    },

    async getFeedbackQuestions(classId: number) {
      const res: any = await InteractionService.getFeedbackQuestions(classId);
      return res.result || [];
    },

    async getSavedResponse(classId: number) {
      const res: any = await InteractionService.getSavedResponse(classId);
      return res.result;
    },

    // --- 4. COMPLAINT & REFUND CREATION ---
    async createComplaint(data: ComplaintRequest) {
      try {
        await InteractionService.createFeedback(data);
        ElMessage.success("Gửi góp ý thành công!");
        await this.fetchMyFeedbacks(); // Reload list
        return true;
      } catch (e) {
        ElMessage.error("Lỗi khi gửi góp ý.");
        return false;
      }
    },

    async createRefundRequest(data: RefundRequestDTO) {
      try {
        await InteractionService.createRefund(data);
        ElMessage.success("Đã gửi yêu cầu hoàn tiền!");
        await this.fetchMyRefunds(); // Reload list
        return true;
      } catch (e: any) {
        ElMessage.error(
          "Lỗi: " + (e.response?.data?.message || "Gửi thất bại"),
        );
        return false;
      }
    },
  },
});
