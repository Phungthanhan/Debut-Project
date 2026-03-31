<template>
  <div
    class="bg-white border border-slate-100 shadow-sm rounded-3xl h-[calc(100vh-140px)] flex flex-col overflow-hidden sticky top-6"
  >
    <div class="p-6 border-b border-slate-100 bg-slate-50/50">
      <h3 class="font-black text-slate-800 text-xl flex items-center gap-2">
        <span>📚</span> Nội dung khóa học
      </h3>
      <el-progress
        :percentage="courseProgress"
        :stroke-width="8"
        status="success"
        class="mt-4"
      >
        <span class="text-xs font-bold text-slate-500"
          >{{ courseProgress }}%</span
        >
      </el-progress>
    </div>

    <div class="flex-1 overflow-y-auto p-4 space-y-3 custom-scrollbar">
      <div
        v-for="(lesson, index) in lessons"
        :key="getLId(lesson)"
        @click="onSelectLesson(lesson, index)"
        class="p-4 rounded-2xl border-2 transition-all duration-300 flex items-center gap-4 group"
        :class="[
          !isUnlocked(index)
            ? 'opacity-50 cursor-not-allowed bg-slate-50'
            : 'cursor-pointer hover:bg-slate-50',
          getLId(currentLesson) === getLId(lesson)
            ? 'border-indigo-500 bg-indigo-50/50 shadow-sm'
            : 'border-transparent hover:border-indigo-200',
        ]"
      >
        <div
          class="w-12 h-12 rounded-full flex items-center justify-center shrink-0 shadow-sm transition-colors"
          :class="[
            lesson.status === 'COMPLETED'
              ? 'bg-emerald-100 text-emerald-600'
              : !isUnlocked(index)
                ? 'bg-slate-200 text-slate-400'
                : getLId(currentLesson) === getLId(lesson)
                  ? 'bg-indigo-600 text-white'
                  : 'bg-slate-100 text-slate-500',
          ]"
        >
          <span v-if="!isUnlocked(index)" class="text-xl">🔒</span>
          <span v-else-if="lesson.status === 'COMPLETED'" class="text-xl"
            >✓</span
          >
          <span
            v-else-if="getLId(currentLesson) === getLId(lesson)"
            class="text-xl animate-pulse"
            >▶</span
          >
          <span v-else-if="getType(lesson) === 'ARTICLE'" class="text-lg"
            >📝</span
          >
          <span v-else-if="getType(lesson) === 'PDF'" class="text-lg">📄</span>
          <span v-else class="text-lg">📺</span>
        </div>

        <div class="flex-1">
          <h4
            class="text-sm font-bold line-clamp-2 leading-snug"
            :class="
              getLId(currentLesson) === getLId(lesson)
                ? 'text-indigo-700'
                : 'text-slate-700'
            "
          >
            Bài {{ index + 1 }}:
            {{
              lesson.title ||
              lesson.name ||
              lesson.lesson_name ||
              "Bài học không tên"
            }}
          </h4>
          <p
            class="text-xs font-medium mt-1.5"
            :class="
              lesson.status === 'COMPLETED'
                ? 'text-emerald-500'
                : 'text-slate-400'
            "
          >
            {{
              !isUnlocked(index)
                ? "Chưa mở khóa"
                : lesson.status === "COMPLETED"
                  ? "Đã hoàn thành"
                  : "Đang học"
            }}
          </p>
        </div>
      </div>
    </div>

    <div class="p-5 border-t border-slate-100 bg-slate-50">
      <el-button
        type="primary"
        :disabled="!isAllCompleted"
        class="w-full !rounded-2xl !h-14 !font-black !text-base !border-none transition-all duration-300"
        :class="[
          !isAllCompleted
            ? '!bg-slate-200 !text-slate-400 cursor-not-allowed shadow-none'
            : '',
          isAllCompleted && !isCoursePassed
            ? '!bg-indigo-600 hover-lift shadow-lg shadow-indigo-500/30 text-white'
            : '',
          isAllCompleted && isCoursePassed
            ? '!bg-emerald-500 hover:!bg-emerald-600 shadow-lg shadow-emerald-500/30 text-white'
            : '',
        ]"
        @click="$emit('start-quiz')"
      >
        <span v-if="!isAllCompleted" class="flex items-center gap-2 text-sm">
          <span class="text-lg">🔒</span> Chưa đủ điều kiện
        </span>

        <span v-else-if="!isCoursePassed">🎯 LÀM BÀI KIỂM TRA</span>

        <span v-else class="flex items-center gap-2">
          <span class="text-xl">🔄</span> THI LẠI (ÔN TẬP)
        </span>
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";

const props = defineProps<{
  lessons: any[];
  currentLesson: any;
  isAllCompleted: boolean;
  isCoursePassed: boolean;
}>();
const emit = defineEmits(["select-lesson", "start-quiz"]);

const getLId = (l: any) => l?.id || l?.lesson_id || l?.lessonId;
const getType = (l: any) => l?.content_type || l?.contentType || "VIDEO";

const isUnlocked = (index: number) => {
  if (index === 0) return true;
  const prevLesson = props.lessons[index - 1];
  return prevLesson?.status === "COMPLETED";
};

const onSelectLesson = (lesson: any, index: number) => {
  if (isUnlocked(index)) {
    emit("select-lesson", lesson);
  }
};

const courseProgress = computed(() => {
  if (!props.lessons.length) return 0;
  const completed = props.lessons.filter(
    (l: any) => l.status === "COMPLETED",
  ).length;
  return Math.round((completed / props.lessons.length) * 100);
});
</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background-color: #cbd5e1;
  border-radius: 10px;
}
</style>
