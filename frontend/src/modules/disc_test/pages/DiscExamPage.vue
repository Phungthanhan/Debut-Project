<script setup lang="ts">
import { onMounted, onUnmounted, computed, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useDiscExamStore } from "../stores/disc-exam.store";
import DiscSingleQuestion from "./components/DiscSingleQuestion.vue";
import { Loading, Back, Right, Finished } from "@element-plus/icons-vue";
import { ElMessageBox, ElMessage } from "element-plus";

const route = useRoute();
const router = useRouter();
const store = useDiscExamStore();
const sessionId = route.params.sessionId as string;

const currentIndex = ref(0);
const direction = ref("next");

const currentQuestion = computed(() => store.questions[currentIndex.value]);
const isLastQuestion = computed(
  () => currentIndex.value === store.questions.length - 1,
);
const isFirstQuestion = computed(() => currentIndex.value === 0);

const visualProgress = computed(() => {
  if (!store.questions.length) return 0;
  const question = currentQuestion.value;
  if (!question) return 0;
  const currentAnswer = store.answers[question.id];
  const isCurrentFinished =
    currentAnswer?.most_option_id && currentAnswer?.least_option_id;

  return Math.round(
    ((currentIndex.value + (isCurrentFinished ? 1 : 0)) /
      store.questions.length) *
      100,
  );
});

let autoSaveInterval: any = null;

onMounted(async () => {
  if (!sessionId) {
    router.push("/disc/library");
    return;
  }
  await store.initExam(sessionId);

  const firstUnansweredIdx = store.questions.findIndex((q) => {
    const ans = store.answers[q.id];
    return !ans || !ans.most_option_id || !ans.least_option_id;
  });
  if (firstUnansweredIdx !== -1) currentIndex.value = firstUnansweredIdx;

  autoSaveInterval = setInterval(() => store.syncDraft(true), 5000);
});

onUnmounted(() => {
  if (autoSaveInterval) clearInterval(autoSaveInterval);
});

const isCurrentQuestionCompleted = computed(() => {
  const question = currentQuestion.value;
  if (!question) return false;

  const ans = store.answers[question.id];
  return !!(ans && ans.most_option_id && ans.least_option_id);
});

const nextQuestion = () => {
  if (!isCurrentQuestionCompleted.value) {
    ElMessage.warning(
      "Vui lòng chọn đủ 2 loại đáp án (Giống tôi nhất và Khác tôi nhất) trước khi qua câu tiếp theo!",
    );
    return;
  }

  if (isLastQuestion.value) return;
  direction.value = "next";
  currentIndex.value++;
  scrollToTop();
};

const prevQuestion = () => {
  if (isFirstQuestion.value) return;
  direction.value = "prev";
  currentIndex.value--;
  scrollToTop();
};

const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: "smooth" });
};

// ==========================================
// [FIX LỖI SPAM THÔNG BÁO] Thêm cờ chống dội
// ==========================================
let isNotifying = false;

const handleAutoNext = () => {
  if (!isLastQuestion.value) {
    nextQuestion();
  } else {
    // Nếu đang hiện thông báo rồi thì bỏ qua
    if (isNotifying) return;

    isNotifying = true;
    ElMessage.success("Đã hoàn thành câu cuối cùng!");

    // Mở khóa cờ sau 2 giây (đủ thời gian để toast biến mất)
    setTimeout(() => {
      isNotifying = false;
    }, 2000);
  }
};

const handleSubmit = async () => {
  if (store.progress < 100) {
    ElMessage.warning("Bạn vẫn còn câu hỏi chưa hoàn thành.");
    return;
  }

  try {
    await ElMessageBox.confirm("Bạn có chắc chắn muốn nộp bài?", "Xác nhận", {
      confirmButtonText: "Nộp bài",
      cancelButtonText: "Hủy",
      type: "info",
    });
    const resultId = await store.submitExam();
    if (resultId) router.push({ name: "DiscResult", params: { id: resultId } });
  } catch (e) {}
};
</script>

<template>
  <div class="min-h-screen bg-gray-50 flex flex-col font-sans text-gray-600">
    <div
      class="sticky top-0 z-50 bg-white/80 backdrop-blur-md shadow-sm border-b border-gray-100 transition-all"
    >
      <div
        class="max-w-3xl mx-auto px-4 h-16 flex items-center justify-between"
      >
        <el-button
          circle
          plain
          :icon="Back"
          @click="prevQuestion"
          :disabled="isFirstQuestion"
        />

        <div class="flex-grow mx-6 max-w-md">
          <div
            class="flex justify-between text-[10px] uppercase font-bold text-gray-400 mb-1 tracking-wider"
          >
            <span>Progress</span>
            <span>{{ Math.round(store.progress) }}%</span>
          </div>
          <el-progress
            :percentage="visualProgress"
            :show-text="false"
            :stroke-width="6"
            status="success"
            class="!m-0"
          />
        </div>

        <el-button
          v-if="!isLastQuestion"
          circle
          type="primary"
          plain
          :icon="Right"
          @click="nextQuestion"
        />
        <el-button v-else type="primary" :icon="Finished" @click="handleSubmit">
          Nộp
        </el-button>
      </div>
    </div>

    <div class="flex-grow flex flex-col justify-center py-10 px-4">
      <div v-if="store.loading" class="max-w-2xl mx-auto w-full">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else class="w-full max-w-4xl mx-auto relative min-h-[400px]">
        <Transition
          :name="direction === 'next' ? 'slide-left' : 'slide-right'"
          mode="out-in"
        >
          <div :key="currentIndex" class="w-full">
            <DiscSingleQuestion
              v-if="currentQuestion"
              :question="currentQuestion"
              :index="currentIndex"
              :total="store.questions.length"
              :model-value="store.answers[currentQuestion!.id]"
              @update:most="
                (optId) => store.setAnswer(currentQuestion!.id, 'most', optId)
              "
              @update:least="
                (optId) => store.setAnswer(currentQuestion!.id, 'least', optId)
              "
              @completed="handleAutoNext"
            />
          </div>
        </Transition>
      </div>
    </div>

    <div
      class="fixed bottom-4 right-4 text-xs text-gray-300 bg-white/90 px-3 py-1 rounded-full shadow-sm border pointer-events-none"
    >
      <span v-if="store.isSaving"
        ><el-icon class="is-loading mr-1"><Loading /></el-icon> Saving...</span
      >
      <span v-else>Saved</span>
    </div>
  </div>
</template>

<style scoped>
.slide-left-enter-active,
.slide-left-leave-active,
.slide-right-enter-active,
.slide-right-leave-active {
  transition: all 0.3s ease-out;
}

.slide-left-enter-from {
  opacity: 0;
  transform: translateX(30px);
}
.slide-left-leave-to {
  opacity: 0;
  transform: translateX(-30px);
}

.slide-right-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}
.slide-right-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>
