import request from "@/shared/services/request";

// Enum trạng thái khớp với BE
export enum CoachingStatus {
  DRAFT = "DRAFT",
  SCHEDULED = "SCHEDULED",
  CONFIRMED = "CONFIRMED",
  COMPLETED = "COMPLETED",
  CANCELED = "CANCELED",
  IN_PROGRESS = "IN_PROGRESS",
  ACTIVE = "ACTIVE",
  RATED = "RATED",
}

export interface CoachingSession {
  id?: number;
  title: string;
  description: string;
  studentId: number;
  instructorId: number;
  startTime?: string;
  endTime?: string;
  meetingLink?: string;
  status?: CoachingStatus;
  createdAt?: string;
  cost?: number;
  isPaid?: boolean;
  operatorId?: number; 
  operatorStatus?: String;
  isCohostGranted?: boolean;
  feedbackFormId?: number | null;
  instructorName?: string;
  instructorEmail?: string;
  operatorName?: string;
  operatorEmail?: string;
  studentName?: string;
  studentEmail?: string;
}

export const CoachingService = {
  getAll(
    params: any & {
      page: number;
      size: number;
      search: string;
      status: string;
      priceRange: string;
      dateRange: [string, string] | null;
    },
  ) {
    return request.get("/admin/coaching-sessions", { params });
  },
  create(data: any) {
    return request.post("/admin/coaching-sessions", data);
  },
  update(id: number, data: any) {
    return request.put(`/admin/coaching-sessions/${id}`, data);
  },
  delete(id: number) {
    return request.delete(`/admin/coaching-sessions/${id}`);
  },

  // Xếp lịch
  schedule(
    id: number,
    data: { startTime: string; endTime: string; meetingLink: string },
  ) {
    return request.post(`/admin/coaching-sessions/${id}/schedule`, data);
  },
  updateSchedule(
    id: number,
    data: { startTime: string; endTime: string; meetingLink: string },
  ) {
    return request.put(`/admin/coaching-sessions/${id}/schedule`, data);
  },
  cancel(id: number, reason: string) {
    return request.post(`/admin/coaching-sessions/${id}/cancel`, { reason });
  },
  // Chuyển trạng thái
  confirm(id: number) {
    return request.post(`/admin/coaching-sessions/${id}/confirm`);
  },
  complete(id: number) {
    return request.post(`/admin/coaching-sessions/${id}/complete`);
  },
  updateCohostStatus(id: number, status: boolean) {
    return request.patch(`/admin/coaching-sessions/${id}/cohost-status`, null, { 
      params: { status } 
    });
  }
};

export const CoachingOperatorService = {
  // Trợ giảng chấp nhận
  acceptClass: async (sessionId: number) => {
    return await request.post(`/admin/coaching-sessions/${sessionId}/operator/accept`);
  },
  
  // Trợ giảng từ chối
  declineClass: async (sessionId: number) => {
    return await request.post(`/admin/coaching-sessions/${sessionId}/operator/decline`);
  }
};