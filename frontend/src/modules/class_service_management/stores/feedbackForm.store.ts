import { defineStore } from "pinia";
import {
  FeedbackService,
  type FeedbackForm,
  type FeedbackQuestion,
} from "../services/feedback.service";
import { ElMessageBox, ElMessage } from "element-plus";

// Hàm helper dùng chung để xử lý lỗi Khoá ngoại (đã có người trả lời)
const handleConstraintError = (e: any, defaultMsg: string) => {
  const errorMsg = e.response?.data?.message || e.message || "";
  
  if (errorMsg.includes("constraint") || errorMsg.includes("foreign key") || errorMsg.includes("feedback_answers")) {
    ElMessageBox.alert(
      `Hành động bị từ chối vì <b>đã có học viên nộp bài</b> cho Form này.<br><br>
      💡 <b>Giải pháp:</b> Hãy dùng tính năng <b>Tạo bản sao (Version mới)</b> để tạo Form mới và chỉnh sửa trên Form đó nhằm bảo vệ dữ liệu lịch sử.`,
      "Dữ liệu đã bị khóa",
      { 
        type: 'error', 
        dangerouslyUseHTMLString: true,
        confirmButtonText: 'Đã hiểu'
      }
    );
  } else {
    ElMessage.error(errorMsg || defaultMsg);
  }
};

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
        // 🌟 CHUYỂN ĐỔI sortDir THÀNH CHUẨN MÀ SPRING BOOT HIỂU (sort=createdAt,desc)
        const sortParam = filters.sortDir ? `createdAt,${filters.sortDir}` : `createdAt,desc`;

        const params: Record<string, any> = { 
            page, 
            size, 
            sort: sortParam 
        };

        // Lọc bỏ chuỗi rỗng
        if (filters.search?.trim()) params.search = filters.search.trim();
        if (filters.appliesTo) params.appliesTo = filters.appliesTo;
        if (filters.isActive !== undefined) params.isActive = filters.isActive;

        const res: any = await FeedbackService.getAll(params);
        if (res && res.result) {
          this.forms = res.result.content || [];
          this.total = res.result.totalElements || 0;
        } else {
          this.forms = [];
          this.total = 0;
        }
      } catch (error: any) {
        this.forms = [];
        ElMessage.error(error.response?.data?.message || "Lỗi tải danh sách form");
      } finally {
        this.loading = false;
      }
    },

    async createForm(data: any) {
      try {
        const codeRegex = /^[a-zA-Z0-9_]+$/; 
        if (!codeRegex.test(data.code)) {
            ElMessage.error("Mã Form không được chứa ký tự đặc biệt hay khoảng trắng!");
            return false;
        }
        if (data.name.length > 150) {
            ElMessage.error("Tên Form không được vượt quá 150 ký tự!");
            return false;
        }

        const res: any = await FeedbackService.create(data);
        ElMessage.success("Tạo form thành công!");
        return res?.result?.id || true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi tạo form");
        return false;
      }
    },
    async updateFormInfo(id: number, data: FeedbackForm) {
      try {
        await FeedbackService.update(id, data);
        ElMessage.success("Lưu thông tin thành công!");
        if (this.currentForm) Object.assign(this.currentForm, data);
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi lưu thông tin form");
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
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi cập nhật trạng thái");
        return false;
      }
    },

    // --- QUESTION ACTIONS & DETAIL ---

    async fetchFormFullDetail(formId: number) {
      this.loading = true;
      try {
        const [detailRes, questionsRes] = await Promise.all([
          FeedbackService.getDetail(formId) as any,
          FeedbackService.getQuestions(formId) as any,
        ]);

        const detailData = detailRes?.result || detailRes?.data || detailRes;
        this.currentForm = detailData;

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
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Không thể tải chi tiết Form");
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
        await this.fetchFormFullDetail(formId);
        return true;
      } catch (e: any) {
        // 🔥 Gọi hàm xử lý lỗi thông minh
        handleConstraintError(e, "Lỗi lưu câu hỏi");
        return false;
      }
    },

    async deleteQuestion(formId: number, questionId: number) {
      try {
        await FeedbackService.deleteQuestion(formId, questionId);
        ElMessage.success("Đã xóa câu hỏi");
        this.questions = this.questions.filter((q) => q.id !== questionId);
        return true;
      } catch (e: any) {
        // 🔥 Gọi hàm xử lý lỗi thông minh
        handleConstraintError(e, "Lỗi xóa câu hỏi");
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
          const q = this.questions.find((x) => x.content === "Đánh giá giảng viên");
          if (q && q.id) {
            await FeedbackService.deleteQuestion(formId, q.id);
            ElMessage.warning("Đã tắt đánh giá giảng viên");
          }
        }
        await this.fetchFormFullDetail(formId);
      } catch (e: any) {
        // 🔥 Gọi hàm xử lý lỗi thông minh (Vì Tắt tương đương với Xóa)
        handleConstraintError(e, "Lỗi cập nhật cấu hình giảng viên");
      } finally {
        this.loading = false;
      }
    },
    
    async cloneForm(formId: number) {
      this.loading = true;
      try {
        const res: any = await FeedbackService.cloneForm(formId);
        // Trả về dữ liệu Form mới (để component có ID chuyển trang)
        return res?.result || res?.data?.result; 
      } catch (error: any) {
        ElMessage.error(error.response?.data?.message || "Lỗi khi nhân bản Form");
        return null;
      } finally {
        this.loading = false;
      }
    },
  },
});