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
          {{ store.isCoursePassed ? '🎉 Đã hoàn thành khóa học' : (store.isCoursePending ? '⏳ Đang chờ chấm điểm' : 'Đang học: Khóa học ID #' + courseId) }}
          {{
            store.isCoursePassed
              ? "🎉 Đã hoàn thành khóa học"
              : "Đang học: " + courseTitle
          }}
        </h1>
        <p class="text-slate-500 text-sm">
          {{ store.isCoursePassed ? 'Bạn đã vượt qua bài kiểm tra năng lực xuất sắc!' : (store.isCoursePending ? 'Vui lòng chờ chuyên gia trả kết quả.' : 'Hoàn thành 100% tiến độ để mở khóa bài thi.') }}
          {{
            store.isCoursePassed
              ? "Bạn đã vượt qua bài kiểm tra năng lực xuất sắc!"
              : "Hoàn thành 100% tiến độ để mở khóa bài thi."
          }}
        </p>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-8 overflow-hidden">
      <div class="lg:col-span-2 w-full max-w-full min-w-0 flex flex-col">
        <div
          class="w-full break-words whitespace-pre-wrap overflow-hidden bg-white rounded-3xl shadow-sm border border-slate-100"
        >
          <LessonPlayer
            :lesson="currentLesson"
            :completion-condition="courseCompletionCondition"
            @complete="handleManualNext"
            @auto-complete="handleAutoCompleteSilently"
            @auto-next="handleAutoNextStep"
          />
        </div>
      </div>

      <div class="flex flex-col gap-6 w-full min-w-0">

        <div
          v-if="store.isCoursePassed"
          class="bg-white p-8 rounded-3xl shadow-sm border-2 border-emerald-400 order-first text-center relative overflow-hidden"
        >
          <div class="absolute -top-4 -right-4 text-7xl opacity-20">🏆</div>
          <div class="text-5xl mb-4 relative z-10">🎉</div>
          <h3 class="font-black text-emerald-600 text-xl mb-2 relative z-10">
            CHÚC MỪNG BẠN!
          </h3>
          <p class="text-slate-600 text-sm mb-6 relative z-10 font-medium">
            Bạn đã vượt qua bài kiểm tra và hoàn thành xuất sắc khóa học này.
          </p>
          <el-button
            type="success"
            class="w-full !h-12 !rounded-xl !font-bold shadow-lg shadow-emerald-500/30"
            @click="router.push({ name: 'AffiliateCourses' })"
          >
            Học khóa học tiếp theo
          </el-button>
        </div>

        <div
          v-else-if="store.isCoursePending"
          class="bg-white p-8 rounded-3xl shadow-sm border-2 border-amber-400 order-first text-center relative overflow-hidden"
        >
          <div class="absolute -top-4 -right-4 text-7xl opacity-20">⏳</div>
          <div class="text-5xl mb-4 relative z-10">👨‍🏫</div>
          <h3 class="font-black text-amber-600 text-xl mb-2 relative z-10">ĐANG CHỜ CHẤM ĐIỂM</h3>
          <p class="text-slate-600 text-sm mb-6 relative z-10 font-medium">Bài kiểm tra của bạn có chứa câu hỏi tự luận. Chuyên gia đang tiến hành chấm điểm, vui lòng chờ nhé!</p>
          <el-button
            type="warning"
            plain
            class="w-full !h-12 !rounded-xl !font-bold"
            @click="router.push({ name: 'AffiliateCourses' })"
          >
            Quay về danh sách khóa học
          </el-button>
        </div>

        <LessonSidebar
          :lessons="store.lessonProgresses"
          :current-lesson="currentLesson"
          :is-all-completed="isAllCompleted"
          :is-course-passed="store.isCoursePassed"
          :is-course-pending="store.isCoursePending"
          @select-lesson="selectLesson"
          @start-quiz="handleStartQuiz"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useLmsAffiliateStore } from "@/modules/lms_affiliate/stores/lms_affiliate.store";
import { ElMessage, ElMessageBox } from "element-plus";
import LessonPlayer from "../components/LessonPlayer.vue";
import LessonSidebar from "../components/LessonSidebar.vue";

const route = useRoute();
const router = useRouter();
const store = useLmsAffiliateStore();
const courseId = Number(route.params.id);
const currentLesson = ref<any>(null);

// Lấy thông tin chi tiết Khóa học từ Store
const currentCourse = computed(() => {
  return store.myCourses.find((c: any) => c.id === courseId);
});

const courseTitle = computed(() => {
  return currentCourse.value ? currentCourse.value.title : `Khóa học #${courseId}`;
});

// 🌟 ĐÃ THÊM: Computed để lấy điều kiện hoàn thành (Mặc định 90% nếu không tìm thấy)
const courseCompletionCondition = computed(() => {
  if (!currentCourse.value) return 90;
  return currentCourse.value.completionCondition || currentCourse.value.completion_condition || 90;
});

const isAllCompleted = computed(() => {
  if (!store.lessonProgresses || store.lessonProgresses.length === 0)
    return false;
  return store.lessonProgresses.every((l: any) => l.status === "COMPLETED");
});

const selectLesson = (lesson: any) => {
  currentLesson.value = lesson;
};

const handleAutoCompleteSilently = async (lesson: any) => {
  const lessonId = lesson.id || lesson.lesson_id;

  // Chờ Backend lưu thành công rồi mới update UI
  const success = await store.completeLesson(lessonId);
  
  if (success) {
    // 1. Cập nhật Store (Thanh menu bên phải xanh lên)
    const index = store.lessonProgresses.findIndex((l: any) => (l.id || l.lesson_id) === lessonId);
    if (index !== -1) store.lessonProgresses[index].status = "COMPLETED";

    // 2. CẬP NHẬT BIẾN HIỂN THỊ (Nút bấm đổi màu ngay lập tức)
    if (currentLesson.value && (currentLesson.value.id === lessonId || currentLesson.value.lesson_id === lessonId)) {
      currentLesson.value.status = "COMPLETED";
    }
  }
};

const handleAutoNextStep = () => {
  if (!currentLesson.value) return;
  const currentId = currentLesson.value.id || currentLesson.value.lesson_id;
  const currentIndex = store.lessonProgresses.findIndex(
    (l: any) => (l.id || l.lesson_id) === currentId,
  );
  if (currentIndex !== -1 && currentIndex + 1 < store.lessonProgresses.length) {
    ElMessage.success("Chuyển bài tiếp theo...");
    setTimeout(
      () => selectLesson(store.lessonProgresses[currentIndex + 1]),
      1500,
    );
  }
};

const handleManualNext = async (lesson: any) => {
  if (lesson.status !== "COMPLETED") await handleAutoCompleteSilently(lesson);
  handleAutoNextStep();
};

const handleStartQuiz = () => {
  // 🔥 CHẶN ĐỨNG HÀNH VI LÀM LẠI BÀI NẾU ĐANG CHỜ CHẤM
  if (store.isCoursePending) {
    ElMessageBox.alert("Bài kiểm tra của bạn đang được chuyên gia chấm điểm. Vui lòng chờ kết quả nhé!", "Đang chờ duyệt", { type: "info" });
    return;
  }

  if (!isAllCompleted.value) {
    ElMessageBox.alert(
      "Bạn cần học xong 100% video trước.",
      "Chưa đủ điều kiện",
      { type: "warning" },
    );
    return;
  }
  router.push({ name: "AffiliateQuizAttempt", params: { id: courseId } });
};

onMounted(async () => {
  // Nếu load trực tiếp từ URL chưa có data khóa học, thì gọi API lấy về để hiển thị tên & %
  if (store.myCourses.length === 0) {
    await store.fetchCourses();
  }

  await store.fetchLessonProgress(courseId);
  if (store.lessonProgresses && store.lessonProgresses.length > 0) {
    const firstLesson =
      store.lessonProgresses.find((l: any) => l.status !== "COMPLETED") ||
      store.lessonProgresses[0];
    currentLesson.value = { ...firstLesson };
  }
});

const handleBack = () => {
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