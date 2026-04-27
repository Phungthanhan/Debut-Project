<template>
  <div 
    class="min-h-screen bg-slate-50 font-sans relative select-none" 
    @contextmenu.prevent 
    @copy.prevent
  >
    <div v-if="!isQuizStarted" class="fixed inset-0 z-[100] bg-slate-900 flex flex-col items-center justify-center p-6 text-center">
      <div class="bg-white p-10 rounded-3xl max-w-lg shadow-2xl">
        <div class="text-6xl mb-6 animate-bounce">⚠️</div>
        <h2 class="text-2xl font-black text-slate-800 mb-4">Quy chế thi nghiêm ngặt</h2>
        <ul class="text-left text-slate-600 space-y-3 mb-8 font-medium bg-red-50 p-6 rounded-xl border border-red-100">
          <li class="flex gap-2"><span>🚫</span> Không bôi đen, copy hay dùng chuột phải.</li>
          <li class="flex gap-2"><span>🖥️</span> Bắt buộc làm bài trong chế độ <b>Toàn màn hình</b>.</li>
          <li class="flex gap-2 text-red-600 font-bold"><span>🚨</span> Hệ thống sẽ <b>TỰ ĐỘNG HUỶ BÀI (0 điểm)</b> nếu bạn cố tình thoát toàn màn hình hoặc chuyển sang Tab/Ứng dụng khác!</li>
        </ul>
        <el-button 
          type="primary" 
          @click="enterFullscreenAndStart" 
          class="w-full !h-14 !text-lg !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none !rounded-2xl"
          :loading="store.isLoading"
        >
          TÔI ĐÃ HIỂU - BẮT ĐẦU THI
        </el-button>
      </div>
    </div>

    <template v-else>
      <div
        class="bg-white border-b border-slate-200 shadow-sm sticky top-0 z-50 transition-all duration-300 pb-24"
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
            class="flex items-center gap-3 bg-slate-900 text-white px-5 py-2.5 rounded-full shadow-md transition-colors"
            :class="{ '!bg-red-600 animate-pulse shadow-red-500/40': isTimeRunningOut }"
          >
            <span class="text-lg">⏱️</span>
            <span class="text-xl font-mono font-bold tracking-widest">{{ formattedTime }}</span>
          </div>
        </div>
      </div>

      <div class="max-w-4xl mx-auto px-6 mt-8" v-loading="store.isLoading || isAutoSubmitting">
        <div v-if="!store.currentQuiz" class="text-center py-20">
          <el-empty description="Đang tải đề thi..." />
        </div>

        <div v-else class="space-y-8 pb-32" :class="{ 'opacity-50 pointer-events-none': isAutoSubmitting }">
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

            <h3 class="text-lg font-bold text-slate-800 mb-6 mt-2 leading-relaxed ml-4 pr-32 whitespace-pre-line pointer-events-none">
              {{ question.content }}
            </h3>

            <div v-if="getType(question) !== 'ESSAY'" class="space-y-3 ml-4">
              <label
                v-for="option in question.options"
                :key="getOptId(option)"
                class="flex items-center p-4 border-2 rounded-xl cursor-pointer transition-all duration-200 group hover:bg-slate-50"
                :class="isOptionSelected(question, option) ? 'border-indigo-600 bg-indigo-50/50 shadow-inner' : 'border-slate-100'"
              >
                <input v-if="getType(question) === 'SINGLE_CHOICE'" type="radio" :name="`question_${getQId(question)}`" :value="getOptId(option)" v-model="userAnswers[getQId(question)]" class="w-5 h-5 text-indigo-600 border-slate-300 focus:ring-indigo-500 cursor-pointer" />
                <input v-else type="checkbox" :value="getOptId(option)" v-model="userAnswers[getQId(question)]" class="w-5 h-5 text-indigo-600 border-slate-300 rounded focus:ring-indigo-500 cursor-pointer" />
                <span class="ml-4 font-medium text-slate-700 group-hover:text-slate-900">{{ option.content }}</span>
              </label>
            </div>

            <div v-else class="ml-4">
              <el-input 
                v-model="userAnswers[getQId(question)]" 
                type="textarea" :rows="5" 
                placeholder="Nhập câu trả lời của bạn vào đây..." 
                class="custom-essay-input" 
                spellcheck="true" 
              />
              <p class="text-xs font-bold mt-2 flex justify-end" :class="isSavingDraft ? 'text-amber-500' : 'text-emerald-500'">
                {{ isSavingDraft ? '⏳ Đang lưu nháp...' : '✅ Đã lưu nháp cục bộ' }}
              </p>
            </div>

            <p v-if="showErrors && !isAnswered(question)" class="text-red-500 text-sm font-bold mt-4 ml-4 flex items-center gap-1">
              <span>⚠️</span> Bạn chưa hoàn thành câu hỏi này!
            </p>
          </div>
        </div>
      </div>

      <div v-if="store.currentQuiz && !isAutoSubmitting" class="fixed bottom-0 left-0 w-full bg-white border-t border-slate-200 p-4 shadow-[0_-10px_20px_rgba(0,0,0,0.03)] z-40">
        <div class="max-w-4xl mx-auto flex items-center justify-between">
          <p class="font-bold text-slate-500">
            Đã làm: <span class="text-indigo-600 text-lg">{{ answeredCount }}</span> / {{ store.currentQuiz.questions?.length || 0 }} câu
          </p>
          <el-button
            type="primary" @click="confirmSubmit" :loading="store.isSubmitting"
            class="!rounded-2xl !h-14 !px-12 !text-lg !font-black !bg-indigo-600 hover:!bg-indigo-700 !border-none hover-lift shadow-xl shadow-indigo-500/30"
          >
            NỘP BÀI NGAY
          </el-button>
        </div>
      </div>
    </template>

    <el-dialog v-model="showResultModal" :show-close="false" :close-on-click-modal="false" :close-on-press-escape="false" width="450px" class="!rounded-3xl !p-0 overflow-hidden text-center custom-result-modal">
      <div class="p-10 flex flex-col items-center">
        
        <template v-if="quizResult?.status === 'PENDING'">
          <div class="w-28 h-28 bg-amber-100 rounded-full flex items-center justify-center mb-6 shadow-inner animate-pulse"><span class="text-6xl">⏳</span></div>
          <h2 class="text-3xl font-black text-slate-800 mb-2">Đã gửi bài thi!</h2>
          <p class="text-slate-500 text-base mb-8">
            Bài thi của bạn có câu hỏi tự luận nên đã được chuyển cho chuyên gia chấm điểm. Kết quả sẽ được cập nhật sớm nhất!
          </p>
          <el-button type="primary" @click="handleFinishQuiz" class="w-full !rounded-2xl !h-14 !text-lg !font-bold !bg-emerald-600 hover:!bg-emerald-700 !border-none shadow-lg shadow-emerald-500/30">
            Quay về trang chủ
          </el-button>
        </template>

        <template v-else-if="quizResult?.isPassed || quizResult?.is_passed">
          <div class="w-28 h-28 bg-emerald-100 rounded-full flex items-center justify-center mb-6 shadow-inner animate-bounce"><span class="text-6xl">🏆</span></div>
          <h2 class="text-3xl font-black text-slate-800 mb-2">Chúc mừng bạn!</h2>
          <p class="text-slate-500 text-base mb-6">
            Bạn đã xuất sắc đạt yêu cầu và vượt qua bài kiểm tra năng lực.
          </p>
          
          <div class="bg-slate-50 border-2 border-emerald-100 rounded-2xl w-full py-6 mb-8 relative overflow-hidden">
            <p class="text-sm font-bold text-slate-400 uppercase tracking-widest mb-1">Điểm số của bạn</p>
            <p class="text-5xl font-black text-emerald-500">{{ quizResult?.score }}<span class="text-2xl text-slate-300">%</span></p>
            <div class="absolute bottom-0 left-0 h-1.5 bg-emerald-500 transition-all duration-1000" :style="{ width: `${quizResult?.score}%` }"></div>
          </div>

          <el-button type="primary" @click="handleFinishQuiz" class="w-full !rounded-2xl !h-14 !text-lg !font-bold !bg-emerald-600 hover:!bg-emerald-700 !border-none shadow-lg shadow-emerald-500/30">
            Tiếp tục lộ trình
          </el-button>
        </template>

        <template v-else>
          <div class="w-28 h-28 bg-red-100 rounded-full flex items-center justify-center mb-6 shadow-inner"><span class="text-6xl">💔</span></div>
          <h2 class="text-3xl font-black text-slate-800 mb-2">Chưa đạt yêu cầu</h2>
          <p class="text-slate-500 text-base mb-6">
            Rất tiếc, điểm số của bạn chưa đủ để vượt qua bài kiểm tra này. Hãy ôn tập thật kỹ và thử lại nhé!
          </p>
          
          <div class="bg-slate-50 border-2 border-red-100 rounded-2xl w-full py-6 mb-8 relative overflow-hidden">
            <p class="text-sm font-bold text-slate-400 uppercase tracking-widest mb-1">Điểm số của bạn</p>
            <p class="text-5xl font-black text-red-500">{{ quizResult?.score }}<span class="text-2xl text-slate-300">%</span></p>
            <div class="absolute bottom-0 left-0 h-1.5 bg-red-500 transition-all duration-1000" :style="{ width: `${quizResult?.score}%` }"></div>
          </div>

          <el-button type="primary" @click="handleFinishQuiz" class="w-full !rounded-2xl !h-14 !text-lg !font-bold !bg-slate-800 hover:!bg-slate-900 !border-none">
            Quay lại học bài
          </el-button>
        </template>

      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";
import { lmsAffiliateService } from "@/modules/lms_affiliate/services/lms_affiliate.service";

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);

// --- STATES ---
const isQuizStarted = ref(false); 
const isCheatingDetected = ref(false); 
const userAnswers = ref<Record<number, any>>({});
const showErrors = ref(false);
const timeLeft = ref(0);
let timerInterval: any = null;
const showResultModal = ref(false);
const quizResult = ref<any>(null);
const isAutoSubmitting = ref(false);

const isSavingDraft = ref(false);
let draftTimeout: any = null;
const DRAFT_STORAGE_KEY = computed(() => `goalin_quiz_draft_${courseId}`);

// --- HELPERS ---
const getQuizId = (quiz: any) => quiz?.quizId || quiz?.quiz_id || quiz?.id;
const getQId = (q: any) => q?.id || q?.question_id || q?.questionId;
const getOptId = (opt: any) => opt?.id || opt?.option_id || opt?.optionId;
const getType = (q: any) => q?.questionType || q?.question_type || 'SINGLE_CHOICE';

const isAnswered = (question: any) => {
  const ans = userAnswers.value[getQId(question)];
  const type = getType(question);
  if (type === 'ESSAY') return ans && typeof ans === 'string' && ans.trim().length > 0;
  if (Array.isArray(ans)) return ans.length > 0;
  return ans !== undefined && ans !== null;
};

const isOptionSelected = (question: any, option: any) => {
  const ans = userAnswers.value[getQId(question)];
  const optId = getOptId(option);
  if (Array.isArray(ans)) return ans.includes(optId);
  return ans === optId;
};

const answeredCount = computed(() => {
  const questions = store.currentQuiz?.questions || [];
  return questions.filter((q: any) => isAnswered(q)).length;
});

const formattedTime = computed(() => {
  const safeTime = Math.max(0, timeLeft.value);
  const m = Math.floor(safeTime / 60).toString().padStart(2, "0");
  const s = (safeTime % 60).toString().padStart(2, "0");
  return `${m}:${s}`;
});
const isTimeRunningOut = computed(() => timeLeft.value > 0 && timeLeft.value <= 60);

// =======================================================
// 🌟 LOGIC CHỐNG GIAN LẬN (ANTI-CHEAT)
// =======================================================
const enterFullscreenAndStart = async () => {
  try {
    const elem = document.documentElement;
    if (elem.requestFullscreen) {
      await elem.requestFullscreen();
    } else if ((elem as any).webkitRequestFullscreen) { 
      await (elem as any).webkitRequestFullscreen();
    } else if ((elem as any).msRequestFullscreen) { 
      await (elem as any).msRequestFullscreen();
    }
    
    isQuizStarted.value = true;
    
    let remainingSecs = store.currentQuiz.remainingSeconds ?? store.currentQuiz.remaining_seconds;
    if (remainingSecs === undefined || remainingSecs === null) {
        const fallbackMinutes = store.currentQuiz.timeLimit || store.currentQuiz.time_limit || store.currentQuiz.timeLimitMinutes || 60;
        remainingSecs = fallbackMinutes * 60;
    }
    startTimerSeconds(remainingSecs);

  } catch (err) {
    ElMessage.warning("Trình duyệt của bạn đang chặn chế độ toàn màn hình. Vui lòng cấp quyền để thi!");
  }
};

const exitFullscreenSafely = () => {
  if (document.fullscreenElement) {
    if (document.exitFullscreen) {
      document.exitFullscreen().catch(()=>{});
    }
  }
};

const executePunishment = async (reason: string) => {
  if (isCheatingDetected.value || showResultModal.value || !isQuizStarted.value) return;
  isCheatingDetected.value = true;
  isAutoSubmitting.value = true; 

  if (timerInterval) clearInterval(timerInterval);

  ElMessage.error({
    message: `Gian lận: ${reason} Bài thi của bạn đã bị hủy (0 điểm)!`,
    duration: 7000
  });

  localStorage.removeItem(DRAFT_STORAGE_KEY.value);
  const realQuizId = getQuizId(store.currentQuiz);
  
  try {
    if (realQuizId) {
      await lmsAffiliateService.cancelQuizAttempt(realQuizId);
    }
  } catch (error) {}

  exitFullscreenSafely();
  router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
};

const handleVisibilityChange = () => {
  if (document.hidden) {
    executePunishment("Chuyển Tab hoặc thu nhỏ trình duyệt.");
  }
};

const handleFullscreenChange = () => {
  if (!document.fullscreenElement && !showResultModal.value && isQuizStarted.value) {
    executePunishment("Thoát khỏi chế độ toàn màn hình.");
  }
};

// =======================================================
// 🌟 AUTO-SAVE & SUBMIT LOGIC
// =======================================================
const buildPayload = () => {
  return {
    answers: Object.keys(userAnswers.value).map((qIdStr) => {
      const qId = Number(qIdStr);
      const ans = userAnswers.value[qId];
      const question = store.currentQuiz.questions.find((q: any) => Number(getQId(q)) === qId);
      const type = getType(question);
      
      if (type === 'ESSAY') {
        return { question_id: qId, text_answer: ans || "", selected_option_ids: [] };
      } else {
        const selectedIds = Array.isArray(ans) ? ans : [ans].filter(Boolean);
        return { question_id: qId, selected_option_ids: selectedIds };
      }
    })
  };
};

watch(userAnswers, (newAnswers) => {
  if (showResultModal.value || isAutoSubmitting.value || !isQuizStarted.value) return;

  localStorage.setItem(DRAFT_STORAGE_KEY.value, JSON.stringify(newAnswers));

  if (draftTimeout) clearTimeout(draftTimeout);
  isSavingDraft.value = true;

  draftTimeout = setTimeout(async () => {
    try {
      const realQuizId = getQuizId(store.currentQuiz);
      if (realQuizId) {
        await lmsAffiliateService.saveQuizDraft(realQuizId, buildPayload());
      }
    } catch (error) {} finally {
      isSavingDraft.value = false;
    }
  }, 3000);
}, { deep: true });

const startTimerSeconds = (seconds: number) => {
  timeLeft.value = seconds;
  if (timeLeft.value <= 0) {
    forceSubmitDueToTimeout();
    return;
  }
  timerInterval = setInterval(() => {
    timeLeft.value--;
    if (timeLeft.value <= 0) {
      clearInterval(timerInterval);
      forceSubmitDueToTimeout();
    }
  }, 1000);
};

const forceSubmitDueToTimeout = () => {
  if (isAutoSubmitting.value || showResultModal.value) return;
  isAutoSubmitting.value = true; 
  ElMessage.error({ message: "Đã hết thời gian làm bài! Hệ thống đang tự động thu bài...", duration: 5000 });
  executeSubmit();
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

  const realQuizId = getQuizId(store.currentQuiz);
  if (!realQuizId) {
    isAutoSubmitting.value = false;
    return ElMessage.error("Lỗi: Không tìm thấy ID bài thi!");
  }

  const result = await store.submitQuiz(realQuizId, buildPayload());
  if (result) {
    localStorage.removeItem(DRAFT_STORAGE_KEY.value); 
    quizResult.value = result;
    showResultModal.value = true;
    exitFullscreenSafely();
  }
  isAutoSubmitting.value = false;
};

const handleGoBack = () => {
  ElMessageBox.confirm(
    "Hành động này sẽ hủy bỏ bài thi hiện tại. Lần làm bài này sẽ bị đánh trượt (0 điểm). Bạn có chắc chắn muốn thoát?", 
    "Cảnh báo nghiêm trọng",
    { confirmButtonText: "Xác nhận thoát & Hủy bài", cancelButtonText: "Tiếp tục làm bài", type: "error" } 
  ).then(async () => { 
    isCheatingDetected.value = true; 
    localStorage.removeItem(DRAFT_STORAGE_KEY.value);
    const realQuizId = getQuizId(store.currentQuiz);
    if (realQuizId) {
      try { await lmsAffiliateService.cancelQuizAttempt(realQuizId); } catch (error) {}
    }
    exitFullscreenSafely();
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
  document.addEventListener("visibilitychange", handleVisibilityChange);
  document.addEventListener("fullscreenchange", handleFullscreenChange);
  document.addEventListener("webkitfullscreenchange", handleFullscreenChange);
  document.addEventListener("mozfullscreenchange", handleFullscreenChange);
  document.addEventListener("MSFullscreenChange", handleFullscreenChange);

  await store.startQuiz(courseId);
  if (store.currentQuiz) {
    const savedDraft = localStorage.getItem(DRAFT_STORAGE_KEY.value);
    let draftData = null;
    if (savedDraft) {
      try { draftData = JSON.parse(savedDraft); } catch (e) { draftData = null; }
    }

    store.currentQuiz.questions.forEach((q: any) => {
      const qId = getQId(q);
      if (draftData && draftData[qId] !== undefined) {
        userAnswers.value[qId] = draftData[qId];
      } else {
        const type = getType(q);
        if (type === 'MULTIPLE_CHOICE') userAnswers.value[qId] = [];
        else if (type === 'ESSAY') userAnswers.value[qId] = "";
        else userAnswers.value[qId] = null;
      }
    });

    if (savedDraft) {
      ElMessage.success("Đã khôi phục câu trả lời bạn đang làm dở trước đó!");
    }
  } else {
    router.push({ name: 'AffiliateCourseDetail', params: { id: courseId } });
  }
});

onBeforeUnmount(() => { 
  if (timerInterval) clearInterval(timerInterval); 
  if (draftTimeout) clearTimeout(draftTimeout);

  document.removeEventListener("visibilitychange", handleVisibilityChange);
  document.removeEventListener("fullscreenchange", handleFullscreenChange);
  document.removeEventListener("webkitfullscreenchange", handleFullscreenChange);
  document.removeEventListener("mozfullscreenchange", handleFullscreenChange);
  document.removeEventListener("MSFullscreenChange", handleFullscreenChange);
  
  exitFullscreenSafely();
});
</script>

<style scoped>
.select-none {
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
}

.custom-essay-input :deep(.el-textarea__inner) {
  user-select: auto; 
  -webkit-user-select: auto;
  @apply text-base font-medium text-slate-700 bg-white border-2 border-slate-200 rounded-xl p-4 shadow-sm transition-all duration-300;
}
.custom-essay-input :deep(.el-textarea__inner:focus) {
  @apply border-indigo-500 ring-4 ring-indigo-500/10;
}
.custom-result-modal :deep(.el-dialog__header) { display: none; }
</style>