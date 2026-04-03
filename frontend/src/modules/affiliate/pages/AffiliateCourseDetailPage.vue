<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen">
    <div class="mb-4 inline-flex items-center gap-2 text-sm text-gray-500 cursor-pointer hover:text-indigo-600" @click="$router.push({ name: 'AffiliateCourses' })"> 
      <el-icon><Back /></el-icon> Quay lại danh sách
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6" v-loading="lmsStore.loadingLessons">

      <div class="lg:col-span-2 space-y-4">
        <div class="bg-black w-full rounded-xl overflow-hidden aspect-video relative flex items-center justify-center shadow-lg">
          <iframe v-if="currentLesson?.video_url" class="w-full h-full" :src="getEmbedUrl(currentLesson.video_url)"
            frameborder="0" allowfullscreen>
          </iframe>
          <div v-else class="text-white flex flex-col items-center">
            <el-icon class="text-6xl text-gray-600 mb-2"><VideoPlay /></el-icon>
            <p>Vui lòng chọn bài giảng bên phải</p>
          </div>
        </div>

        <div class="bg-white p-6 rounded-xl border border-gray-100 flex justify-between items-center shadow-sm">
          <div>
            <h2 class="text-xl font-bold text-gray-800">{{ currentLesson?.title || 'Đang học' }}</h2>
            <p class="text-sm text-gray-500 mt-1">Hãy xem hết video để nắm vững kiến thức nhé.</p>
          </div>
          <el-button v-if="currentLesson && currentLesson.status !== 'COMPLETED'" type="success" size="large"
            @click="handleCompleteLesson">
            <el-icon class="mr-2"><Check /></el-icon> Đã hiểu & Hoàn thành
          </el-button>
          <el-button v-else-if="currentLesson" type="success" plain disabled size="large">
            <el-icon class="mr-2"><CircleCheckFilled /></el-icon> Đã hoàn thành
          </el-button>
        </div>
      </div>

      <div class="flex flex-col gap-4">
        <div class="bg-white rounded-xl border border-gray-100 shadow-sm overflow-hidden flex-1">
          <div class="bg-gray-50 px-4 py-3 border-b border-gray-100 font-bold text-gray-700 flex justify-between items-center">
            <span>Danh sách bài giảng</span>
            <el-tag size="small" type="info">{{ lmsStore.lessons.filter(l => l.status === 'COMPLETED').length }}/{{ lmsStore.lessons.length }}</el-tag>
          </div>
          <div class="max-h-[500px] overflow-y-auto">
            <div v-for="(lesson, index) in lmsStore.lessons" :key="lesson.lesson_id"
              class="p-4 border-b border-gray-50 cursor-pointer hover:bg-indigo-50 transition-colors flex items-center justify-between"
              :class="{ 'bg-indigo-50 border-l-4 border-l-indigo-500': currentLesson?.lesson_id === lesson.lesson_id }"
              @click="currentLesson = lesson">
              <div class="flex items-center gap-3">
                <div class="w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold"
                  :class="lesson.status === 'COMPLETED' ? 'bg-green-100 text-green-600' : 'bg-gray-100 text-gray-500'">
                  {{ index + 1 }}
                </div>
                <span class="text-sm font-medium text-gray-700">{{ lesson.title }}</span>
              </div>
              <el-icon v-if="lesson.status === 'COMPLETED'" class="text-green-500 text-lg">
                <CircleCheckFilled />
              </el-icon>
            </div>
          </div>
        </div>

        <el-button type="primary" size="large" class="w-full font-bold shadow-md shadow-indigo-200"
          :disabled="!lmsStore.isAllLessonsCompleted" @click="openQuiz">
          <el-icon class="mr-2"><Medal /></el-icon>
          {{ lmsStore.isAllLessonsCompleted ? 'Làm bài kiểm tra (Quiz)' : 'Hãy hoàn thành các bài học trước' }}
        </el-button>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { useAffiliateLmsStore } from '../stores/lms.store';
import { type LessonProgressResponse } from '../services/lms.service';
import { ElMessage } from 'element-plus';
import { Back, VideoPlay, Check, CircleCheckFilled, Medal } from '@element-plus/icons-vue';

const route = useRoute();
const router = useRouter(); // Khởi tạo router
const courseId = Number(route.params.id);
const lmsStore = useAffiliateLmsStore();

const currentLesson = ref<LessonProgressResponse | null>(null);

onMounted(async () => {
  await lmsStore.fetchLessons(courseId);
  if (lmsStore.lessons.length > 0) {
    // Tự động chọn bài học đầu tiên chưa hoàn thành, hoặc bài 1
    const firstUnfinished = lmsStore.lessons.find(l => l.status !== 'COMPLETED');
    currentLesson.value = firstUnfinished || lmsStore.lessons[0] || null;
  }
});

// Hàm convert Youtube Link sang Embed URL
const getEmbedUrl = (url: string) => {
  if (!url) return '';
  const regExp = /^.*(youtu.be\/|v\/|u\/\w\/|embed\/|watch\?v=|&v=)([^#&?]*).*/;
  const match = url.match(regExp);
  return (match && match[2]!.length === 11) ? `https://www.youtube.com/embed/${match[2]}` : url;
};

// Hàm đánh dấu hoàn thành bài học
const handleCompleteLesson = async () => {
  if (!currentLesson.value) return;
  const success = await lmsStore.completeLesson(currentLesson.value.lesson_id);
  if (success) {
    ElMessage.success('Giỏi lắm! Hãy học bài tiếp theo nhé.');
    // Chuyển sang bài tiếp theo tự động
    const currentIndex = lmsStore.lessons.findIndex(l => l.lesson_id === currentLesson.value?.lesson_id);
    if (currentIndex < lmsStore.lessons.length - 1) {
      currentLesson.value = lmsStore.lessons[currentIndex + 1] || null;
    }
  }
};

// Hàm mở Quiz: Chỉ làm nhiệm vụ chuyển trang
const openQuiz = () => {
  router.push({ name: 'AffiliateQuizAttempt', params: { id: courseId } });
};
</script>