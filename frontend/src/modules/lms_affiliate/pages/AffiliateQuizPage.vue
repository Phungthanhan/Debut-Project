<template>
  <div class="min-h-screen bg-slate-50 pb-24 font-sans">
    <div
      class="bg-white border-b border-slate-200 shadow-sm sticky top-0 z-50 transition-all duration-300"
      :class="{ 'bg-red-50 border-red-200': isTimeRunningOut }"
    >
      <div class="max-w-4xl mx-auto px-6 py-4 flex items-center justify-between">
        <div class="flex items-center gap-4">
          <el-button circle @click="handleGoBack" class="!bg-slate-100 hover:!bg-slate-200 border-none">
            <span class="text-xl">←</span>
          </el-button>
          <div>
            <h1 class="text-xl font-black text-slate-800">Bài kiểm tra năng lực</h1>
            <p class="text-xs font-bold text-slate-500 uppercase tracking-wider">Khóa học ID #{{ courseId }}</p>
          </div>
        </div>

        <div
          v-if="hasTimeLimit"
          class="flex items-center gap-3 bg-slate-900 text-white px-5 py-2.5 rounded-full shadow-md transition-colors"
          :class="{ '!bg-red-600 animate-pulse shadow-red-500/40': isTimeRunningOut }"
        >
          <span class="text-lg">⏱️</span>
          <span class="text-xl font-mono font-bold tracking-widest">{{ formattedTime }}</span>
        </div>
        <div v-else class="flex items-center gap-2 bg-emerald-100 text-emerald-700 px-4 py-2 rounded-full font-bold text-sm">
          <span>🌟</span> Không giới hạn thời gian
        </div>
      </div>
    </div>

    <div class="max-w-4xl mx-auto px-6 mt-8" v-loading="store.isLoading">
      <div v-if="!store.currentQuiz" class="text-center py-20">
        <el-empty description="Đang tải đề thi..." />
      </div>

      <div v-else class="space-y-8">
        <div
          v-for="(question, qIndex) in store.currentQuiz.questions"
          :key="getQId(question)"
          class="bg-white p-8 rounded-3xl shadow-sm border border-slate-200 transition-all duration-300 relative"
          :class="{ 'border-red-300 bg-red-50/30': showErrors && !isAnswered(question) }"
        >
          <div class="absolute -top-4 -left-4 w-12 h-12 bg-indigo-600 text-white font-black rounded-full flex items-center justify-center border-4 border-slate-50 shadow-md text-lg">
            {{ Number(qIndex) + 1 }}
          </div>

          <div class="absolute top-4 right-4 text-[10px] font-bold uppercase tracking-wider px-2 py-1 rounded bg-slate-100 text-slate-500">
            {{ getType(question) === 'MULTIPLE_CHOICE' ? '☑ Chọn nhiều đáp án' : (getType(question) === 'ESSAY' ? '📝 Tự luận' : '◉ Chọn 1 đáp án') }}
          </div>

          <h3 class="text-lg font-bold text-slate-800 mb-6 mt-2 leading-relaxed ml-4 pr-32 whitespace-pre-line">
            {{ question.content }}
          </h3>

          <div v-if="getType(question) !== 'ESSAY'" class="space-y-3 ml-4">
            <label
              v-for="option in question.options"
              :key="getOptId(option)"
              class="flex items-center p-4 border-2 rounded-xl cursor-pointer transition-all duration-200 group hover:bg-slate-50"
              :class="isOptionSelected(question, option) ? 'border-indigo-600 bg-indigo-50/50 shadow-inner' : 'border-slate-100'"
            >
              <input
                v-if="getType(question) === 'SINGLE_CHOICE'"
                type="radio"
                :name="`question_${getQId(question)}`"
                :value="getOptId(option)"
                v-model="userAnswers[getQId(question)]"
                class="w-5 h-5 text-indigo-600 border-slate-300 focus:ring-indigo-500 cursor-pointer"
              />
              
              <input
                v-else
                type="checkbox"
                :value="getOptId(option)"
                v-model="userAnswers[getQId(question)]"
                class="w-5 h-5 text-indigo-600 border-slate-300 rounded focus:ring-indigo-500 cursor-pointer"
              />

              <span class="ml-4 font-medium text-slate-700 group-hover:text-slate-900 select-none">
                {{ option.content }}
              </span>
            </label>
          </div>

          <div v-else class="ml-4">
            <el-input
              v-model="userAnswers[getQId(question)]"
              type="textarea"
              :rows="5"
              placeholder="Nhập câu trả lời của bạn vào đây..."
              class="custom-essay-input"
              spellcheck="true"
            />
            <p class="text-xs text-slate-400 mt-2 italic flex justify-end">
              Hệ thống tự động lưu nháp
            </p>
          </div>

          <p v-if="showErrors && !isAnswered(question)" class="text-red-500 text-sm font-bold mt-4 ml-4 flex items-center gap-1">
            <span>⚠️</span> Bạn chưa hoàn thành câu hỏi này!
          </p>
        </div>
      </div>
    </div>

    <div v-if="store.currentQuiz" class="fixed bottom-0 left-0 w-full bg-white border-t border-slate-200 p-4 shadow-[0_-10px_20px_rgba(0,0,0,0.03)] z-40">
      <div class="max-w-4xl mx-auto flex items-center justify-between">
        <p class="font-bold text-slate-500">
          Đã làm: <span class="text-indigo-600 text-lg">{{ answeredCount }}</span> / {{ store.currentQuiz.questions?.length || 0 }} câu
        </p>
        <el-button
          type="primary"
          @click="confirmSubmit"
          :loading="store.isSubmitting"
          class="!rounded-2xl !h-14 !px-12 !text-lg !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none hover-lift shadow-xl shadow-indigo-500/30"
        >
          NỘP BÀI NGAY
        </el-button>
      </div>
    </div>

    <el-dialog
      v-model="showResultModal"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      width="450px"
      class="!rounded-3xl !p-0 overflow-hidden text-center custom-result-modal"
    >
      <div class="p-10 flex flex-col items-center">
        
        <div v-if="quizResult?.status === 'PENDING'" class="w-28 h-28 bg-amber-100 rounded-full flex items-center justify-center mb-6 shadow-inner animate-pulse">
          <span class="text-6xl">⏳</span>
        </div>
        <div v-else-if="quizResult?.isPassed || quizResult?.is_passed" class="w-28 h-28 bg-emerald-100 rounded-full flex items-center justify-center mb-6 shadow-inner animate-bounce">
          <span class="text-6xl">🏆</span>
        </div>
        <div v-else class="w-28 h-28 bg-red-100 rounded-full flex items-center justify-center mb-6 shadow-inner">
          <span class="text-6xl">💔</span>
        </div>

        <h2 class="text-3xl font-black text-slate-800 mb-2">
          {{ quizResult?.status === 'PENDING' ? "Đã gửi bài thi!" : ((quizResult?.isPassed || quizResult?.is_passed) ? "Chúc mừng bạn!" : "Rất tiếc...") }}
        </h2>
        
        <p class="text-slate-500 text-base mb-6">
          <span v-if="quizResult?.status === 'PENDING'">
            Bài thi của bạn có câu hỏi tự luận nên đã được chuyển cho chuyên gia chấm điểm. Kết quả sẽ được cập nhật sớm nhất!
          </span>
          <span v-else>
            {{ (quizResult?.isPassed || quizResult?.is_passed) ? "Bạn đã xuất sắc vượt qua bài kiểm tra năng lực." : "Bạn chưa đạt đủ điểm yêu cầu. Hãy ôn tập lại nhé!" }}
          </span>
        </p>

        <div v-if="quizResult?.status !== 'PENDING'" class="bg-slate-50 border-2 border-slate-100 rounded-2xl w-full py-6 mb-8 relative overflow-hidden">
          <p class="text-sm font-bold text-slate-400 uppercase tracking-widest mb-1">Điểm số của bạn</p>
          <p class="text-5xl font-black" :class="(quizResult?.isPassed || quizResult?.is_passed) ? 'text-emerald-500' : 'text-red-500'">
            {{ quizResult?.score }}<span class="text-2xl text-slate-300">%</span>
          </p>
          <div
            class="absolute bottom-0 left-0 h-1.5 transition-all duration-1000"
            :class="(quizResult?.isPassed || quizResult?.is_passed) ? 'bg-emerald-500' : 'bg-red-500'"
            :style="{ width: `${quizResult?.score}%` }"
          ></div>
        </div>

        <el-button
          type="primary"
          @click="handleFinishQuiz"
          class="w-full !rounded-2xl !h-14 !text-lg !font-bold"
          :class="((quizResult?.isPassed || quizResult?.is_passed) || quizResult?.status === 'PENDING') ? '!bg-emerald-600 hover:!bg-emerald-700 !border-none shadow-lg shadow-emerald-500/30' : '!bg-slate-800 hover:!bg-slate-900 !border-none'"
        >
          {{ ((quizResult?.isPassed || quizResult?.is_passed) || quizResult?.status === 'PENDING') ? "Tiếp tục lộ trình" : "Quay lại học bài" }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);

// --- STATES ---
const userAnswers = ref<Record<number, any>>({});
const showErrors = ref(false);
const timeLeft = ref(0);
let timerInterval: any = null;
const showResultModal = ref(false);
const quizResult = ref<any>(null);

// --- HELPERS ---
const getQuizId = (quiz: any) => quiz?.quizId || quiz?.quiz_id || quiz?.id;
const getTimeLimit = (quiz: any) => quiz?.timeLimit || quiz?.time_limit || quiz?.timeLimitMinutes || quiz?.time_limit_minutes || 0;
const getQId = (q: any) => q?.id || q?.question_id || q?.questionId;
const getOptId = (opt: any) => opt?.id || opt?.option_id || opt?.optionId;
const getType = (q: any) => q?.questionType || q?.question_type || 'SINGLE_CHOICE';

// 🌟 SỬA ĐỔI: Kiểm tra xem đã trả lời chưa bao gồm Tự luận
const isAnswered = (question: any) => {
  const ans = userAnswers.value[getQId(question)];
  const type = getType(question);
  
  if (type === 'ESSAY') {
    return ans && typeof ans === 'string' && ans.trim().length > 0;
  }
  if (Array.isArray(ans)) return ans.length > 0;
  return ans !== undefined && ans !== null;
};

const isOptionSelected = (question: any, option: any) => {
  const ans = userAnswers.value[getQId(question)];
  const optId = getOptId(option);
  if (Array.isArray(ans)) return ans.includes(optId);
  return ans === optId;
};

// --- COMPUTED ---
const answeredCount = computed(() => {
  const questions = store.currentQuiz?.questions || [];
  return questions.filter((q: any) => isAnswered(q)).length;
});
const hasTimeLimit = computed(() => getTimeLimit(store.currentQuiz) > 0);
const formattedTime = computed(() => {
  const m = Math.floor(timeLeft.value / 60).toString().padStart(2, "0");
  const s = (timeLeft.value % 60).toString().padStart(2, "0");
  return `${m}:${s}`;
});
const isTimeRunningOut = computed(() => timeLeft.value > 0 && timeLeft.value <= 60);

// --- LOGIC ---
const startTimer = (minutes: number) => {
  if (!minutes || minutes <= 0) return;
  timeLeft.value = minutes * 60;
  timerInterval = setInterval(() => {
    timeLeft.value--;
    if (timeLeft.value <= 0) {
      clearInterval(timerInterval);
      ElMessage.error("Đã hết thời gian! Hệ thống tự động nộp bài...");
      executeSubmit();
    }
  }, 1000);
};

const confirmSubmit = () => {
  const questions = store.currentQuiz?.questions || [];
  if (answeredCount.value < questions.length) {
    showErrors.value = true;
    ElMessageBox.confirm(
      `Bạn mới làm được ${answeredCount.value}/${questions.length} câu. Vẫn muốn nộp bài chứ?`,
      "Chưa hoàn thành",
      { confirmButtonText: "Vẫn nộp", cancelButtonText: "Làm tiếp", type: "warning" }
    ).then(() => executeSubmit()).catch(() => {});
    return;
  }
  ElMessageBox.confirm("Xác nhận nộp bài kiểm tra?", "Nộp bài", {
    confirmButtonText: "Nộp ngay", cancelButtonText: "Hủy", type: "info"
  }).then(() => executeSubmit()).catch(() => {});
};

const executeSubmit = async () => {
  if (timerInterval) clearInterval(timerInterval);

  // 🌟 SỬA ĐỔI: Phân loại dữ liệu trước khi nộp
  const payload = {
    answers: Object.keys(userAnswers.value).map((qIdStr) => {
      const qId = Number(qIdStr);
      const ans = userAnswers.value[qId];
      
      // Tìm câu hỏi tương ứng để biết nó thuộc loại nào
      const question = store.currentQuiz.questions.find((q: any) => getQId(q) === qId);
      const type = getType(question);
      
      if (type === 'ESSAY') {
        return {
          question_id: qId,
          text_answer: ans || "",
          selected_option_ids: [] // Gửi mảng rỗng cho hợp lệ cấu trúc DTO backend
        };
      } else {
        const selectedIds = Array.isArray(ans) ? ans : [ans].filter(Boolean);
        return {
          question_id: qId,
          selected_option_ids: selectedIds
        };
      }
    })
  };

  const realQuizId = getQuizId(store.currentQuiz);
  if (!realQuizId) return ElMessage.error("Lỗi: Không tìm thấy ID bài thi!");

  const result = await store.submitQuiz(realQuizId, payload);
  if (result) {
    quizResult.value = result;
    showResultModal.value = true;
  }
};

const handleGoBack = () => {
  ElMessageBox.confirm(
    "Hành động này sẽ hủy bỏ bài thi hiện tại và tính là một lần làm bài không đạt. Bạn có chắc chắn muốn thoát?", 
    "Cảnh báo nghiêm trọng",
    { confirmButtonText: "Xác nhận thoát", cancelButtonText: "Tiếp tục làm bài", type: "error" } 
  ).then(() => { 
    router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
  }).catch(() => {});
};

const handleFinishQuiz = () => {
  if (quizResult.value?.isPassed || quizResult.value?.is_passed || quizResult.value?.status === 'PENDING') {
    router.push({ name: 'AffiliateCourses' });
  } else {
    router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
  }
};

onMounted(async () => {
  await store.startQuiz(courseId);
  if (store.currentQuiz) {
    // 🌟 SỬA ĐỔI: Khởi tạo dữ liệu đúng định dạng (Mảng/Chuỗi/Null)
    store.currentQuiz.questions.forEach((q: any) => {
      const type = getType(q);
      if (type === 'MULTIPLE_CHOICE') {
        userAnswers.value[getQId(q)] = [];
      } else if (type === 'ESSAY') {
        userAnswers.value[getQId(q)] = "";
      } else {
        userAnswers.value[getQId(q)] = null;
      }
    });

    const limit = getTimeLimit(store.currentQuiz);
    if (limit > 0) startTimer(limit);
  } else {
    router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
  }
});

onBeforeUnmount(() => { if (timerInterval) clearInterval(timerInterval); });
</script>

<style scoped>
/* CSS Tùy chỉnh làm đẹp ô text tự luận */
.custom-essay-input :deep(.el-textarea__inner) {
  @apply text-base font-medium text-slate-700 bg-white border-2 border-slate-200 rounded-xl p-4 shadow-sm transition-all duration-300;
}
.custom-essay-input :deep(.el-textarea__inner:focus) {
  @apply border-indigo-500 ring-4 ring-indigo-500/10;
}

.custom-result-modal :deep(.el-dialog__header) { display: none; }
</style>