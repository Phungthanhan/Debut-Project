import { defineStore } from 'pinia';
import { ref } from 'vue';
import { ElMessage } from 'element-plus';
import { useAppStore } from '@/stores/app.store'; 
import { lmsAffiliateService } from '@/modules/lms_affiliate/services/lms_affiliate.service';

export const useLmsAffiliateStore = defineStore('lmsAffiliateStore', () => {
  const appStore = useAppStore(); 

  const isLoading = ref(false);
  const isSubmitting = ref(false);

  // Dữ liệu
  const myCourses = ref<any[]>([]);
  const lessonProgresses = ref<any[]>([]);
  const currentQuiz = ref<any>(null);
  
  // 🌟 CỜ KIỂM TRA TRẠNG THÁI KHÓA HỌC
  const isCoursePassed = ref(false);
  const isCoursePending = ref(false); // 🔥 ĐÃ THÊM: Cờ báo hiệu đang chờ chấm

  // ==========================================
  // 🏆 MODULE GAMIFICATION (LEADERBOARD)
  // ==========================================
  const isLoadingLeaderboard = ref(false);
  const leaderboardData = ref<any[]>([]);

  // ==========================================
  // 🏅 MODULE HUY HIỆU (BADGES)
  // ==========================================
  const isLoadingBadges = ref(false);
  const myBadges = ref<any[]>([]);

  // Lấy danh sách bài học và tiến độ
  const fetchLessonProgress = async (courseId: number) => {
    lessonProgresses.value = [];
    isCoursePassed.value = false;
    isCoursePending.value = false; // Reset cờ
    try {
      const res: any = await lmsAffiliateService.getLessonProgress(courseId);
      const data = res.result || res.data;
      if (data) {
        lessonProgresses.value = data.lessons || [];
        isCoursePassed.value = data.is_passed || data.isPassed || false;

        // 🔥 LẤY TRẠNG THÁI PENDING TỪ BACKEND
        isCoursePending.value = data.is_pending || data.isPending || false;
      }
    } catch (error) {
      ElMessage.error('Không thể lấy danh sách bài học');
    }
  };

  // Hoàn thành bài học
  const completeLesson = async (lessonId: number) => {
    try {
      await lmsAffiliateService.markLessonCompleted(lessonId);
      return true;
    } catch (error) {
      console.error('Lỗi khi đánh dấu hoàn thành bài học:', error);
      return false;
    }
  };

  // Bắt đầu làm Quiz
  const startQuiz = async (courseId: number) => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.startQuiz(courseId);
      currentQuiz.value = res.result || res.data;
      return currentQuiz.value;
    } catch (error) {
      ElMessage.error('Lỗi khi lấy dữ liệu bài kiểm tra');
      return null;
    } finally {
      isLoading.value = false;
    }
  };

  // Nộp Quiz
  const submitQuiz = async (quizId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      const res: any = await lmsAffiliateService.submitQuiz(quizId, payload);
      const result = res.result || res.data;
      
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

  const fetchCourses = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyCourses();
      const data = res.result || res.data;
      if (data) {
        myCourses.value = data;
      }
    } catch (error) {
      ElMessage.error('Không thể lấy danh sách khóa học');
    } finally {
      isLoading.value = false;
    }
  };

  // ==========================================
  // 🗺️ LOGIC LỘ TRÌNH HỌC TẬP (LEARNING PATH)
  // ==========================================
  const isLoadingPath = ref(false);
  const myLearningPaths = ref<any[]>([]);

  const fetchMyLearningPath = async () => {
    isLoadingPath.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyLearningPath();
      const data = res.result || res.data;
      if (data) {
        myLearningPaths.value = Array.isArray(data) ? data : [data];
      }
    } catch (error) {
      ElMessage.error('Không thể lấy dữ liệu lộ trình học tập');
    } finally {
      isLoadingPath.value = false;
    }
  };

  const dashboardData = ref<any>(null);

  const fetchDashboard = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAffiliateService.getDashboard();
      const data = res.result || res.data;
      if (data) {
        dashboardData.value = data;
      }
    } catch (error) {
      ElMessage.error('Lỗi khi lấy dữ liệu thống kê học tập');
    } finally {
      isLoading.value = false;
    }
  };


  const fetchLeaderboard = async (period: string = 'MONTH') => {
    isLoadingLeaderboard.value = true;
    try {
      const res: any = await lmsAffiliateService.getLeaderboard(period);
      const data = res.result || res.data;
      if (data) {
        leaderboardData.value = data;
      }
    } catch (error) {
      ElMessage.error('Không thể tải dữ liệu Bảng xếp hạng!');
    } finally {
      isLoadingLeaderboard.value = false;
    }
  };


  // ==========================================
  // 🏅 MODULE HUY HIỆU (BADGES)
  // ==========================================

  const fetchMyBadges = async () => {
    isLoadingBadges.value = true;
    try {
      const res: any = await lmsAffiliateService.getMyBadges();
      const data = res.result || res.data;
      if (data) {
        myBadges.value = data;
      }
    } catch (error) {
      console.error('Lỗi khi tải danh sách huy hiệu:', error);
    } finally {
      isLoadingBadges.value = false;
    }
  };
  // ==========================================
  // 🛡️ ANTI-CHEAT: PING TIẾN ĐỘ VIDEO (Mỗi 10s)
  // ==========================================
  const pingLesson = async (lessonId: number, totalDurationInSeconds: number) => {
    try {
      await lmsAffiliateService.pingLessonProgress(lessonId, { totalDurationInSeconds });
    } catch (error) {
      // Lỗi mạng thì bỏ qua âm thầm, không spam UI của học viên
    }
  };

  // ==========================================
  // 🎓 TẢI CHỨNG CHỈ
  // ==========================================
  const isDownloadingCert = ref(false);

  const downloadCourseCertificate = async (courseId: number, userId: number) => {
    isDownloadingCert.value = true;
    try {
      // 1. Lấy toàn bộ chứng chỉ của User
      const res: any = await lmsAffiliateService.getMyCertificates(userId);
      const certs = res.result || res.data || [];
      
      // 2. Lọc ra cái chứng chỉ đúng với Khóa học hiện tại
      const cert = certs.find((c: any) => c.courseId === courseId);
      
      if (!cert) {
        ElMessage.warning("Hệ thống đang khởi tạo chứng chỉ, vui lòng thử lại sau ít phút!");
        return;
      }

      // 3. Tiến hành tải file PDF
      ElMessage.info("Đang tạo file PDF, vui lòng chờ...");
      const pdfRes: any = await lmsAffiliateService.downloadCertificate(cert.certificateCode);
      
      // 4. Ép kiểu blob để trình duyệt tự động tải xuống
      const url = window.URL.createObjectURL(new Blob([pdfRes.data || pdfRes]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `ChungChi_${cert.certificateCode}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      
      ElMessage.success("Tải chứng chỉ thành công!");
    } catch (error) {
      console.error(error);
      ElMessage.error("Lỗi khi tải chứng chỉ!");
    } finally {
      isDownloadingCert.value = false;
    }
  };

  // 🌟 ĐÂY LÀ PHẦN QUAN TRỌNG NHẤT ĐỂ SỬA LỖI TYPESCRIPT
  // Phải return tất cả mọi thứ ra ngoài thì Component mới dùng được!
  return {
    isLoading,
    isSubmitting,
    myCourses,
    lessonProgresses,
    currentQuiz,
    isCoursePassed,
    isCoursePending, // 🔥 EXPORT RA CHO VIEW SỬ DỤNG
    isLoadingPath,
    myLearningPaths,     
    dashboardData,
    isLoadingLeaderboard,
    leaderboardData,
    isLoadingBadges,
    myBadges,
    isDownloadingCert,

    fetchLessonProgress,
    completeLesson,
    startQuiz,
    submitQuiz,
    fetchCourses,
    fetchMyLearningPath,
    fetchDashboard,
    fetchLeaderboard,
    fetchMyBadges,
    downloadCourseCertificate,
    pingLesson,
  };
});