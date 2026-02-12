<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useDiscClientStore } from '../stores/disc.store';
import DiscTestCard from './components/DiscTestCard.vue';
import { Suitcase } from '@element-plus/icons-vue'; // Icon cặp táp cho công sở

const router = useRouter();
const store = useDiscClientStore();

onMounted(() => {
  store.fetchInternalTemplates();
});

const handleSelectTest = (id: number) => {
  // Vẫn chuyển sang trang Intro bình thường
  // Vì backend đã handle logic AccessLevel=Internal -> Full, nên intro không cần sửa nhiều
  router.push({ name: 'DiscIntro', params: { id } });
};
</script>

<template>
  <div class="py-8 bg-slate-50 min-h-full">
    <div class="container mx-auto px-4 max-w-6xl">
      
      <div class="bg-white p-8 rounded-xl shadow-sm border border-gray-100 mb-10 flex items-center gap-6">
        <div class="w-16 h-16 bg-blue-100 rounded-full flex items-center justify-center text-blue-600">
          <el-icon size="32"><Suitcase /></el-icon>
        </div>
        <div>
          <h1 class="text-2xl font-bold text-gray-800 mb-2">Cổng đánh giá nội bộ</h1>
          <p class="text-gray-500">
            Dành riêng cho nhân sự công ty. Các bài test dưới đây được miễn phí hoàn toàn phí mở khóa báo cáo.
          </p>
        </div>
      </div>

      <div v-if="store.loading" class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <el-skeleton v-for="i in 3" :key="i" animated :rows="3" />
      </div>

      <div v-else-if="store.internalTemplates.length === 0" class="py-12 text-center">
        <el-empty description="Hiện chưa có bài đánh giá nội bộ nào." />
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <DiscTestCard 
          v-for="item in store.internalTemplates" 
          :key="item.id" 
          :template="item" 
          :is-internal="true" 
          @click="handleSelectTest"
        />
      </div>

    </div>
  </div>
</template>