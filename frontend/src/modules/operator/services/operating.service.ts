import request from '@/shared/services/request';

// ==========================================
// INTERFACES (DTOs)
// ==========================================

// 1. Loại lịch (Thêm COACHING_SESSION để xử lý logic Pending)
export type ScheduleType = 'CLASS' | 'COACHING' | 'COACHING_SESSION' | 'GROUP_COACHING';

// 2. Response chung
export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

// 3. [API 1] Response Lịch trực
export interface MyScheduleResponse {
  id: number;
  type: ScheduleType;
  class_name: string;      
  start_time: string;      
  end_time: string;        
  teacher_name: string;    
  operator_status: 'PENDING' | 'ACCEPTED' | 'REJECTED';
  schedule_status: 'UPCOMING' | 'LIVE' | 'COMPLETED' | 'PENDING';
  recording_url?: string;
  meeting_link?: string;
}

// Interface cho Params tìm kiếm
export interface ScheduleFilterParams {
  status?: string;        // 🔥 Thêm dòng này         
  from_date?: string;     
  to_date?: string;       
  keyword?: string;       
}

// 4. [API 2] Body Handshake (Cho Class & Slot lẻ)
export interface OperatorStatusRequest {
  status: 'ACCEPTED' | 'REJECTED';
  reason?: string;
}

// [MỚI] Interface cho Cảnh báo trùng lịch
export interface ConflictWarning {
  startTime: string; // "yyyy-MM-dd HH:mm"
  endTime: string;   // "yyyy-MM-dd HH:mm"
  conflictWith: string;
}

// [MỚI] Response khi Accept Session
export interface AcceptSessionResponse {
  success: boolean;
  warnings: ConflictWarning[];
}


// 5. [API 3] Chi tiết lớp học (Room View)
export interface ScheduleDetailResponse {
  id: number;
  type: ScheduleType;
  class_name: string;
  meeting_link: string;
  recording_url?: string;
  // [MỚI] Thêm 2 trường này để sửa lỗi đỏ
  start_time: string; 
  end_time: string;
  documents: { name: string; url: string }[];
  teacher: {
    name: string;
    phone: string;
    avatar?: string;
  };
  total_students: number;
  is_custom_meeting_link?: boolean;
}

// 6. [API 4 & 5] Thông tin điểm danh
export interface ParticipantResponse {
  student_id: number;
  student_name: string;
  avatar: string;
  is_checked_in: boolean;
  has_check_in_history: boolean;
  note: string;
  phone?: string;
  email?: string;
}

export interface AttendanceRequestItem {
  student_id: number;
  is_checked_in: boolean;
  note: string;
}

// 7. [API 6] Cập nhật Link Meet
export interface UpdateLinkRequest {
  link: string;
}

// 8. [API 7] Báo cáo sự cố
export interface IncidentRequest {
  type: 'TECHNICAL' | 'TEACHER' | 'STUDENT' | 'OTHER';
  severity: 'LOW' | 'MEDIUM' | 'HIGH';
  description: string;
}

// 9. [API 8] Cập nhật Record
export interface UpdateRecordingRequest {
  recording_url: string;
}

// 10. [API 9 & 10] Recap
export interface RecapResponse {
  schedule_id: number;
  title: string;
  content_html: string;
  attachments: RecapAttachment[];
  last_updated_at: string;
  status: 'DRAFT' | 'SENT';
}

export interface SaveRecapRequest {
  title: string;
  content_html: string;
  attachments: RecapAttachment[];
}
export interface RecapAttachment {
  name: string;
  url: string;
}

// 11. [API 11] Gửi Recap
export interface PublishRecapRequest {
    title?: string;        // <--- Thêm
  content_html?: string; // <--- Thêm
  cc_emails?: string[];
  attachments: RecapAttachment[];
}

export interface IncidentResponse {
  id: number;
  type: string;
  severity: string;
  description: string;
  created_at: string;
}

// ==========================================
// SERVICE CLASS
// ==========================================

class OperatingService {
  
  // 1. Lấy danh sách lịch trực
  getMySchedules(params: ScheduleFilterParams) {
    return request.get<any, ApiResponse<MyScheduleResponse[]>>('/admin/schedules/mine', { params });
  }

  // 2. Xác nhận/Từ chối nhận lớp (Handshake - Class/Slot)
  updateOperatorStatus(id: number, type: ScheduleType, data: OperatorStatusRequest) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/${id}/operator-status`, data, {
      params: { type }
    });
  }

  // [MỚI] Accept Coaching Session (Có trả về cảnh báo)
  acceptCoachingSession(sessionId: number) {
    return request.put<any, ApiResponse<AcceptSessionResponse>>(`/admin/schedules/coaching-sessions/${sessionId}/accept`);
  }

  // [MỚI] Reject Coaching Session
  rejectCoachingSession(sessionId: number, reason: string) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/coaching-sessions/${sessionId}/reject`, {
      status: 'REJECTED', // Gửi cho đúng format DTO dù BE có thể không dùng field này
      reason: reason
    });
  }

  // 3. Xem chi tiết lớp
  getScheduleDetail(id: number, type: ScheduleType) {
    return request.get<any, ApiResponse<ScheduleDetailResponse>>(`/admin/schedules/${id}`, {
      params: { type }
    });
  }

  // 4. Lấy danh sách học viên
  getParticipants(id: number, type: ScheduleType) {
    return request.get<any, ApiResponse<ParticipantResponse[]>>(`/admin/schedules/${id}/participants`, {
      params: { type }
    });
  }

  // 5. Điểm danh hàng loạt
  submitAttendance(id: number, type: ScheduleType, data: AttendanceRequestItem[]) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/${id}/attendance`, data, {
      params: { type }
    });
  }

  // 6. Cập nhật Link Meet
  updateMeetingLink(id: number, type: ScheduleType, data: UpdateLinkRequest) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/${id}/meeting-link`, data, {
      params: { type }
    });
  }

  // 7. Báo cáo sự cố
  reportIncident(id: number, type: ScheduleType, data: IncidentRequest) {
    return request.post<any, ApiResponse<any>>(`/admin/schedules/${id}/incidents`, data, {
      params: { type }
    });
  }

  // 8. Cập nhật Link Record
  updateRecordingUrl(id: number, type: ScheduleType, data: UpdateRecordingRequest) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/${id}/recording`, data, {
      params: { type }
    });
  }

  // 9. Lấy nội dung Recap
  getRecap(id: number, type: ScheduleType) {
    return request.get<any, ApiResponse<RecapResponse>>(`/admin/schedules/${id}/recap`, {
      params: { type }
    });
  }

  // 10. Lưu nháp Recap
  saveRecapDraft(id: number, type: ScheduleType, data: SaveRecapRequest) {
    return request.put<any, ApiResponse<any>>(`/admin/schedules/${id}/recap`, data, {
      params: { type }
    });
  }

  // 11. Gửi Email Recap
  publishRecap(id: number, type: ScheduleType, data: PublishRecapRequest) {
    return request.post<any, ApiResponse<any>>(`/admin/schedules/${id}/recap/send`, data, {
      params: { type }
    });
  }

  // [MỚI] Lấy lịch sử sự cố
  getIncidents(id: number, type: ScheduleType) {
    return request.get<any, ApiResponse<IncidentResponse[]>>(`/admin/schedules/${id}/incidents`, {
      params: { type }
    });
  }

  // Sinh Link Meet tự động
  generateMeetingLink(id: number, type: ScheduleType) {
    return request.post<any, ApiResponse<string>>(`/admin/schedules/${id}/meeting-link/generate`, {}, {
      params: { type }
    });
  }
}

export default new OperatingService();