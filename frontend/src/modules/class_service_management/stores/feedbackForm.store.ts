import { defineStore } from "pinia";
import {
  FeedbackService,
  type FeedbackForm,
  type FeedbackQuestion,
} from "../services/feedback.service";
import { ElMessage } from "element-plus";

export const useFeedbackFormStore = defineStore("feedbackForm", {
  state: () => ({
    forms: [] as FeedbackForm[],
    total: 0,
    loading: false,
    currentForm: null as FeedbackForm | null,
    questions: [] as FeedbackQuestion[],
  }),

  getters: {
    instructorQuestion: (state) =>
      state.questions.find((q) => q.content === "Đánh giá giảng viên"),

    customQuestions: (state) =>
      state.questions
        .filter((q) => q.content !== "Đánh giá giảng viên")
        .sort((a, b) => (a.orderIndex || 0) - (b.orderIndex || 0)),
  },

  actions: {
    // --- FORM ACTIONS ---
    async fetchForms(page: number, size: number, filters: any) {
      this.loading = true;
      try {
        const params = { page, size, ...filters };
        const res: any = await FeedbackService.getAll(params);
        if (res && res.result) {
          this.forms = res.result.content || [];
          this.total = res.result.totalElements || 0;
        } else {
          this.forms = [];
          this.total = 0;
        }
      } catch (error) {
        this.forms = [];
      } finally {
        this.loading = false;
      }
    },

    async createForm(data: any) {
      try {
        const res: any = await FeedbackService.create(data);
        ElMessage.success("Tạo form thành công!");
        return res?.result?.id || true;
      } catch (e: any) {
        ElMessage.error(e.message || "Lỗi tạo form");
        return false;
      }
    },

    async updateFormInfo(id: number, data: FeedbackForm) {
      try {
        await FeedbackService.update(id, data);
        ElMessage.success("Lưu thông tin thành công!");
        if (this.currentForm) Object.assign(this.currentForm, data); // Update state local
        return true;
      } catch (e: any) {
        ElMessage.error("Lỗi lưu thông tin");
        return false;
      }
    },

    async toggleFormStatus(row: FeedbackForm, isActive: boolean) {
      try {
        if (isActive) {
          await FeedbackService.publish(row.id!);
          ElMessage.success(`Đã kích hoạt: ${row.code}`);
        } else {
          await FeedbackService.archive(row.id!);
          ElMessage.warning(`Đã lưu trữ: ${row.code}`);
        }
        return true;
      } catch (e) {
        ElMessage.error("Lỗi cập nhật trạng thái");
        return false;
      }
    },

    // --- QUESTION ACTIONS & DETAIL ---

    // Load chi tiết Form và danh sách câu hỏi cùng lúc
    async fetchFormFullDetail(formId: number) {
      this.loading = true;
      try {
        const [detailRes, questionsRes] = await Promise.all([
          FeedbackService.getDetail(formId) as any,
          FeedbackService.getQuestions(formId) as any,
        ]);

        // 1. Set Form Detail
        const detailData = detailRes?.result || detailRes?.data || detailRes;
        this.currentForm = detailData;

        // 2. Set Questions
        let rawList: any[] = [];
        if (questionsRes?.result) {
          rawList = Array.isArray(questionsRes.result)
            ? questionsRes.result
            : questionsRes.result.content || [];
        } else if (questionsRes?.data) {
          rawList = Array.isArray(questionsRes.data) ? questionsRes.data : [];
        } else if (Array.isArray(questionsRes)) {
          rawList = questionsRes;
        }
        this.questions = rawList;
      } catch (e) {
        console.error(e);
      } finally {
        this.loading = false;
      }
    },

    async saveQuestion(formId: number, question: FeedbackQuestion) {
      try {
        if (question.id) {
          await FeedbackService.updateQuestion(formId, question.id, question);
          ElMessage.success("Cập nhật câu hỏi thành công");
        } else {
          await FeedbackService.addQuestion(formId, question);
          ElMessage.success("Thêm câu hỏi thành công");
        }
        // Reload lại list câu hỏi để update UI
        await this.fetchFormFullDetail(formId);
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi lưu câu hỏi");
        return false;
      }
    },

    async deleteQuestion(formId: number, questionId: number) {
      try {
        await FeedbackService.deleteQuestion(formId, questionId);
        ElMessage.success("Đã xóa câu hỏi");
        this.questions = this.questions.filter((q) => q.id !== questionId); // Xóa trên UI luôn
        return true;
      } catch (e) {
        return false;
      }
    },

    // Logic đặc biệt: Bật/Tắt câu hỏi giảng viên
    async toggleInstructorQuestion(formId: number, turnOn: boolean) {
      this.loading = true;
      try {
        if (turnOn) {
          await FeedbackService.addQuestion(formId, {
            content: "Đánh giá giảng viên",
            questionType: "rating",
            orderIndex: 99,
            isRequired: true,
            isActive: true,
            options: null as any,
          });
          ElMessage.success("Đã bật đánh giá giảng viên");
        } else {
          // Tìm câu hỏi giảng viên hiện tại để xóa
          const q = this.questions.find(
            (x) => x.content === "Đánh giá giảng viên",
          );
          if (q && q.id) {
            await FeedbackService.deleteQuestion(formId, q.id);
            ElMessage.warning("Đã tắt đánh giá giảng viên");
          }
        }
        await this.fetchFormFullDetail(formId);
      } catch (e) {
        ElMessage.error("Lỗi cập nhật cấu hình");
      } finally {
        this.loading = false;
      }
    },
  },
});
