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
    // Lưu filter vào store nếu muốn giữ trạng thái khi chuyển trang (Optional)
    filters: {
      search: "",
      status: "",
      priceRange: "",
      dateRange: null as [string, string] | null,
    },
  }),

  actions: {
    // 1. Lấy danh sách
   async fetchSessions(page: number, size: number) {
      this.loading = true;
      try {
        const params = {
          page,
          size,
          search: this.filters.search?.trim(),
          status: this.filters.status,
          priceRange: this.filters.priceRange,
          dateRange:
            this.filters.dateRange && this.filters.dateRange.length === 2
              ? this.filters.dateRange.join(",")
              : undefined,
        };

        const res: any = await CoachingService.getAll(params);
        
        // 🛠️ ĐÃ SỬA: Lấy .data trước, đề phòng trường hợp có/không có Axios Interceptor
        const responseData = res.data ? res.data : res;

        // 🛠️ ĐÃ SỬA: Truy cập vào responseData.result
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
        // Xóa xong thì xóa luôn trong state để đỡ phải fetch lại (Optimistic UI)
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
