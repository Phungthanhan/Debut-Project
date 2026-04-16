<template>
  <div class="p-4 md:p-6 bg-gray-50 min-h-screen">
    <div class="mb-8">
      <h1 class="text-2xl font-bold text-gray-800">Thư viện Đào tạo 📚</h1>
      <p class="text-gray-500 text-sm mt-1">Hoàn thành các khóa học để mở khóa kỹ năng và nhận mã giới thiệu.</p>
    </div>

    <div v-loading="lmsStore.loadingCourses" class="grid grid-cols-1 md:grid-cols-3 gap-6">
      <el-card v-for="course in lmsStore.courses" :key="course.id" shadow="hover"
        class="rounded-xl border-0 cursor-pointer transition-transform hover:-translate-y-1 overflow-hidden"
        @click="$router.push({ name: 'AffiliateCourseDetail', params: { id: course.id } })">
        
        <div class="h-32 bg-indigo-50 flex items-center justify-center rounded-t-xl -m-5 mb-4 overflow-hidden relative group">
          <img
            v-if="getCourseImage(course)"
            :src="getCourseImage(course)"
            :alt="course.title"
            class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110"
          />
          <el-icon v-else class="text-5xl text-indigo-300">
            <Reading />
          </el-icon>
        </div>

        <h3 class="font-bold text-lg text-gray-800 truncate mt-2" :title="course.title">{{ course.title }}</h3>

        <div class="mt-4">
          <div class="flex justify-between text-xs text-gray-500 mb-1">
            <span>Tiến độ học tập</span>
            <span class="font-bold" :class="getProgressColorText(course.progress)">{{ course.progress }}</span>
          </div>
          <el-progress :percentage="parseInt(course.progress)" :color="getProgressColor(course.progress)"
            :show-text="false" :stroke-width="8" />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue';
import { useAffiliateLmsStore } from '../stores/lms.store';
import { Reading } from '@element-plus/icons-vue';

const lmsStore = useAffiliateLmsStore();
// 🌟 ĐÃ SỬA: Thêm thumbnail_url (từ @JsonProperty) và thumbnailUrl vào để hứng dữ liệu
const getCourseImage = (course: any) => {
  return course.thumbnail_url || course.thumbnailUrl || course.thumbnail || course.image_url || course.imageUrl || course.image || null;
};

onMounted(() => {
  lmsStore.fetchCourses();
});



const getProgressColor = (progress: string) => {
  const p = parseInt(progress);
  if (p === 100) return '#10b981'; // Xanh lá
  if (p > 0) return '#3b82f6'; // Xanh dương
  return '#e5e7eb'; // Xám
};

const getProgressColorText = (progress: string) => {
  const p = parseInt(progress);
  if (p === 100) return 'text-green-500';
  if (p > 0) return 'text-blue-500';
  return 'text-gray-400';
};
</script>

<style scoped>
/* Không cần thêm style gì phức tạp, Tailwind đã xử lý hết ở class trên HTML */
</style>