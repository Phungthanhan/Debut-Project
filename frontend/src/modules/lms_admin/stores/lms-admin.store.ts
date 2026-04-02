import { defineStore } from 'pinia';
import { ref } from 'vue';
import { lmsAdminService, type CourseResponse, type LessonResponse, type CreateCourseRequest, type CreateLessonRequest } from '../services/lms-admin.service';
import { useAppStore } from '@/stores/app.store';
import { QuestionBankService, type QuestionBank } from '../services/question-bank.service';

export const useLmsAdminStore = defineStore('lmsAdmin', () => {
  const appStore = useAppStore();
  
  const courses = ref<CourseResponse[]>([]);
  const currentLessons = ref<LessonResponse[]>([]);
  const currentQuiz = ref<any>(null);

  // 🌟 THÊM STATE ĐỂ LƯU CÂU HỎI TỪ NGÂN HÀNG
  const bankQuestions = ref<QuestionBank[]>([]); 
  const isBankLoading = ref(false);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

  // 1. Thêm State
  const paths = ref<any[]>([]);
  const currentPathCourses = ref<any[]>([]);

  const affiliates = ref<any[]>([]);

  // 1. Quản lý Khóa Học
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

  // 2. Quản lý Bài Giảng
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

  // 3. Quản lý Bài thi (Quiz)
  const fetchQuiz = async (courseId: number) => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getQuizByCourse(courseId);
      currentQuiz.value = res.result || res.data;
    } catch (error: any) {
      currentQuiz.value = null;
      // Chỉ log cảnh báo nếu không tìm thấy (404 là bình thường khi chưa tạo Quiz)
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
      await fetchQuiz(courseId); // Cập nhật lại dữ liệu mới nhất
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi lưu cấu hình bài thi');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  const publishCourse = async (courseId: number) => {
    isLoading.value = true;
    try {
      await lmsAdminService.publishCourse(courseId);
      appStore.notifySuccess('Đã chuyển khóa học sang trạng thái Đang chạy!');
      await fetchCourses(); // Load lại danh sách
      return true;
    } catch (error: any) {
      appStore.notifyError('Lỗi xác nhận khóa học');
      return false;
    } finally {
      isLoading.value = false;
    }
  };

  const updateCourse = async (courseId: number, payload: any) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.updateCourse(courseId, payload);
      appStore.notifySuccess('Đã cập nhật khóa học thành công!');
      await fetchCourses(); // Load lại danh sách mới
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi cập nhật khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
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
      await fetchPaths(); // Load lại danh sách
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi tạo lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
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
      await fetchCoursesByPath(pathId); // Load lại danh sách khóa học trong lộ trình này
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi thêm khóa học');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };


  // 2. Thêm Actions
  const fetchAffiliatesWithPaths = async () => {
    isLoading.value = true;
    try {
      const res: any = await lmsAdminService.getAffiliatesWithPaths();
      affiliates.value = res.result || res.data || [];
    } catch (error) {
      console.error('Lỗi lấy danh sách CTV:', error);
    } finally {
      isLoading.value = false;
    }
  };

  const assignPathToAffiliate = async (userId: number, pathId: number | null) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.assignPathToAffiliate({ userId, pathId });
      appStore.notifySuccess(pathId ? 'Đã gán lộ trình mới thành công!' : 'Đã gỡ lộ trình!');
      await fetchAffiliatesWithPaths(); // Load lại danh sách để cập nhật Badge
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi cập nhật lộ trình');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };


  // 🔥 THÊM HÀM GÁN HÀNG LOẠT NÀY
  const bulkAssignPathToAffiliates = async (userIds: number[], pathId: number | null) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.bulkAssignPathToAffiliates({ userIds, pathId });
      appStore.notifySuccess('Đã cập nhật lộ trình hàng loạt thành công!');
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi gán lộ trình hàng loạt');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };


  // 🔥 ACTION MỚI: Đảo vị trí
  const swapCourseOrderInPath = async (pathId: number, courseId: number, direction: 'UP' | 'DOWN') => {
    try {
      await lmsAdminService.swapCourseOrderInPath(pathId, courseId, direction);
      // Đổi xong gọi lại hàm fetch để cập nhật danh sách ngay lập tức
      await fetchCoursesByPath(pathId);
      return true;
    } catch (error: any) {
      appStore.notifyError(error.response?.data?.message || 'Lỗi khi đổi vị trí khóa học');
      return false;
    }
  };

  // 🔥 ACTION MỚI: Xóa khóa học khỏi lộ trình
  const removeCourseFromPath = async (pathId: number, courseId: number) => {
    isSubmitting.value = true;
    try {
      await lmsAdminService.removeCourseFromPath(pathId, courseId);
      // Xóa xong gọi lại hàm fetch để làm mới danh sách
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
      if (questionType) params.append('questionType', questionType); // 🌟 Truyền Loại câu hỏi xuống Backend
      
      const res: any = await QuestionBankService.getQuestions(params.toString());
      bankQuestions.value = res.result || [];
    } catch (error) {
      console.error('Lỗi khi tải kho câu hỏi', error);
      appStore.notifyError('Lỗi khi tải kho câu hỏi');
    } finally {
      isBankLoading.value = false;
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
    currentPathCourses,
    affiliates,



    fetchCourses,
    createCourse,
    fetchLessons,
    createLesson,
    fetchQuiz,
    saveQuizConfig,
    publishCourse,
    updateCourse,
    updateLesson,
    deleteLesson,
    createPath,
    fetchPaths,
    fetchCoursesByPath,
    addCourseToPath,
    fetchAffiliatesWithPaths,
    assignPathToAffiliate,
    bulkAssignPathToAffiliates,
    swapCourseOrderInPath,
    removeCourseFromPath,
    fetchBankQuestions
  };
});