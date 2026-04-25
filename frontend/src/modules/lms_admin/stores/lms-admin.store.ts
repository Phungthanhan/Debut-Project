import { defineStore } from 'pinia';
import { ref } from 'vue';
import { lmsAdminService, type CourseResponse, type LessonResponse, type CreateCourseRequest, type CreateLessonRequest } from '../services/lms-admin.service';
import { useAppStore } from '@/stores/app.store';
import { QuestionBankService, type QuestionBank } from '../services/question-bank.service';
import { ElMessage } from "element-plus";

export const useLmsAdminStore = defineStore('lmsAdmin', () => {
  const appStore = useAppStore();
  const courses = ref<CourseResponse[]>([]);
  const currentLessons = ref<LessonResponse[]>([]);
  const currentQuiz = ref<any>(null);
  const totalBankQuestionsCount = ref(0);
  const bankQuestions = ref<QuestionBank[]>([]);
  const isBankLoading = ref(false);
  const isLoading = ref(false);
  const isSubmitting = ref(false);
  const paths = ref<any[]>([]);
  const currentPathCourses = ref<any[]>([]);
  const employees = ref<any[]>([]);
  const currentEmployeeProfile = ref<any>(null);
  const isProfileLoading = ref(false);

  // ==========================================
  // 1. Quản lý Khóa Học
  // ==========================================
  const fetchCourses = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getAllCourses();
      courses.value = res.result || res.data || [];
    } catch (error) {
      appStore.notifyError('Lỗi tải danh sách khóa học');
    } finally {
      isLoading.value = false;
    }
  };

  const createCourse = async (payload: CreateCourseRequest) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.createCourse(payload);
      appStore.notifySuccess('Tạo khóa học thành công!');
      await fetchCourses();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi tạo khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const updateCourse = async (courseId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.updateCourse(courseId, payload);
      appStore.notifySuccess('Đã cập nhật khóa học thành công!');
      await fetchCourses();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi cập nhật khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // ==========================================
  // 2. Quản lý Bài Giảng
  // ==========================================
  const fetchLessons = async (courseId: number) => {
    try {
      const res: any = await lmsAdminService.getLessonsByCourse(courseId);
      currentLessons.value = res.result || res.data || [];
    } catch (error) {
      appStore.notifyError('Lỗi tải danh sách bài giảng');
    }
  };

  const createLesson = async (payload: CreateLessonRequest) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.createLesson(payload);
      appStore.notifySuccess('Đã thêm bài giảng thành công!');
      await fetchLessons(payload.course_id);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi thêm bài giảng');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const updateLesson = async (lessonId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.updateLesson(lessonId, payload);
      appStore.notifySuccess('Đã cập nhật bài giảng thành công!');
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi cập nhật bài giảng');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // ==========================================
  // 3. Quản lý Bài thi (Quiz)
  // ==========================================
  const fetchQuiz = async (courseId: number) => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getQuizByCourse(courseId);
      currentQuiz.value = res.result || res.data;
    } catch (error: any) {
      currentQuiz.value = null;
      if (error.response?.status !== 404) {
        console.warn('Khóa học này chưa có cấu hình Quiz');
      }
    } finally {
      isLoading.value = false;
    }
  };

  const saveQuizConfig = async (courseId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.saveQuiz(courseId, payload);
      appStore.notifySuccess('Lưu cấu hình bài thi thành công!');
      await fetchQuiz(courseId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi lưu cấu hình bài thi');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };


const updateCourseStatus = async (courseId: number, status: string) => {
  isSubmitting.value = true;
  try {
    const res: any = await lmsAdminService.updateCourseStatus(courseId, { status });
    if (res.code === 1000) {
      appStore.notifySuccess(res.message || "Cập nhật thành công");
      
      const index = courses.value.findIndex(c => c.id === courseId);
      if (index !== -1 && courses.value[index]) {
        courses.value[index].status = status; 
      }
      return true;
    }
  } catch (error: any) {
    console.error("Lỗi:", error);
    throw error;
  } finally {
    isSubmitting.value = false;
  }
  return false;
};
  
  const deleteLesson = async (lessonId: number, courseId: number) => {
    try {
      await lmsAdminService.deleteLesson(lessonId);
      appStore.notifySuccess('Đã xóa bài giảng thành công!');
      await fetchLessons(courseId); // Tải lại danh sách ngay lập tức
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi xóa bài giảng');
      return false;
    }
  };

  // 2. Thêm Actions
  const fetchPaths = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getAllPaths();
      paths.value = res.result || res.data || [];
    } catch (error) {
      console.error('Lỗi lấy danh sách lộ trình', error);
    } finally {
      isLoading.value = false;
    }
  };

  const createPath = async (payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.createPath(payload);
      appStore.notifySuccess('Tạo lộ trình thành công!');
      await fetchPaths();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi tạo lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

const fetchDashboardStats = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getDashboardStats();
      return res.result || res.data || null;
    } catch (error) {
      console.error('Lỗi lấy thống kê Dashboard', error);
      appStore.notifyError('Lỗi tải dữ liệu tổng quan!');
      return null;
    } finally {
      isLoading.value = false;
    }
  };

  const fetchCoursesByPath = async (pathId: number) => {
    try {
      const res: any = await lmsAdminService.getCoursesByPath(pathId);
      currentPathCourses.value = res.result || res.data || [];
    } catch (error) {
      console.error(error);
    }
  };

  const addCourseToPath = async (pathId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.addCourseToPath(pathId, payload);
      appStore.notifySuccess('Đã thêm khóa học vào lộ trình!');
      await fetchCoursesByPath(pathId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi thêm khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const swapCourseOrderInPath = async (pathId: number, courseId: number, direction: 'UP' | 'DOWN') => {
    try {
      await lmsAdminService.swapCourseOrderInPath(pathId, courseId, direction);
      await fetchCoursesByPath(pathId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi đổi vị trí khóa học');
      return false;
    }
  };

  const removeCourseFromPath = async (pathId: number, courseId: number) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.removeCourseFromPath(pathId, courseId);
      await fetchCoursesByPath(pathId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi xóa khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // ==========================================
  // 5. QUẢN LÝ GÁN LỘ TRÌNH CHO NHÂN SỰ IN-HOUSE
  // ==========================================
  const fetchEmployeesWithPaths = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getEmployeesWithPaths();
      employees.value = res.result || res.data || [];
    } catch (error) {
      console.error('Lỗi lấy danh sách Nhân sự:', error);
    } finally {
      isLoading.value = false;
    }
  };

const fetchEmployeeTrainingProfile = async (userId: number) => {
    isProfileLoading.value = true;
    currentEmployeeProfile.value = null; // Reset data cũ
    try {
      const res: any = await lmsAdminService.getEmployeeTrainingProfile(userId);
      currentEmployeeProfile.value = res.result || res.data || null;
    } catch (error) {
      console.error('Lỗi lấy hồ sơ 360:', error);
    } finally {
      isProfileLoading.value = false;
    }
  };

const deleteCourse = async (courseId: number) => {
    try {
      isLoading.value = true;
      const res: any = await lmsAdminService.deleteCourse(courseId);
      if (res.code === 1000) {
        // Xóa luôn khóa học đó khỏi danh sách hiển thị trên màn hình cho mượt
        courses.value = courses.value.filter((c: any) => c.id !== courseId);
        return true;
      }
      return false;
    } catch (error: any) {
      console.error(error);
      throw error;
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const unassignPath = async (userId: number, pathId: number) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.unassignPath(userId, pathId);
      appStore.notifySuccess('Đã gỡ lộ trình thành công!');
      await fetchEmployeesWithPaths();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi gỡ lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const assignPathToEmployee = async (userId: number, pathId: number) => { 
    isSubmitting.value = true;
    try {
      await lmsAdminService.assignPathToEmployee({ userId, pathId });
      appStore.notifySuccess('Đã gán thêm lộ trình mới thành công!'); // Sửa text
      await fetchEmployeesWithPaths();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi cập nhật lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const bulkAssignPathToEmployees = async (userIds: number[], pathId: number | null) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.bulkAssignPathToEmployees({ userIds, pathId });
      appStore.notifySuccess('Đã cập nhật lộ trình hàng loạt thành công!');
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi gán lộ trình hàng loạt');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

// 🔥 THÊM MỚI: Hàm Gia hạn Deadline
  const extendDeadline = async (userId: number, payload: { pathId: number, newDeadline: string }) => {
    isSubmitting.value = true;
    try {
      // Truyền thẳng payload xuống service
      await lmsAdminService.extendDeadline(userId, payload);
      
      appStore.notifySuccess('Đã gia hạn thành công!');
      await fetchEmployeesWithPaths(); // Refresh lại danh sách
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi gia hạn');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // ==========================================
  // 🌟 PHASE 2: THÊM ACTION LẤY CÂU HỎI TỪ NGÂN HÀNG
  // ==========================================
 // 🌟 Cập nhật hàm: Thêm tham số questionType
const fetchBankQuestions = async (keyword: string = '', level: string = '', categoryId: number | null = null, questionType: string = '') => {
    isBankLoading.value = true;
    try {
      const params = new URLSearchParams();
      if (keyword) params.append('keyword', keyword);
      if (level) params.append('level', level);
      if (categoryId !== null && categoryId !== -1) params.append('categoryId', String(categoryId));
      if (questionType) params.append('questionType', questionType);
      
      // 🌟 ÉP BUỘC BACKEND PHẢI TRẢ VỀ DỮ LIỆU CỦA TRANG ĐẦU TIÊN (LẤY 1000 CÂU)
      params.append('page', '0');
      params.append('size', '1000');

      const res: any = await QuestionBankService.getQuestions(params.toString());
      
      // ============================================================
      // 🌟 FIX LỖI TẨU HỎA NHẬP MA: TÌM VÀ ÉP KIỂU VỀ ĐÚNG ARRAY
      // ============================================================
      let dataArray = [];
      if (res.result && Array.isArray(res.result.content)) {
        dataArray = res.result.content; // Chuẩn nếu Backend trả về Page<T>
      } else if (res.result && Array.isArray(res.result)) {
        dataArray = res.result;         // Dự phòng nếu Backend trả về List<T>
      }
      
      bankQuestions.value = dataArray;
      
    } catch (error) {
      console.error('Lỗi khi tải kho câu hỏi', error);
      appStore.notifyError('Lỗi khi tải kho câu hỏi');
    } finally {
      isBankLoading.value = false;
    }
  };
  // ==========================================
  // 🎓 QUẢN LÝ CHỨNG CHỈ
  // ==========================================
  const saveCertificateConfig = async (courseId: number, file: File | null, configJson: string) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.saveCertificateConfig(courseId, file, configJson);
      appStore.notifySuccess('Lưu cấu hình phôi chứng chỉ thành công!');
      await fetchCourses(); // Tải lại danh sách khóa học
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi lưu cấu hình chứng chỉ');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };
  // Trong file store.txt
  const reorderCoursesInPath = async (pathId: number, courseIds: number[]) => {
    try {
      await lmsAdminService.reorderCoursesInPath(pathId, courseIds);
      await fetchCoursesByPath(pathId); // Tải lại danh sách
    } catch (error) {
      appStore.notifyError('Lỗi cập nhật thứ tự khóa học');
    }
  };
  const updatePath = async (pathId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.updatePath(pathId, payload); 
      await fetchPaths();
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi cập nhật lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  // Xóa lộ trình
  const deletePath = async (pathId: number) => {
    isLoading.value = true;
    try {
      await lmsAdminService.  deletePath(pathId); // 💡 Nhớ thêm hàm này bên lms-admin.service.ts: return request.delete(`/admin/lms/paths/${id}`)
      paths.value = paths.value.filter((p: any) => p.id !== pathId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi xóa lộ trình');
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const restorePath = async (pathId: number) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.restorePath(pathId);
      ElMessage.success("Khôi phục lộ trình thành công!");
      return true;
    } catch (error) {
      ElMessage.error("Lỗi khi khôi phục lộ trình");
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };
  // 🔥 ACTION MỚI: Kéo thả đổi vị trí
  const reorderLessons = async (courseId: number, lessonIds: number[]) => {
    try {
      await QuestionBankService.reorderLessons(courseId, lessonIds);
      // Cập nhật lại danh sách local ngay lập tức
      await fetchLessons(courseId);
    } catch (error) {
      appStore.notifyError('Lỗi cập nhật thứ tự bài giảng');
    }
  };
  const fetchBankQuestionCount = async (categoryId: number) => {
    try {
      const res: any = await QuestionBankService.getBankQuestionCount(categoryId);
      totalBankQuestionsCount.value = res.result || 0;
    } catch (error) {
      console.error(error);
    }
  };


  return {
    courses,
    currentLessons,
    currentQuiz,
    isLoading,
    isSubmitting,
    bankQuestions,
    isBankLoading,
    paths,
    totalBankQuestionsCount,
    currentPathCourses,
    employees,
    currentEmployeeProfile,
    isProfileLoading,

    fetchBankQuestionCount,
    fetchCourses,
    createCourse,
    fetchLessons,
    createLesson,
    fetchQuiz,
    deletePath,
    updatePath,
    saveQuizConfig,
    updateCourseStatus,
    updateCourse,
    updateLesson,
    deleteLesson,
    createPath,
    fetchPaths,
    fetchCoursesByPath,
    addCourseToPath,
    swapCourseOrderInPath,
    removeCourseFromPath,
    fetchEmployeesWithPaths,
    assignPathToEmployee,
    bulkAssignPathToEmployees,
    extendDeadline,
    unassignPath,
    fetchBankQuestions,
    saveCertificateConfig,
    reorderLessons,
    deleteCourse,
    fetchDashboardStats,
    reorderCoursesInPath,
    restorePath,
    fetchEmployeeTrainingProfile
  };
});