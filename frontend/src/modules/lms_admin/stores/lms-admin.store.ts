import { defineStore } from 'pinia';
import { ref } from 'vue';
import { lmsAdminService, type CourseResponse, type LessonResponse, type CreateCourseRequest, type CreateLessonRequest } from '../services/lms-admin.service';
import { useAppStore } from '@/stores/app.store';

export const useLmsAdminStore = defineStore('lmsAdmin', () => {
  const appStore = useAppStore();
  
  const courses = ref<CourseResponse[]>([]);
  const currentLessons = ref<LessonResponse[]>([]);
  const currentQuiz = ref<any>(null);
  
  const isLoading = ref(false);
  const isSubmitting = ref(false);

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


  return {
    courses,
    currentLessons,
    currentQuiz,
    isLoading,
    isSubmitting,
    fetchCourses,
    createCourse,
    fetchLessons,
    createLesson,
    fetchQuiz,
    saveQuizConfig,
    publishCourse,
    updateCourse,
    updateLesson,
    deleteLesson
  };
});