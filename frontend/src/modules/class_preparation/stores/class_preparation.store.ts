// frontend/src/modules/class_preparation/stores/class_preparation.store.ts
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import ClassPrepService, {
  type ClassInsightResponse,
  type StudentCardResponse,
  type AIAdvisorRequest,
  type StudentProfileResponse,
  type CreateNoteRequest
} from '../services/class_preparation.service';

export const useClassPrepStore = defineStore('class-preparation', () => {
  // ==========================================
  // STATE
  // ==========================================
  const insights = ref<ClassInsightResponse | null>(null);
  const participants = ref<StudentCardResponse[]>([]);
  
  // Chỉ lưu 1 kết quả phân tích duy nhất (không phải mảng history chat)
  const aiAnalysisResult = ref<string>(''); 
  
  const loading = ref(false);      
  const aiLoading = ref(false);    
  const selectedStudentProfile = ref<StudentProfileResponse | null>(null);
  const profileLoading = ref(false);
  const noteSubmitting = ref(false);
  const completingSchedule = ref(false);

  // ==========================================
  // LOCAL STORAGE UTILS (Updated for Single Result)
  // ==========================================
  const meetingLink = computed(() => {
    const info = insights.value?.class_info as any;
    if (!info) return '';
    return info.meeting_url || info.meetingUrl || '';
  });

  const getStorageKey = (classId: number) => `ai_analysis_${classId}`;

  const saveToStorage = (classId: number) => {
    try {
      localStorage.setItem(getStorageKey(classId), aiAnalysisResult.value);
    } catch (e) {
      console.error('Lỗi lưu LocalStorage:', e);
    }
  };

  const loadFromStorage = (classId: number) => {
    const data = localStorage.getItem(getStorageKey(classId));
    if (data) {
      aiAnalysisResult.value = data;
    } else {
      aiAnalysisResult.value = ''; 
    }
  };

  // ==========================================
  // ACTIONS
  // ==========================================

  // 1. Tải dữ liệu tổng quan
  const fetchInsights = async (id: number, type: 'CLASS' | 'COACHING') => {
    loading.value = true;
    try {
      let res;
      if (type === 'CLASS') {
        res = await ClassPrepService.getClassInsights(id);
      } else {
        res = await ClassPrepService.getCoachingInsights(id);
      }
      
      if (res.code === 1000) {
        insights.value = res.result;
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('Không thể tải dữ liệu.');
    } finally {
      loading.value = false;
    }
  };

  const fetchParticipants = async (id: number, type: 'CLASS' | 'COACHING' = 'CLASS') => {
    try {
      let res;
      console.log('Fetching Participants Mode:', type); // Debug Log

      if (type === 'CLASS') {
        res = await ClassPrepService.getClassParticipants(id);
      } else {
        // [QUAN TRỌNG] Phải gọi hàm getCoachingParticipants
        res = await ClassPrepService.getCoachingParticipants(id);
      }

      if (res.code === 1000) {
        // Log kết quả để kiểm tra
        console.log('Participants fetched:', res.result);
        participants.value = res.result || [];
      }
    } catch (error) {
      console.error('Lỗi API Participants:', error);
    }
  };

  // 3. [UPDATE] Tạo Phân tích AI (Generate / Regenerate)
  const generateAnalysis = async (id: number, type: 'CLASS' | 'COACHING', forceUpdate = false) => {
    aiLoading.value = true;
    try {
      const payload: AIAdvisorRequest = {
        focusProblem: null, 
        tone: null,
        forceUpdate: forceUpdate
      };
      
      let res;
      if (type === 'CLASS') {
        res = await ClassPrepService.getClassAdvice(id, payload);
      } else {
        res = await ClassPrepService.getCoachingAdvice(id, payload);
      }
      
      if (res.code === 1000) {
        aiAnalysisResult.value = res.result.suggestion_content;
        saveToStorage(id); 
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('Không thể lấy phân tích AI.');
    } finally {
      aiLoading.value = false;
    }
  };

  // [FIX] 4. Fetch Profile
  // Thêm tham số contextId (là classId hoặc sessionId) để truyền vào Service
  const fetchStudentProfile = async (contextId: number, studentId: number, type: 'CLASS' | 'COACHING' = 'CLASS') => {
    profileLoading.value = true;
    selectedStudentProfile.value = null; 
    try {
        // Truyền type vào service
        const res = await ClassPrepService.getStudentProfile(contextId, studentId, type);
        
        if (res.code === 1000) {
            selectedStudentProfile.value = res.result;
        }
    } catch (error) {
        console.error(error);
        ElMessage.error('Không thể tải hồ sơ học viên.');
    } finally {
        profileLoading.value = false;
    }
};

  // [FIX] 5. Submit Note
  // Thêm tham số contextId và type để chọn đúng API URL
  const submitNote = async (contextId: number, studentId: number, data: CreateNoteRequest, type: 'CLASS' | 'COACHING') => {
    noteSubmitting.value = true;
    try {
      // Gọi service với đủ tham số để nó build đúng URL
      const res = await ClassPrepService.createStudentNote(contextId, studentId, data, type);
      
      if (res.code === 1000) {
        ElMessage.success('Đã lưu ghi chú.');
        // Reload lại timeline
        await fetchStudentProfile(contextId, studentId);
        return true;
      }
    } catch (error) {
      console.error(error);
      ElMessage.error('Lỗi khi lưu ghi chú.');
    } finally {
      noteSubmitting.value = false;
    }
    return false;
  };

  // Thêm action này vào khu vực // ACTIONS
const completeClassSchedule = async (scheduleId: number) => {
  completingSchedule.value = true;
  try {
    const res = await ClassPrepService.completeSchedule(scheduleId);
    if (res.code === 1000 || res.code === 200) {
      ElMessage.success('Đã kết thúc buổi học thành công!');
      return true;
    }
    return false;
  } catch (error: any) {
    console.error(error);
    ElMessage.error(error.response?.data?.message || 'Không thể kết thúc buổi học lúc này.');
    return false;
  } finally {
    completingSchedule.value = false;
  }
};
  

  const resetState = () => {
    insights.value = null;
    participants.value = [];
    aiAnalysisResult.value = '';
  };

  return {
    insights,
    participants,
    aiAnalysisResult, // Export biến này
    loading,
    aiLoading,
    selectedStudentProfile,
    profileLoading,
    noteSubmitting,
    meetingLink,
    completingSchedule, // <--- THÊM
  completeClassSchedule, // <--- THÊM
    
    fetchInsights,
    fetchParticipants,
    generateAnalysis, // Export hàm này thay vì askAI
    loadFromStorage,
    resetState,
    fetchStudentProfile,
    submitNote
  };
});