import { defineStore } from "pinia";
import WorkshopService, {
  type WorkshopProposal,
  type WorkshopClass,
  type WorkshopRules,
} from "../services/workshop.service";
import { ElMessage } from "element-plus";

// Re-export Types để component dùng
export type { WorkshopProposal, WorkshopClass, WorkshopRules };

export const useWorkshopStore = defineStore("workshop", {
  state: () => ({
    // Instructor State
    myProposals: [] as WorkshopProposal[],
    feedbackForms: [] as any[], 
    adminProposals: [] as WorkshopProposal[],
    currentWorkshop: null as WorkshopClass | null,
    workshopRules: [] as WorkshopRules [],
    loading: false,
  }),

  actions: {
    // --- 1. COMMON / SHARED ---
    async fetchActiveFeedbackForms() {
      try {
        const res: any = await WorkshopService.getActiveFeedbackForms();
        this.feedbackForms = res.result?.content || res.result || [];
      } catch (e) {
        console.error(e);
      }
    },

    async uploadImage(file: File) {
      try {
        const res = await WorkshopService.uploadImage(file);
        return res.data?.url || res.url;
      } catch (e: any) {
        ElMessage.error("Lỗi upload ảnh");
        throw e;
      }
    },

    // --- 2. INSTRUCTOR ACTIONS ---
    async fetchMyProposals() {
      this.loading = true;
      try {
        const res: any = await WorkshopService.getMyProposals();
        this.myProposals = res.result || [];
      } catch (e) {
        this.myProposals = [];
      } finally {
        this.loading = false;
      }
    },

    async createProposal(data: any) {
      try {
        await WorkshopService.createProposal(data);
        ElMessage.success("Tạo đề xuất thành công!");
        await this.fetchMyProposals();
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi tạo đề xuất");
        return false;
      }
    },

    async updateProposal(id: number, data: any) {
      try {
        await WorkshopService.updateProposal(id, data);
        ElMessage.success("Cập nhật thành công!");
        await this.fetchMyProposals();
        return true;
      } catch (e: any) {
        ElMessage.error("Lỗi cập nhật");
        return false;
      }
    },
    
async updateContent(id: number, data: any) {
      try {
        await WorkshopService.updateContent(id, data);
        ElMessage.success("Cập nhật nội dung thành công!"); 
        await this.fetchMyProposals();
        return true;
      } catch (e) {
        ElMessage.error("Lỗi cập nhật nội dung");
        throw e; 
      }
  },

    async saveAllWorkshopData(id: number, infoData: any, rulesData: any) {
      this.loading = true;
      try {
        await WorkshopService.updateWorkshopInfo(id, infoData); 
        await WorkshopService.updateRules(id, rulesData);   
        
        ElMessage.success("Cập nhật toàn bộ thông tin Workshop thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi lưu dữ liệu Workshop");
        return false;
      } finally {
        this.loading = false;
      }
    },

    async submitProposal(id: number) {
      try {
        await WorkshopService.submitProposal(id);
        ElMessage.success("Đã gửi duyệt thành công!");
        await this.fetchMyProposals();
        return true;
      } catch (e: any) {
        ElMessage.error("Lỗi gửi duyệt");
        return false;
      }
    },

    async deleteProposal(id: number) {
      try {
        await WorkshopService.deleteProposal(id);
        ElMessage.success("Đã xóa đề xuất");
        this.myProposals = this.myProposals.filter((p) => p.id !== id);
        return true;
      } catch (e) {
        ElMessage.error("Không thể xóa lúc này");
        return false;
      }
    },

    // --- 3. ADMIN ACTIONS (PROPOSALS) ---
    async fetchAllProposals() {
      this.loading = true;
      try {
        const res: any = await WorkshopService.getAllProposals();
        this.adminProposals = res.result || [];
      } catch (e) {
        this.adminProposals = [];
      } finally {
        this.loading = false;
      }
    },

    async approveProposal(id: number) {
      try {
        await WorkshopService.approveProposal(id);
        ElMessage.success("Đã phê duyệt Workshop!");
        await this.fetchAllProposals();
        return true;
      } catch (e) {
        ElMessage.error("Lỗi phê duyệt");
        return false;
      }
    },

    async rejectProposal(id: number, reason: string) {
      try {
        await WorkshopService.rejectProposal(id, reason);
        ElMessage.success("Đã từ chối đề xuất");
        await this.fetchAllProposals();
        return true;
      } catch (e) {
        ElMessage.error("Lỗi từ chối");
        return false;
      }
    },

    // --- 4. ADMIN ACTIONS (WORKSHOP CLASS DETAIL) ---
    async fetchWorkshopDetail(id: number) {
      this.loading = true;
      try {
        const res: any = await WorkshopService.getWorkshopDetail(id);
        this.currentWorkshop = res.result;
      } catch (e) {
        ElMessage.error("Không tải được thông tin Workshop");
        this.currentWorkshop = null;
      } finally {
        this.loading = false;
      }
    },

    async updateWorkshopInfo(id: number, data: any) {
      try {
        await WorkshopService.updateWorkshopInfo(id, data);
        ElMessage.success("Đã cập nhật thông tin triển khai!");
        if (this.currentWorkshop) {
          this.currentWorkshop.startDate = data.startDate;
          this.currentWorkshop.price = data.price;
        }
        return true;
      } catch (e: any) {
        const errorMessage = e.response?.data?.message || e.message || "Lỗi lưu thông tin cấu hình";
        ElMessage.error(errorMessage);
        return false;
      }
    },

    async updateRules(id: number, rules: WorkshopRules) {
      try {
        await WorkshopService.updateRules(id, rules);
        ElMessage.success("Đã cập nhật quy tắc vận hành!");
        return true;
      } catch (e) {
        ElMessage.error("Lỗi lưu quy tắc");
        return false;
      }
    },

    async publishWorkshop(id: number) {
      this.loading = true;
      try {
        await WorkshopService.publishWorkshop(id);
        ElMessage.success("Workshop đã được mở đăng ký thành công!");
        await this.fetchWorkshopDetail(id); // Reload status
        return true;
      } catch (e) {
        ElMessage.error("Lỗi khi Publish Workshop");
        return false;
      } finally {
        this.loading = false;
      }
    },

    async cancelWorkshop(id: number, reason: string) {
      this.loading = true;
      try {
        await WorkshopService.cancelWorkshop(id, reason);
        ElMessage.success("Đã hủy Workshop thành công.");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi hủy Workshop");
        return false;
      } finally {
        this.loading = false;
      }
    },

    async exportRegistrations(id: number) {
      try {
        await WorkshopService.exportRegistrations(id);
        ElMessage.success("Đang tải xuống danh sách...");
      } catch (e) {
        // Service đã handle lỗi blob, ở đây chỉ catch thêm
      }
    },
    async confirmSchedule(proposalId: number) {
      this.loading = true;
      try {
        await WorkshopService.confirmSchedule(proposalId);

        const proposal = this.myProposals.find((p) => p.id === proposalId);
        if (proposal) {
          proposal.isInstructorConfirmed = true;
        }

        ElMessage.success("Đã xác nhận lịch dạy thành công!");
        return true;
      } catch (error: any) {
        console.error("Lỗi xác nhận lịch dạy:", error);
        ElMessage.error(
          error.response?.data?.message || "Lỗi khi xác nhận lịch dạy.",
        );
        throw error;
      } finally {
        this.loading = false;
      }
    },
  },
});
