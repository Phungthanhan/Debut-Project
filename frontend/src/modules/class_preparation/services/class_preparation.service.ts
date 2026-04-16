// frontend/src/modules/class_preparation/services/class_preparation.service.ts
import request from '@/shared/services/request';
export interface ApiResponse<T> {
  code: number;
  message: string;
  result: T;
}

// 1. [API Insight] Response
export interface ClassInsightResponse {
  class_info: {
    id: number;
    name: string;
    type: string;
    session_topic: string;
    current_session: number;
    meeting_url?: string;
    meetingUrl?: string;
    total_sessions: number;
  };
  demographics: {
    total_participants: number;
    grade_distribution: Record<string, number>; // VD: { "GRADE_12": 33.3 }
  };
  psychometric_stats: {
    dominant_disc: string;
    disc_distribution: Record<string, number>;
  };
  conversion_metrics?: {
    hot_leads_count: number;
    conversion_probability: 'LOW' | 'MEDIUM' | 'HIGH';
  };
  // Coaching health có thể null ở Workshop, nhưng khai báo để tái sử dụng
  coaching_health?: {
    avg_mood_score: number;
    progress_status: 'EXCELLENT' | 'ON_TRACK' | 'NEEDS_ATTENTION';
  };
}

// 2. [API Roster] Danh sách học viên
export interface StudentCardResponse {
  student_id: number;
  full_name: string;
  avatar?: string;
  grade: string;        // "GRADE_12"
  school_name: string;
  disc_type: string;    // "D", "I-S"
  lead_status: string;  // "POTENTIAL", "NEW"
  attendance_status: string;
  is_hot_lead: boolean;
  pain_point?: string;
}

// 3. [API AI Advisor]
export interface AIAdvisorRequest {
  // [FIX] Thêm | null để chấp nhận giá trị null từ Store
  focusProblem?: string | null; 
  
  // [FIX] Thêm | null
  tone?: string | null;         
  
  // [MỚI] Bổ sung trường này để gửi cờ tạo lại lên Backend
  forceUpdate?: boolean;
}

export interface AIAdvisorResponse {
  suggestion_content: string; // Markdown
  cached: boolean;
}

// 4. [API Profile] Hồ sơ 360 độ
export interface TimelineEvent {
  id: number;
  type: 'PEDAGOGY' | 'SALES'; // Sư phạm hoặc Sales
  content: string;
  author_name: string;
  created_at: string; // "2 phút trước" hoặc timestamp
  is_private: boolean;
}

export interface JourneyLog {
  id: number;
  date: string;         // Map từ Java: LocalDateTime
  class_type: string;   // "WORKSHOP" | "COACHING"
  note_type: 'PEDAGOGICAL' | 'SALES_LEAD'; // Map từ Java @JsonProperty("note_type")
  note: string;         // Map từ Java: private String note;
  author: string;       // Map từ Java: private String author;
  is_private: boolean;  // Map từ Java @JsonProperty("is_private")
}

export interface StudentProfileResponse {
  student_info: {
    // Java: StudentInfo (name, grade, school, avatar)
    // Lưu ý: Java không trả về ID trong object này, nên frontend lấy ID từ props hoặc store
    name: string;      
    grade: string;
    school: string;
    avatar?: string;
  };
  
  // [MỚI] Java trả về object này riêng
  psych_results: {
    disc: string;         // "S-C"
    holland_code?: string; // Có thể null
  };

  // [FIX] Map sang list JourneyLog mới
  journey_logs: JourneyLog[]; 
}

export interface TeachingSlot {
  id: number;
  subId: number | null;
  title: string;
  type: 'CLASS' | 'WORKSHOP' | 'COACHING'| 'GROUP_COACHING';
  status: string;
  start_time: string; // "2026-02-12T09:00:00"
  end_time: string;
  location: string;
  subtitle: string;
  dashboard_url: string; // "/classes/105/dashboard"
}

export interface CreateNoteRequest {
  note_type: 'PEDAGOGICAL' | 'SALES_LEAD';
  content: string;
  is_private: boolean;
}

// ==========================================
// SERVICE CLASS
// ==========================================

class ClassPreparationService {
  
  // 1. Lấy Insight cho Lớp học (Workshop)
  getClassInsights(classId: number) {
    return request.get<any, ApiResponse<ClassInsightResponse>>(`/classes/${classId}/preparation/insights`);
  }

  // 2. Lấy danh sách học viên (Smart Roster)
  getClassParticipants(classId: number) {
    return request.get<any, ApiResponse<StudentCardResponse[]>>(`/classes/${classId}/preparation/participants`);
  }

  // [THÊM] Hàm mới cho COACHING
  getCoachingParticipants(sessionId: number) {
    return request.get<any, ApiResponse<StudentCardResponse[]>>(`/coaching-sessions/${sessionId}/preparation/participants`);
  }

  // 3. AI Advisor (Class)
  getClassAdvice(classId: number, data: AIAdvisorRequest) {
    return request.post<any, ApiResponse<AIAdvisorResponse>>(
      `/classes/${classId}/preparation/ai-advisor`, 
      data,
      { timeout: 60000 } // <--- THÊM DÒNG NÀY: Chờ tối đa 60 giây
    );
  }

  // [MỚI] Insight cho Coaching
  getCoachingInsights(sessionId: number) {
    return request.get<any, ApiResponse<ClassInsightResponse>>(`/coaching-sessions/${sessionId}/preparation/insights`);
  }

  // [MỚI] AI Advisor cho Coaching
  getCoachingAdvice(sessionId: number, data: AIAdvisorRequest) {
    return request.post<any, ApiResponse<AIAdvisorResponse>>(
      `/coaching-sessions/${sessionId}/preparation/ai-advisor`, 
      data,
      { timeout: 60000 }
    );
  }

  // 4. Lấy hồ sơ 360 (Timeline)
    // getStudentProfile(classId: number, studentId: number) {
    //     return request.get<any, ApiResponse<StudentProfileResponse>>(
    //         `/classes/${classId}/students/${studentId}/orientation-profile`
    //     );
    // }
    getStudentProfile(contextId: number, studentId: number, contextType: 'CLASS' | 'COACHING' = 'CLASS') {
    const url = contextType === 'CLASS' 
        ? `/classes/${contextId}/students/${studentId}/orientation-profile`
        : `/coaching-sessions/${contextId}/students/${studentId}/orientation-profile`;
        
    return request.get<any, ApiResponse<StudentProfileResponse>>(url);
}

  // 5. Tạo ghi chú (Xử lý phân loại URL dựa trên Type)
  // [FIX] Hàm này sẽ tự động chọn URL đúng dựa trên type ('CLASS' | 'COACHING')
  createStudentNote(contextId: number, studentId: number, data: CreateNoteRequest, contextType: 'CLASS' | 'COACHING') {
    let url = '';
    if (contextType === 'CLASS') {
        url = `/classes/${contextId}/students/${studentId}/note`;
    } else {
        url = `/coaching-sessions/${contextId}/students/${studentId}/note`;
    }
    return request.post<any, ApiResponse<boolean>>(url, data);
  }

  // [MỚI] API Lấy lịch giảng dạy
  // params: { from: 'YYYY-MM-DD', to: 'YYYY-MM-DD' }
  getInstructorSchedule(params: { from: string, to?: string }) {
    return request.get<any, ApiResponse<TeachingSlot[]>>('/instructors/me/schedule', { params });
  }

  // API 5.7: Kết thúc buổi học
  completeSchedule(scheduleId: number) {
    return request.put<any, ApiResponse<boolean>>(`/schedules/${scheduleId}/complete`);
  }

}

export default new ClassPreparationService();