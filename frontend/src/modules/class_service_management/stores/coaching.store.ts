import { defineStore } from "pinia";
import {
  CoachingService,
  type CoachingSession,
  CoachingStatus,
} from "../services/coaching.service";
import { ElMessage } from "element-plus";

export type { CoachingSession };
export { CoachingStatus };

export const useCoachingStore = defineStore("coaching", {
  state: () => ({
    sessions: [] as CoachingSession[],
    total: 0,
    loading: false,
    filters: {
      search: "",
      status: "",
      priceRange: "",
      dateRange: null as [string, string] | null,
      studentId: null as number | null,
      instructorId: null as number | null,
      operatorId: null as number | null,
      sortBy: "createdAt",
      sortDir: "desc"
    },
  }),

  actions: {
    // 1. Lấy danh sách
    async fetchSessions(page: number, size: number) {
      this.loading = true;
      try {
        let actualSortBy = this.filters.sortBy;
        let actualSortDir = this.filters.sortDir;

        if (this.filters.sortBy && this.filters.sortBy.includes('_')) {
            const parts = this.filters.sortBy.split('_');
            actualSortBy = parts[0] || this.filters.sortBy; 
            actualSortDir = parts[1] || "desc"; 
        } else {
            actualSortDir = "desc"; 
        }

        // 🌟 KHỞI TẠO PARAMS VỚI CÁC GIÁ TRỊ CƠ BẢN
        // Dùng Record<string, any> để TypeScript không báo lỗi khi ta gắn thêm property động
        const params: Record<string, any> = {
          page,
          size,
          sort: `${actualSortBy},${actualSortDir}`
        };

        // 🌟 CHỈ ĐẨY VÀO PARAMS NHỮNG TRƯỜNG NÀO THỰC SỰ CÓ GIÁ TRỊ (BỎ QUA CHUỖI RỖNG VÀ NULL)
        if (this.filters.search?.trim()) {
            params.search = this.filters.search.trim();
        }
        if (this.filters.status) {
            params.status = this.filters.status;
        }
        if (this.filters.priceRange) {
            params.priceRange = this.filters.priceRange;
        }
        if (this.filters.dateRange && this.filters.dateRange.length === 2) {
            params.dateRange = this.filters.dateRange.join(",");
        }
        if (this.filters.studentId !== null && this.filters.studentId !== undefined) {
            params.studentId = this.filters.studentId;
        }
        if (this.filters.instructorId !== null && this.filters.instructorId !== undefined) {
            params.instructorId = this.filters.instructorId;
        }
        if (this.filters.operatorId !== null && this.filters.operatorId !== undefined) {
            params.operatorId = this.filters.operatorId;
        }

        // Gọi API với params đã được làm sạch
        const res: any = await CoachingService.getAll(params);
        const responseData = res.data ? res.data : res;
        
        if (responseData && responseData.result) {
          this.sessions = responseData.result.content || [];
          this.total = responseData.result.totalElements || 0;
        } else {
          this.sessions = [];
          this.total = 0;
        }
      } catch (error) {
        console.error("❌ Lỗi Load Data:", error);
        this.sessions = [];
        ElMessage.error("Không tải được danh sách Coaching.");
      } finally {
        this.loading = false;
      }
    },

    // ... (Giữ nguyên các hành động create, update, delete, changeStatus, saveSchedule bên dưới của bạn) ...
    
    // 2. Tạo mới
    async createSession(data: CoachingSession) {
      try {
        await CoachingService.create(data);
        ElMessage.success("Tạo phiên Coaching thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi tạo mới");
        return false;
      }
    },

    // 3. Cập nhật thông tin cơ bản
    async updateSession(id: number, data: CoachingSession) {
      try {
        await CoachingService.update(id, data);
        ElMessage.success("Cập nhật thành công!");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi cập nhật");
        return false;
      }
    },

    // 4. Xóa
    async deleteSession(id: number) {
      try {
        await CoachingService.delete(id);
        ElMessage.success("Đã xóa thành công");
        this.sessions = this.sessions.filter((s) => s.id !== id);
        this.total--;
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi khi xóa");
        return false;
      }
    },

    // 5. Thay đổi trạng thái (Duyệt, Hủy, Hoàn thành)
    async changeStatus(
      id: number,
      action: "confirm" | "cancel" | "complete",
      reason?: string,
    ) {
      try {
        if (action === "confirm") await CoachingService.confirm(id);
        else if (action === "cancel")
          await CoachingService.cancel(id, reason || "");
        else if (action === "complete") await CoachingService.complete(id);

        ElMessage.success("Cập nhật trạng thái thành công");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi cập nhật trạng thái");
        return false;
      }
    },

    // 6. Xếp lịch (Schedule)
    async saveSchedule(id: number, payload: any) {
      try {
        await CoachingService.schedule(id, payload);
        ElMessage.success("Đã cập nhật lịch học & chi phí");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi cập nhật lịch");
        return false;
      }
    },
  },
});