import { defineStore } from "pinia";
import {
  FeedbackResultService,
  type FeedbackResult,
  type FeedbackDetail,
} from "../services/feedback-result.service";
import { ElMessage } from "element-plus";

export const useFeedbackResultStore = defineStore("feedbackResult", {
  state: () => ({
    results: [] as FeedbackResult[],
    total: 0, // 🌟 THÊM TOTAL CHO PHÂN TRANG
    loading: false,
    detail: null as FeedbackDetail | null,
    dashboardStats: null as any,
    // 🌟 THÊM BỘ LỌC CHO KẾT QUẢ ĐÁNH GIÁ
    filters: {
      searchStudent: "",
      sortDir: "desc"
    }
  }),

  actions: {
    async fetchByClass(classId: number, page: number = 1, size: number = 10) {
      this.loading = true;
      try {
        const params: Record<string, any> = { page, size, sortDir: this.filters.sortDir };
        if (this.filters.searchStudent?.trim()) {
            params.searchStudent = this.filters.searchStudent.trim();
        }

        const res: any = await FeedbackResultService.getByClass(classId, params);
        
        // 🌟 ĐÃ SỬA: Xử lý linh hoạt cả 2 trường hợp List và Page
        if (res && res.result) {
            if (Array.isArray(res.result.content)) {
                // Trường hợp API trả về Page
                this.results = res.result.content;
                this.total = res.result.page ? res.result.page.totalElements : (res.result.totalElements || 0);
            } else if (Array.isArray(res.result)) {
                // Trường hợp API trả về List phẳng
                this.results = res.result;
                this.total = res.result.length;
            } else {
                this.results = [];
                this.total = 0;
            }
        } else {
            this.results = [];
            this.total = 0;
        }
      } catch (error) {
        this.results = [];
        ElMessage.error("Không tải được danh sách đánh giá của lớp"); 
      } finally {
        this.loading = false;
      }
    },

    async fetchByInstructor(instructorId: number, page: number = 1, size: number = 10) {
      this.loading = true;
      try {
        const params: Record<string, any> = { page, size, sortDir: this.filters.sortDir };
        if (this.filters.searchStudent?.trim()) {
            params.searchStudent = this.filters.searchStudent.trim();
        }

        const res: any = await FeedbackResultService.getByInstructor(instructorId, params);
        console.log("👉 KIỂM TRA DỮ LIỆU BACKEND TRẢ VỀ:", res.result);
        // 🌟 ĐÃ SỬA: Xử lý linh hoạt cả 2 trường hợp List và Page
        if (res && res.result) {
            if (Array.isArray(res.result.content)) {
                this.results = res.result.content;
                this.total = res.result.page ? res.result.page.totalElements : (res.result.totalElements || 0);
            } else if (Array.isArray(res.result)) {
                this.results = res.result;
                this.total = res.result.length;
            } else {
                this.results = [];
                this.total = 0;
            }
        } else {
            this.results = [];
            this.total = 0;
        }
      } catch (error) {
        this.results = [];
        ElMessage.error("Không tải được danh sách đánh giá của Mentor"); 
      } finally {
        this.loading = false;
      }
    },
    async fetchDetail(id: number) {
      this.loading = true;
      try {
        const res: any = await FeedbackResultService.getDetail(id);
        this.detail = res.result;
      } catch (e) {
        ElMessage.error("Không tải được chi tiết bài làm");
        this.detail = null;
      } finally {
        this.loading = false;
      }
    },
    async fetchDashboardStats() {
      this.loading = true;
      try {
        const res: any = await FeedbackResultService.getDashboardStats();
        this.dashboardStats = res.result;
      } catch (error) {
        this.dashboardStats = null;
        ElMessage.error("Không tải được dữ liệu thống kê");
      } finally {
        this.loading = false;
      }
    }
  },
});