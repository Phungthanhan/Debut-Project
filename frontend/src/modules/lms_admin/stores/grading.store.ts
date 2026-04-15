import { defineStore } from 'pinia';
import { ref } from 'vue';
import { GradingService } from '../services/grading.service';
import type { GradingDetailResponse, PendingAttempt } from '../types/grading.type';
import { ElMessage } from 'element-plus';

export const useGradingStore = defineStore('lmsGrading', () => {
  const pendingAttempts = ref<PendingAttempt[]>([]);
  const selectedAttemptDetail = ref<GradingDetailResponse | null>(null);
  
  const isLoadingList = ref(false);
  const isLoadingDetail = ref(false);
  const isSubmitting = ref(false);

  const fetchPendingAttempts = async () => {
    isLoadingList.value = true;
    selectedAttemptDetail.value = null; // Reset detail khi tải lại list
    try {
      const res = await GradingService.getPendingAttempts();
      if (res.code === 1000) {
        pendingAttempts.value = res.result || [];
      }
    } catch (error) {
      ElMessage.error('Lỗi tải danh sách bài chờ chấm');
    } finally {
      isLoadingList.value = false;
    }
  };

  const fetchAttemptDetail = async (attemptId: number) => {
    isLoadingDetail.value = true;
    try {
      const res = await GradingService.getAttemptDetail(attemptId);
      if (res.code === 1000) {
        selectedAttemptDetail.value = res.result;
      }
    } catch (error) {
      ElMessage.error('Lỗi tải chi tiết bài làm');
      selectedAttemptDetail.value = null;
    } finally {
      isLoadingDetail.value = false;
    }
  };

  const submitGrade = async (attemptId: number, payload: { essayScore: number; feedback: string }) => {
    isSubmitting.value = true;
    try {
      const res = await GradingService.submitGrade(attemptId, payload);
      if (res.code === 1000) {
        ElMessage.success('Đã chốt điểm và gửi kết quả cho học viên!');
        await fetchPendingAttempts(); // Tải lại danh sách
        return true;
      }
      return false;
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Lỗi khi lưu điểm');
      return false;
    } finally {
      isSubmitting.value = false;
    }
  };

  return {
    pendingAttempts, selectedAttemptDetail,
    isLoadingList, isLoadingDetail, isSubmitting,
    fetchPendingAttempts, fetchAttemptDetail, submitGrade
  };
});