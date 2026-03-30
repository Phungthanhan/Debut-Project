import { defineStore } from 'pinia';
import { ref } from 'vue';
import { lmsAffiliateService, type AffiliateDashboardResponse, type AffiliateCourseListResponse, type LessonProgressResponse, type MyLearningPathResponse } from '../services/lms-affiliate.service';
import { ElMessage } from 'element-plus';
import { useAppStore } from '@/stores/app.store'; // File store dùng để hiển thị thông báo lỗi


export const useLmsAffiliateStore = defineStore('lmsAffiliate', () => {
// 🔥 THÊM 3 DÒNG NÀY VÀO ĐÂY
  const appStore = useAppStore(); 
  const isSubmitting = ref(false);

  // ==========================================
  // STATE (Nơi lưu trữ dữ liệu)
  // ==========================================
  const isLoading = ref(false);

  // Data cho Module 5 (Dashboard)
  const dashboardData = ref<AffiliateDashboardResponse | null>(null);

  // Data cho Module 4 (Lộ trình học tập)
  const myCourses = ref<AffiliateCourseListResponse[]>([]);

  // Data cho Module 2 (Bài giảng & Tiến độ)
  const currentLessons = ref<any[]>([]); 
  const lessonProgresses = ref<LessonProgressResponse[]>([]);

  // Thêm state
  const currentQuiz = ref<any>(null);

  const myLearningPath = ref<MyLearningPathResponse | null>(null);
  const isLoadingPath = ref(false);

  // ==========================================
  // ACTIONS (Các hàm gọi API của Tường)
  // ==========================================

  // --- MODULE 5: Gọi API Dashboard ---
  const fetchDashboard = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.getDashboard();
      dashboardData.value = res.result || res.data;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi tải dữ liệu Dashboard');
    } finally {
      isLoading.value = false;
    }
  };

  // --- MODULE 4: Gọi API Lộ trình khóa học ---
  const fetchMyCourses = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyCourses();
      myCourses.value = res.result || res.data || [];
    } catch (error: any) {
      ElMessage.error('Lỗi tải lộ trình học tập');
    } finally {
      isLoading.value = false;
    }
  };

  // --- MODULE 2: Gọi API lấy Bài giảng & Ping tiến độ ---
  const fetchLessonProgress = async (courseId: number) => {
    try {
      const res: any = await lmsAffiliateService.getLessonProgress(courseId);
      lessonProgresses.value = res.result || res.data || [];
    } catch (error) {
      console.error('Lỗi tải tiến độ bài giảng', error);
    }
  };

  const pingProgress = async (lessonId: number, totalDuration: number) => {
    try {
      await lmsAffiliateService.pingLessonProgress(lessonId, { totalDurationInSeconds: totalDuration });
    } catch (error) {
      console.error('Lỗi ping tiến độ', error);
    }
  };

  const completeLesson = async (lessonId: number) => {
    try {
      await lmsAffiliateService.markLessonCompleted(lessonId);
      return true;
    } catch (error) {
      console.error('Lỗi hoàn thành bài giảng', error);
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
      return res.result || res.data; // Trả về kết quả Đậu/Rớt
    } catch (error: any) {
      appStore.notifyError('Lỗi khi nộp bài');
      return null;
    } finally {
      isSubmitting.value = false;
    }
  };

  const fetchMyLearningPath = async () => {
    isLoadingPath.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyLearningPath();
      // Gán dữ liệu (Tùy cấu trúc ApiResponse của dự án, có thể là res.result hoặc res.data)
      myLearningPath.value = res.result || res.data || null; 
    } catch (error) {
      console.error("Lỗi khi lấy lộ trình:", error);
    } finally {
      isLoadingPath.value = false;
    }
  };

  return {
    // State
    isLoading,
    dashboardData,
    myCourses,
    currentLessons,
    lessonProgresses,
    currentQuiz,
    myLearningPath,
    isLoadingPath,
    
    // Actions
    fetchDashboard,
    fetchMyCourses,
    fetchLessonProgress,
    pingProgress,
    completeLesson,
    startQuiz,  
    submitQuiz,
    fetchMyLearningPath
  };
});