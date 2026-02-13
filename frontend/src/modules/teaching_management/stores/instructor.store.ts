import { defineStore } from "pinia";
import {
  InstructorService,
  type TimeSlot,
} from "../services/instructor.service";
import { ElMessage } from "element-plus";

export const useInstructorStore = defineStore("instructor", {
  state: () => ({
    calendarData: [] as any[], // Dữ liệu lịch dạy
    notifications: [] as any[], // Dữ liệu thông báo
    totalNotifications: 0,
    loading: false,
  }),

  actions: {
    // 1. Đăng ký lịch rảnh
    async registerAvailability(payload: TimeSlot[]) {
      this.loading = true;
      try {
        await InstructorService.registerAvailability(payload);
        ElMessage.success(`Đã đăng ký thành công ${payload.length} khung giờ!`);
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi đăng ký lịch");
        return false;
      } finally {
        this.loading = false;
      }
    },

    // 2. Lấy lịch dạy (Calendar)
    async fetchCalendar(from: string, to: string) {
      this.loading = true;
      try {
        const res: any = await InstructorService.getMyCalendar(from, to);
        this.calendarData = res.result || [];
      } catch (e) {
        console.error(e);
        this.calendarData = [];
      } finally {
        this.loading = false;
      }
    },

    // 3. Xác nhận / Từ chối lớp
    async confirmAssignment(sessionId: number, accepted: boolean) {
      try {
        await InstructorService.confirmAssignment(sessionId, accepted);
        ElMessage.success(
          accepted ? "Đã nhận lớp thành công" : "Đã từ chối lớp",
        );
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi xử lý");
        return false;
      }
    },

    // 4. Xin hủy buổi dạy
    async requestCancel(sessionId: number, reason: string) {
      try {
        await InstructorService.requestCancel(sessionId, reason);
        ElMessage.success("Đã gửi yêu cầu hủy thành công");
        return true;
      } catch (e: any) {
        ElMessage.error(e.response?.data?.message || "Lỗi gửi yêu cầu");
        return false;
      }
    },

    // 5. Lấy thông báo
    async fetchNotifications(page: number, size: number) {
      this.loading = true;
      try {
        const res: any = await InstructorService.getNotifications(page, size);
        if (res.result) {
          this.notifications = res.result.content || [];
          this.totalNotifications = res.result.totalElements || 0;
        }
      } catch (e) {
        console.error(e);
      } finally {
        this.loading = false;
      }
    },
  },
});
