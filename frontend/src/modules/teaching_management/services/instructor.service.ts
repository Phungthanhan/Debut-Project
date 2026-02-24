import request from "@/shared/services/request"; // Hoặc đường dẫn request của bạn

export interface TimeSlot {
  startTime: string; // ISO String
  endTime: string;   // ISO String
}

export const InstructorService = {
  // 1. Đăng ký lịch rảnh
  registerAvailability(slots: TimeSlot[]) {
    return request.post("/schedule/availability", { slots });
  },

  // 2. Xem lịch dạy cá nhân
  getMyCalendar(from: string, to: string) {
    return request.get("/schedule/my-calendar", { params: { from, to } });
  },

  // 3. Xác nhận/Từ chối nhận lớp
  confirmAssignment(sessionId: number, accepted: boolean) {
    return request.patch("/schedule/assign-confirm", { sessionId, accepted });
  },

  // 4. Xin hủy buổi dạy
  requestCancel(sessionId: number, reason: string) {
    return request.post("/schedule/request-cancel", { sessionId, reason });
  },

  // 5. Lấy thông báo
  getNotifications(page: number, size: number) {
    return request.get("/notifications/class-updates", { params: { page, size } });
  }
};