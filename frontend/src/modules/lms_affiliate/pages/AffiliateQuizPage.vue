<template>
  <div class="min-h-screen bg-slate-50 pb-24 font-sans">
    <div
      class="bg-white border-b border-slate-200 shadow-sm sticky top-0 z-50 transition-all duration-300"
      :class="{ 'bg-red-50 border-red-200': isTimeRunningOut }"
    >
      <div
        class="max-w-4xl mx-auto px-6 py-4 flex items-center justify-between"
      >
        <div class="flex items-center gap-4">
          <el-button
            circle
            @click="handleGoBack"
            class="!bg-slate-100 hover:!bg-slate-200 border-none"
          >
            <span class="text-xl">←</span>
          </el-button>
          <div>
            <h1 class="text-xl font-black text-slate-800">
              Bài kiểm tra năng lực
            </h1>
            <p
              class="text-xs font-bold text-slate-500 uppercase tracking-wider"
            >
              Khóa học ID #{{ courseId }}
            </p>
          </div>
        </div>

        <div
          v-if="hasTimeLimit"
          class="flex items-center gap-3 bg-slate-900 text-white px-5 py-2.5 rounded-full shadow-md transition-colors"
          :class="{
            '!bg-red-600 animate-pulse shadow-red-500/40': isTimeRunningOut,
          }"
        >
          <span class="text-lg">⏱️</span>
          <span class="text-xl font-mono font-bold tracking-widest">{{
            formattedTime
          }}</span>
        </div>
        <div
          v-else
          class="flex items-center gap-2 bg-emerald-100 text-emerald-700 px-4 py-2 rounded-full font-bold text-sm"
        >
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
          :class="{
            'border-red-300 bg-red-50/30':
              showErrors && !userAnswers[getQId(question)],
          }"
        >
          <div
            class="absolute -top-4 -left-4 w-12 h-12 bg-indigo-600 text-white font-black rounded-full flex items-center justify-center border-4 border-slate-50 shadow-md text-lg"
          >
            {{ qIndex + 1 }}
          </div>

          <h3
            class="text-lg font-bold text-slate-800 mb-6 mt-2 leading-relaxed ml-4"
          >
            {{ question.content }}
          </h3>

          <div class="space-y-3 ml-4">
            <label
              v-for="option in question.options"
              :key="getOptId(option)"
              class="flex items-center p-4 border-2 rounded-xl cursor-pointer transition-all duration-200 group hover:bg-slate-50"
              :class="
                userAnswers[getQId(question)] === getOptId(option)
                  ? 'border-indigo-600 bg-indigo-50/50 shadow-inner'
                  : 'border-slate-100'
              "
            >
              <input
                type="radio"
                :name="`question_${getQId(question)}`"
                :value="getOptId(option)"
                v-model="userAnswers[getQId(question)]"
                class="w-5 h-5 text-indigo-600 border-slate-300 focus:ring-indigo-500 cursor-pointer"
              />
              <span
                class="ml-4 font-medium text-slate-700 group-hover:text-slate-900 select-none"
              >
                {{ option.content }}
              </span>
            </label>
          </div>

          <p
            v-if="showErrors && !userAnswers[getQId(question)]"
            class="text-red-500 text-sm font-bold mt-4 ml-4 flex items-center gap-1"
          >
            <span>⚠️</span> Bạn chưa chọn đáp án cho câu này!
          </p>
        </div>
      </div>
    </div>

    <div
      v-if="store.currentQuiz"
      class="fixed bottom-0 left-0 w-full bg-white border-t border-slate-200 p-4 shadow-[0_-10px_20px_rgba(0,0,0,0.03)] z-40"
    >
      <div class="max-w-4xl mx-auto flex items-center justify-between">
        <p class="font-bold text-slate-500">
          Đã làm:
          <span class="text-indigo-600 text-lg">{{ answeredCount }}</span> /
          {{ store.currentQuiz.questions?.length || 0 }} câu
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
      class="!rounded-3xl !p-0 overflow-hidden text-center"
    >
      <div class="p-10 flex flex-col items-center">
        <div
          v-if="quizResult?.isPassed || quizResult?.is_passed"
          class="w-28 h-28 bg-emerald-100 rounded-full flex items-center justify-center mb-6 shadow-inner animate-bounce"
        >
          <span class="text-6xl">🏆</span>
        </div>
        <div
          v-else
          class="w-28 h-28 bg-red-100 rounded-full flex items-center justify-center mb-6 shadow-inner"
        >
          <span class="text-6xl">💔</span>
        </div>

        <h2 class="text-3xl font-black text-slate-800 mb-2">
          {{
            quizResult?.isPassed || quizResult?.is_passed
              ? "Chúc mừng bạn!"
              : "Rất tiếc..."
          }}
        </h2>

        <p class="text-slate-500 text-base mb-6">
          {{
            quizResult?.isPassed || quizResult?.is_passed
              ? "Bạn đã xuất sắc vượt qua bài kiểm tra năng lực."
              : "Bạn chưa đạt đủ điểm yêu cầu. Hãy ôn tập lại nhé!"
          }}
        </p>

        <div
          class="bg-slate-50 border-2 border-slate-100 rounded-2xl w-full py-6 mb-8 relative overflow-hidden"
        >
          <p
            class="text-sm font-bold text-slate-400 uppercase tracking-widest mb-1"
          >
            Điểm số của bạn
          </p>
          <p
            class="text-5xl font-black"
            :class="
              quizResult?.isPassed || quizResult?.is_passed
                ? 'text-emerald-500'
                : 'text-red-500'
            "
          >
            {{ quizResult?.score
            }}<span class="text-2xl text-slate-300">%</span>
          </p>
          <div
            class="absolute bottom-0 left-0 h-1.5 transition-all duration-1000"
            :class="
              quizResult?.isPassed || quizResult?.is_passed
                ? 'bg-emerald-500'
                : 'bg-red-500'
            "
            :style="{ width: `${quizResult?.score}%` }"
          ></div>
        </div>

        <el-button
          type="primary"
          @click="router.push(`/portal/lms-courses/${courseId}/lessons`)"
          class="w-full !rounded-2xl !h-14 !text-lg !font-bold"
          :class="
            quizResult?.isPassed || quizResult?.is_passed
              ? '!bg-emerald-600 hover:!bg-emerald-700 !border-none shadow-lg shadow-emerald-500/30'
              : '!bg-slate-800 hover:!bg-slate-900 !border-none'
          "
        >
          {{
            quizResult?.isPassed || quizResult?.is_passed
              ? "Tiếp tục lộ trình"
              : "Quay lại học bài"
          }}
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "../stores/lms-affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();

const courseId = Number(route.params.id);

// --- STATES ---
const userAnswers = ref<Record<number, number>>({});
const showErrors = ref(false);

const timeLeft = ref(0);
let timerInterval: any = null;

const showResultModal = ref(false);
const quizResult = ref<any>(null);

// 🔥 CÁC HÀM TRỢ THỦ CHỐNG LỖI UNDEFINED CỦA JSON SPRING BOOT
const getQuizId = (quiz: any) => quiz?.quizId || quiz?.quiz_id || quiz?.id;
const getTimeLimit = (quiz: any) =>
  quiz?.timeLimit ||
  quiz?.time_limit ||
  quiz?.timeLimitMinutes ||
  quiz?.time_limit_minutes ||
  0;
const getQId = (q: any) => q?.id || q?.question_id || q?.questionId;
const getOptId = (opt: any) => opt?.id || opt?.option_id || opt?.optionId;

// --- COMPUTED ---
const answeredCount = computed(() => Object.keys(userAnswers.value).length);
const hasTimeLimit = computed(() => getTimeLimit(store.currentQuiz) > 0);

const formattedTime = computed(() => {
  const m = Math.floor(timeLeft.value / 60)
    .toString()
    .padStart(2, "0");
  const s = (timeLeft.value % 60).toString().padStart(2, "0");
  return `${m}:${s}`;
});

const isTimeRunningOut = computed(
  () => timeLeft.value > 0 && timeLeft.value <= 60,
);

// --- LOGIC ĐỒNG HỒ ---
const startTimer = (minutes: number) => {
  if (!minutes || minutes <= 0) return;

  timeLeft.value = minutes * 60;
  timerInterval = setInterval(() => {
    timeLeft.value--;
    if (timeLeft.value <= 0) {
      clearInterval(timerInterval);
      ElMessage.error(
        "Đã hết thời gian làm bài! Hệ thống đang tự động nộp bài...",
      );
      executeSubmit();
    }
  }, 1000);
};

// --- LOGIC NỘP BÀI ---
const confirmSubmit = () => {
  const questions = store.currentQuiz?.questions || [];

  if (answeredCount.value < questions.length) {
    showErrors.value = true;
    ElMessageBox.confirm(
      `Bạn mới làm được ${answeredCount.value}/${questions.length} câu. Bạn có chắc chắn muốn nộp bài không?`,
      "Chưa hoàn thành",
      {
        confirmButtonText: "Vẫn nộp bài",
        cancelButtonText: "Quay lại làm tiếp",
        type: "warning",
      },
    )
      .then(() => executeSubmit())
      .catch(() => {});
    return;
  }

  ElMessageBox.confirm(
    "Bạn đã kiểm tra kỹ đáp án và muốn nộp bài chứ?",
    "Xác nhận nộp bài",
    {
      confirmButtonText: "Nộp bài ngay",
      cancelButtonText: "Hủy",
      type: "info",
    },
  )
    .then(() => executeSubmit())
    .catch(() => {});
};

const executeSubmit = async () => {
  if (timerInterval) clearInterval(timerInterval);

  // Format payload chuẩn bị gửi đi
  const payload = {
    answers: Object.keys(userAnswers.value).map((qId) => ({
      question_id: Number(qId),
      selected_option_id: userAnswers.value[Number(qId)],
    })),
  };

  // 🔥 DÙNG HÀM TRỢ THỦ ĐỂ LẤY ĐÚNG ID
  const realQuizId = getQuizId(store.currentQuiz);

  if (!realQuizId) {
    ElMessage.error("Lỗi hệ thống: Không tìm thấy ID bài thi!");
    return;
  }

  const result = await store.submitQuiz(realQuizId, payload);

  if (result) {
    quizResult.value = result;
    showResultModal.value = true;
  }
};

// --- XỬ LÝ NÚT QUAY LẠI ---
const handleGoBack = () => {
  ElMessageBox.confirm(
    "Nếu bạn thoát bây giờ, bài làm sẽ không được lưu. Bạn có chắc chắn muốn thoát?",
    "Cảnh báo thoát",
    { confirmButtonText: "Thoát", cancelButtonText: "Ở lại", type: "danger" },
  )
    .then(() => {
      router.push(`/portal/lms-courses/${courseId}/lessons`);
    })
    .catch(() => {});
};

// --- LIFECYCLE ---
onMounted(async () => {
  const success = await store.startQuiz(courseId);
  if (success && store.currentQuiz) {
    const limit = getTimeLimit(store.currentQuiz);
    if (limit > 0) {
      startTimer(limit);
    }
  } else {
    router.push(`/portal/lms-courses/${courseId}/lessons`);
  }
});

onBeforeUnmount(() => {
  if (timerInterval) clearInterval(timerInterval);
});
</script>
