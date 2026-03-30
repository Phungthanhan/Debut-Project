<template>
  <div class="page p-4 md:p-8 max-w-[1600px] mx-auto hide-scrollbar">
    <div class="mb-6 flex items-center gap-4">
      <el-button
        circle
        @click="handleBack"
        class="!bg-white hover:!bg-slate-100 border-slate-200 shadow-sm hover-lift"
      >
        <span class="text-xl">←</span>
      </el-button>
      <div>
        <h1 class="text-2xl font-black text-slate-800">
          Đang học: Khóa học ID #{{ courseId }}
        </h1>
        <p class="text-slate-500 text-sm">
          Hoàn thành 100% tiến độ để mở khóa bài kiểm tra năng lực.
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="lg:col-span-2">
        <LessonPlayer
          :lesson="currentLesson"
          @complete="handleManualNext"
          @auto-complete="handleAutoCompleteSilently"
          @auto-next="handleAutoNextStep"
        />
      </div>

      <div>
        <LessonSidebar
          :lessons="store.lessonProgresses"
          :current-lesson="currentLesson"
          @select-lesson="selectLesson"
          @start-quiz="handleStartQuiz"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "../stores/lms-affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";

import LessonPlayer from "../components/LessonPlayer.vue";
import LessonSidebar from "../components/LessonSidebar.vue";

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);

const currentLesson = ref<any>(null);

const selectLesson = (lesson: any) => {
  currentLesson.value = lesson;
};

// 1. TỰ ĐỘNG ĐÁNH DẤU HOÀN THÀNH NGẦM (Khi xem tới 80%)
const handleAutoCompleteSilently = async (lesson: any) => {
  const lessonId = lesson.id || lesson.lesson_id;
  const success = await store.completeLesson(lessonId);

  if (success) {
    const index = store.lessonProgresses.findIndex(
      (l: any) => (l.id || l.lesson_id) === lessonId,
    );
    if (index !== -1) {
      store.lessonProgresses[index].status = "COMPLETED";
    }
  }
};

// 2. TỰ ĐỘNG CHUYỂN BÀI (Chỉ khi Video chạy tới giây cuối cùng - 100%)
const handleAutoNextStep = () => {
  if (!currentLesson.value) return;
  const currentId = currentLesson.value.id || currentLesson.value.lesson_id;
  const currentIndex = store.lessonProgresses.findIndex(
    (l: any) => (l.id || l.lesson_id) === currentId,
  );

  if (currentIndex !== -1 && currentIndex + 1 < store.lessonProgresses.length) {
    ElMessage.success("Đang chuyển sang bài học tiếp theo...");
    setTimeout(() => {
      selectLesson(store.lessonProgresses[currentIndex + 1]);
    }, 1500); // Đợi 1.5s để người dùng kịp nhận ra
  } else if (currentIndex + 1 === store.lessonProgresses.length) {
    ElMessage.success("🎉 Tuyệt vời! Bạn đã hoàn thành tất cả bài giảng!");
  }
};

// 3. KHI HỌC VIÊN CHỦ ĐỘNG BẤM NÚT THỦ CÔNG (Cho Bài đọc/PDF hoặc người nôn nóng)
const handleManualNext = async (lesson: any) => {
  // Nếu vì lý do nào đó mà chưa lưu kịp (dù đã > 80%) thì gọi API chữa cháy
  if (lesson.status !== "COMPLETED") {
    await handleAutoCompleteSilently(lesson);
  }
  // Nhảy bài luôn
  handleAutoNextStep();
};

const handleStartQuiz = () => {
  const hasUnfinished = store.lessonProgresses.some(
    (l: any) => l.status !== "COMPLETED",
  );

  if (hasUnfinished) {
    ElMessageBox.alert(
      "Bạn cần hoàn thành 100% các bài giảng (Video/Bài đọc) trước khi được làm bài kiểm tra.",
      "Chưa đủ điều kiện",
      { type: "warning" },
    );
    return;
  }

  ElMessage.success("Đang chuyển tới phòng thi...");
  router.push(`/portal/lms-courses/${courseId}/quiz`);
};

onMounted(async () => {
  await store.fetchLessonProgress(courseId);

  if (store.lessonProgresses.length > 0) {
    const firstUnfinished =
      store.lessonProgresses.find((l: any) => l.status !== "COMPLETED") ||
      store.lessonProgresses[0];
    selectLesson(firstUnfinished);
  } else {
    ElMessage.warning("Khóa học này chưa có bài giảng nào!");
  }
});

const handleBack = () => {
  /**
   * Giải pháp thông minh:
   * Nếu User đến từ trang "Lộ trình" (Timeline dọc), nó sẽ back về Lộ trình.
   * Nếu User đến từ trang "Danh sách khóa học" (Ô vuông), nó sẽ back về đó.
   */
  router.back(); 
};
</script>

<style scoped>
.hide-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
.hide-scrollbar::-webkit-scrollbar {
  display: none;
}
</style>
