import request from '@/shared/services/request';

// 🔥 Interface khớp 100% với DTO Java sếp gửi (snake_case)
export interface AdminRequestItem {
  request_id: number;
  user_id: number;
  user_name: string;
  email: string;
  topic: string;
  level: string;
  slots: string[];
  waiting_days: number;
  status: string;
}

export interface TriggerMatchingRequest {
  targetTopic: string;    // Chủ đề muốn ghép (VD: "Sales B2B")
  minGroupSize: number;   // Tối thiểu (VD: 5)
  maxGroupSize: number;   // Tối đa (VD: 15)
}

export interface MatchingResultResponse {
  message: string;
  totalGroupsCreated?: number; // Nếu Backend trả về
  totalStudentsMatched?: number;
}

export interface MatchingSuggestion {
  classId: number;
  groupName: string;
  topic: string;
  commonSchedule: string;
  studentCount: number;
  members: {
    userId: number;
    name: string;
    painPoint: string;
  }[];
  defaultSessions: number; // 🔥 Thêm field này
}

export interface ApproveClassRequest {
  aiMatchingGroupId: number; // ID lớp nháp (PLANNING)
  className: string;
  coachId: number;
  memberIds: number[]; // Danh sách ID học viên được duyệt
  // Có thể thêm scheduleDetails nếu cần
}

export interface InstructorDTO {
  userId: number;
  fullName: string;
  email: string;
  expertise: string;
}

class AdminCoachingService {
  // Lấy danh sách hàng chờ
  getWaitingRequests(params: { status?: string; topic?: string }) {
    return request.get<any, AdminRequestItem[]>('/admin/group-coaching/requests', { params });
  }

  // 🔥 Gọi AI chia nhóm
  triggerMatching(data: TriggerMatchingRequest) {
    return request.post<any, MatchingResultResponse>('/admin/group-coaching/matching/trigger', data);
  }

  // Lấy danh sách gợi ý từ AI (Status = PLANNING)
  getSuggestions() {
    // Backend trả về List<MatchingSuggestionResponse>
    return request.get<any, MatchingSuggestion[]>('/admin/group-coaching/matching/suggestions');
  }

  // Duyệt lớp (Chốt đơn)
  approveClass(data: ApproveClassRequest) {
    return request.post<any, any>('/admin/group-coaching/classes', data);
  }

  // Từ chối gợi ý (Giải tán nhóm)
  rejectSuggestion(tempGroupId: number, reason: string) {
    return request.post('/admin/group-coaching/matching/reject', { tempGroupId, reason });
  }

  searchInstructors(keyword: string) {
    return request.get<any, InstructorDTO[]>('/admin/group-coaching/instructors/search', { params: { q: keyword } });
  }
}

export default new AdminCoachingService();