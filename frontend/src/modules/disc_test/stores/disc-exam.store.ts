import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ElMessage, ElNotification } from 'element-plus';
import DiscClientService, { type DiscQuestion, type DiscAnswerItem } from '../services/disc.service';

export const useDiscExamStore = defineStore('disc-exam', () => {
  // State
  const sessionId = ref('');
  const questions = ref<DiscQuestion[]>([]);
  const answers = ref<Record<number, DiscAnswerItem>>({}); // Map: questionId -> Answer
  const loading = ref(false);
  const isSaving = ref(false); // Trạng thái đang sync
  const lastSavedTime = ref<Date | null>(null);

  // --- LOCAL STORAGE LOGIC ---
  const getStorageKey = () => `disc_answers_${sessionId.value}`;

  const saveToLocal = () => {
    if (!sessionId.value) return;
    localStorage.setItem(getStorageKey(), JSON.stringify(answers.value));
  };

  const loadFromLocal = () => {
    if (!sessionId.value) return;
    const data = localStorage.getItem(getStorageKey());
    if (data) {
      try {
        const localAnswers = JSON.parse(data);
        // Merge với data hiện tại (Ưu tiên local nếu user refresh trang)
        answers.value = { ...answers.value, ...localAnswers };
      } catch (e) {
        console.error('Lỗi đọc LocalStorage', e);
      }
    }
  };

  const clearLocal = () => {
    if (!sessionId.value) return;
    localStorage.removeItem(getStorageKey());
  };

  // --- ACTIONS ---

  // 1. Khởi tạo bài thi (Gọi khi vào trang)
  const initExam = async (sessId: string) => {
    sessionId.value = sessId;
    loading.value = true;
    try {
      // A. Lấy câu hỏi
      const resQ = await DiscClientService.getSessionQuestions(sessId);
      if (resQ.code === 1000) {
        questions.value = resQ.result || [];
      }

      // B. Khôi phục câu trả lời (Ưu tiên Local -> Nếu không có thì lấy từ Draft Server??)
      // Hiện tại API getQuestions chưa trả về draft, nếu backend hỗ trợ trả về draft trong getSessionDetail thì tốt.
      // Tạm thời ta tin tưởng LocalStorage là mới nhất.
      loadFromLocal();

    } catch (error) {
      ElMessage.error('Không thể tải dữ liệu bài thi.');
    } finally {
      loading.value = false;
    }
  };

  // 2. User chọn đáp án
  const setAnswer = (questionId: number, type: 'most' | 'least', optionId: number) => {
    // Init object nếu chưa có
    if (!answers.value[questionId]) {
      answers.value[questionId] = { 
        question_id: questionId, 
        most_option_id: null, 
        least_option_id: null 
      };
    }

    const currentAns = answers.value[questionId];

    // Logic DISC: 1 Option không thể vừa là Most vừa là Least
    if (type === 'most') {
      currentAns.most_option_id = optionId;
      if (currentAns.least_option_id === optionId) {
        currentAns.least_option_id = null; // Clear least nếu trùng
      }
    } else {
      currentAns.least_option_id = optionId;
      if (currentAns.most_option_id === optionId) {
        currentAns.most_option_id = null; // Clear most nếu trùng
      }
    }

    // Lưu ngay vào LocalStorage
    saveToLocal();
  };

  // 3. Đồng bộ lên Server (Auto-save)
  const syncDraft = async (silent = true) => {
    if (Object.keys(answers.value).length === 0) return;
    
    isSaving.value = true;
    try {
      // Chuyển Map thành Array
      const payload = Object.values(answers.value);
      await DiscClientService.syncDraft(sessionId.value, { answers: payload });
      
      lastSavedTime.value = new Date();
      if (!silent) {
        ElMessage.success('Đã lưu nháp thành công');
      }
    } catch (error) {
      console.error('Sync failed', error);
      if (!silent) ElMessage.warning('Không thể lưu nháp. Kiểm tra kết nối mạng.');
    } finally {
      isSaving.value = false;
    }
  };

  // 4. Nộp bài
  const submitExam = async () => {
    // Validate lần cuối
    const unanswered = questions.value.filter(q => {
      const ans = answers.value[q.id];
      return !ans || !ans.most_option_id || !ans.least_option_id;
    });

    if (unanswered.length > 0) {
      ElMessage.warning(`Bạn còn ${unanswered.length} câu chưa hoàn thành!`);
      return null;
    }

    try {
      const payload = Object.values(answers.value);
      const res = await DiscClientService.submitTest(sessionId.value, { answers: payload });
      console.log("Submit Response:", res);
      if (res.code === 200 || res.code === 1000) { // Hoặc 1000
        clearLocal(); // Xóa cache
        return (res.result as any).result_id;
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || 'Nộp bài thất bại.');
    }
    return null;
  };

  // --- COMPUTED ---
  const progress = computed(() => {
    if (questions.value.length === 0) return 0;
    // Đếm số câu đã trả lời đủ cả Most và Least
    const count = Object.values(answers.value).filter(a => a.most_option_id && a.least_option_id).length;
    return Math.round((count / questions.value.length) * 100);
  });

  return {
    sessionId,
    questions,
    answers,
    loading,
    isSaving,
    lastSavedTime,
    progress,
    initExam,
    setAnswer,
    syncDraft,
    submitExam
  };
});