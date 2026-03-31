import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useAppStore } from '@/stores/app.store'; 
import AffiliateService, { type AffiliateStatsResponse, lmsAffiliateService } from '../services/affiliate.service';

export const useAffiliateStore = defineStore('affiliateStore', () => {
  const appStore = useAppStore(); 

  // --- STATE CHUNG ---
  const stats = ref<AffiliateStatsResponse>({
    total_leads: 0,
    conversion_rate: 0,
    pending_commission: 0
  });
  const loadingStats = ref(false);

  // --- STATE LMS ---
  const isLoading = ref(false);
  const isSubmitting = ref(false);
  const isLoadingPath = ref(false);

  const dashboardData = ref<any>(null);
  const myCourses = ref<any[]>([]);
  const lessonProgresses = ref<any[]>([]);
  const currentQuiz = ref<any>(null);
  const myLearningPath = ref<any>(null);
  const isCoursePassed = ref(false);

  // --- ACTIONS ---

  const fetchDashboardStats = async () => {
    loadingStats.value = true;
    try {
      const res = await AffiliateService.getDashboardStats();
      if (res.code === 1000) stats.value = res.result;
    } catch (e: any) {
      console.error('Lỗi khi tải dữ liệu thống kê');
    } finally {
      loadingStats.value = false;
    }
  };

  const fetchMyLearningPath = async () => {
    isLoadingPath.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyLearningPath();
      myLearningPath.value = res.result || res.data || null; 
    } catch (error) {
      console.error("Lỗi khi lấy lộ trình:", error);
    } finally {
      isLoadingPath.value = false;
    }
  };

  const fetchLessonProgress = async (courseId: number) => {
    // 🌟 QUAN TRỌNG: Xóa trắng dữ liệu cũ trước khi load mới để tránh "râu ông nọ cắm cằm bà kia"
    lessonProgresses.value = [];
    isCoursePassed.value = false;
    
    try {
      const res: any = await lmsAffiliateService.getLessonProgress(courseId);
      // Kiểm tra kỹ cấu trúc: res.result (thông thường) hoặc res.data (nếu dùng axios trực tiếp)
      const data = res.result || res.data;
      
      if (data) {
        lessonProgresses.value = data.lessons || [];
        isCoursePassed.value = data.is_passed || false;
        
        // Console log để bạn kiểm tra trực tiếp tại trình duyệt
        console.log("✅ Đã load bài học thành công:", lessonProgresses.value);
      } else {
        console.warn("⚠️ API không trả về data bài học");
      }
    } catch (error) {
      console.error('Lỗi tải tiến độ bài giảng', error);
      ElMessage.error('Không thể lấy danh sách bài học');
    }
  };

  const completeLesson = async (lessonId: number) => {
    try {
      const res = await lmsAffiliateService.markLessonCompleted(lessonId);
      return true;
    } catch (error) {
      return false;
    }
  };

  const startQuiz = async (courseId: number) => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.startQuiz(courseId);
      currentQuiz.value = res.result || res.data;
      return true;
    } catch (error: any) {
      // Dùng notifyError của appStore để hiện thông báo xịn
      appStore.notifyError(error.response?.data?.message || 'Lỗi tải bài kiểm tra');
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const submitQuiz = async (quizId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      const res: any = await lmsAffiliateService.submitQuiz(quizId, payload);
      const result = res.result || res.data;
      
      // Đồng bộ trạng thái đỗ luôn
      if (result && (result.is_passed || result.isPassed)) {
        isCoursePassed.value = true;
      }
      return result;
    } catch (error: any) {
      ElMessage.error('Lỗi khi nộp bài');
      return null;
    } finally {
      isSubmitting.value = false;
    }
  };

  // Action reset toàn bộ dữ liệu (Dùng khi Logout)
  const clearStore = () => {
    lessonProgresses.value = [];
    currentQuiz.value = null;
    isCoursePassed.value = false;
  };

  return {
    stats, loadingStats,
    isLoading, isSubmitting, isLoadingPath,
    dashboardData, myCourses, lessonProgresses, currentQuiz, myLearningPath,
    isCoursePassed,
    fetchDashboardStats, fetchMyLearningPath, fetchLessonProgress, 
    completeLesson, startQuiz, submitQuiz, clearStore
  };
});