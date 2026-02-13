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
    loading: false,
    detail: null as FeedbackDetail | null,
  }),

  actions: {
    async fetchByClass(classId: number) {
      this.loading = true;
      try {
        const res: any = await FeedbackResultService.getByClass(classId);
        this.results = res.result || [];
      } catch (error) {
        this.results = [];
      } finally {
        this.loading = false;
      }
    },

    async fetchByInstructor(instructorId: number) {
      this.loading = true;
      try {
        const res: any =
          await FeedbackResultService.getByInstructor(instructorId);
        this.results = res.result || [];
      } catch (error) {
        this.results = [];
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
  },
});
