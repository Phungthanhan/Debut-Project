<script setup lang="ts">
import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useDiscClientStore } from '../stores/disc.store';
import DiscTestCard from './components/DiscTestCard.vue';
import { Search } from '@element-plus/icons-vue';

const router = useRouter();
const store = useDiscClientStore();

onMounted(() => {
  store.fetchAvailableTemplates();
});

const handleSelectTest = (id: number) => {
  // Chuyển sang màn hình giới thiệu (Intro)
  router.push({ name: 'DiscIntro', params: { id } });
};
</script>

<template>
  <div class="py-8">
    <div class="container mx-auto px-4 max-w-6xl">
      
      <div class="text-center mb-12">
        <h1 class="text-3xl md:text-4xl font-bold text-gray-800 mb-4">
          Thư viện Trắc nghiệm DISC
        </h1>
        <p class="text-gray-500 max-w-2xl mx-auto text-lg">
          Khám phá tính cách, điểm mạnh và xu hướng hành vi của bạn thông qua các bài test chuẩn hóa.
        </p>
      </div>

      <div class="flex justify-between items-center mb-8">
        <h2 class="text-xl font-bold text-gray-700">Danh sách bài test</h2>
        <div class="w-64">
          <el-input placeholder="Tìm kiếm bài test..." :prefix-icon="Search" />
        </div>
      </div>

      <div v-if="store.loading" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <el-skeleton v-for="i in 3" :key="i" animated>
          <template #template>
            <div class="h-64 rounded-xl bg-white p-4 border">
              <el-skeleton-item variant="image" style="height: 120px; width: 100%; border-radius: 8px" />
              <div class="mt-4">
                <el-skeleton-item variant="h3" style="width: 50%" />
                <el-skeleton-item variant="text" style="margin-top: 10px; width: 100%" />
                <el-skeleton-item variant="text" style="width: 80%" />
              </div>
            </div>
          </template>
        </el-skeleton>
      </div>

      <div v-else-if="store.availableTemplates.length === 0" class="py-12">
        <el-empty description="Hiện chưa có bài test nào khả dụng." />
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        <DiscTestCard 
          v-for="item in store.availableTemplates" 
          :key="item.id" 
          :template="item" 
          @click="handleSelectTest"
        />
      </div>

    </div>
  </div>
</template>