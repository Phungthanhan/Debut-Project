import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ElMessage } from 'element-plus';
import LmsService, { type CourseListResponse, type LessonProgressResponse } from '../services/lms.service';

export const useAffiliateLmsStore = defineStore('affiliateLmsStore', () => {
  const courses = ref<CourseListResponse[]>([]);
  const loadingCourses = ref(false);

  const lessons = ref<LessonProgressResponse[]>([]);
  const loadingLessons = ref(false);

  // Lấy danh sách khóa học
  const fetchCourses = async () => {
    loadingCourses.value = true;
    try {
      const res = await LmsService.getCourses();
      if (res.code === 1000) courses.value = res.result;
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi tải danh sách khóa học');
    } finally {
      loadingCourses.value = false;
    }
  };

  // Lấy chi tiết bài giảng của 1 khóa
  const fetchLessons = async (courseId: number) => {
    loadingLessons.value = true;
    try {
      const res = await LmsService.getLessonProgress(courseId);
      if (res.code === 1000) lessons.value = res.result;
    } catch (e: any) {
      ElMessage.error(e.response?.data?.message || 'Lỗi tải bài giảng');
    } finally {
      loadingLessons.value = false;
    }
  };

  // Đánh dấu xong 1 bài
  const completeLesson = async (lessonId: number) => {
    try {
      const res = await LmsService.markLessonComplete(lessonId);
      if (res.code === 1000) {
        // Cập nhật state local
        const lesson = lessons.value.find(l => l.lesson_id === lessonId);
        if (lesson) lesson.status = 'COMPLETED';
        return true;
      }
    } catch (e) {
      ElMessage.error('Không thể lưu tiến độ');
    }
    return false;
  };

  // Tính xem đã học hết video chưa (để mở khóa nút Test)
  const isAllLessonsCompleted = computed(() => {
    if (lessons.value.length === 0) return false;
    return lessons.value.every(l => l.status === 'COMPLETED');
  });

  return {
    courses, loadingCourses, fetchCourses,
    lessons, loadingLessons, fetchLessons, completeLesson, isAllLessonsCompleted
  };
});