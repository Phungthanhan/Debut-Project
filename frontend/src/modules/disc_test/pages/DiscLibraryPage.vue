<script setup lang="ts">
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { useDiscClientStore } from "../stores/disc.store";
import DiscTestCard from "./components/DiscTestCard.vue";

const router = useRouter();
const store = useDiscClientStore();

onMounted(() => {
  store.fetchAvailableTemplates();
});

const handleSelectTest = (id: number) => {
  // Chuyển sang màn hình giới thiệu (Intro)
  router.push({ name: "DiscIntro", params: { id } });
};
</script>

<template>
  <div
    class="min-h-screen bg-gradient-to-br from-slate-50 via-white to-blue-50 py-12 px-4 sm:px-6 lg:px-8 font-sans transition-all duration-300"
  >
    <div class="max-w-7xl mx-auto">
      <div class="text-center mb-16 relative">
        <div
          class="absolute top-0 left-1/2 -translate-x-1/2 w-48 h-48 bg-blue-400 rounded-full mix-blend-multiply filter blur-[80px] opacity-20 animate-pulse"
        ></div>

        <h1
          class="relative text-4xl md:text-5xl lg:text-6xl font-extrabold text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600 mb-6 tracking-tight pb-2"
        >
          Thư viện Trắc nghiệm DISC
        </h1>
        <p
          class="relative text-gray-500 max-w-2xl mx-auto text-lg md:text-xl leading-relaxed"
        >
          Khám phá tính cách, điểm mạnh và xu hướng hành vi của bạn thông qua
          các bài test chuẩn hóa.
        </p>
      </div>

      <div
        class="mb-10 bg-white/80 backdrop-blur-md p-5 rounded-2xl shadow-sm border border-white/50 relative z-10 w-full"
      >
        <h2
          class="text-xl md:text-2xl font-bold text-gray-800 flex items-center gap-3"
        >
          <span
            class="w-2 h-8 bg-gradient-to-b from-blue-500 to-indigo-600 rounded-full inline-block"
          ></span>
          Danh sách bài test
        </h2>
      </div>

      <div
        v-if="store.loading"
        class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8"
      >
        <el-skeleton v-for="i in 3" :key="i" animated>
          <template #template>
            <div
              class="h-[340px] rounded-2xl bg-white p-5 border border-gray-100 shadow-sm flex flex-col justify-between"
            >
              <el-skeleton-item
                variant="image"
                class="w-full h-40 rounded-xl mb-5"
              />
              <div>
                <el-skeleton-item variant="h3" class="w-2/3 mb-3" />
                <el-skeleton-item variant="text" class="w-full mb-2" />
                <el-skeleton-item variant="text" class="w-4/5" />
              </div>
            </div>
          </template>
        </el-skeleton>
      </div>

      <div
        v-else-if="store.availableTemplates.length === 0"
        class="py-20 bg-white/60 backdrop-blur-sm rounded-3xl shadow-sm border border-gray-100 flex justify-center items-center"
      >
        <el-empty
          description="Hiện chưa có bài test nào khả dụng."
          :image-size="200"
        />
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
        <div
          v-for="item in store.availableTemplates"
          :key="item.id"
          class="transform transition-all duration-300 hover:-translate-y-2 hover:shadow-2xl rounded-2xl bg-white"
        >
          <DiscTestCard
            :template="item"
            @click="handleSelectTest"
            class="h-full rounded-2xl overflow-hidden cursor-pointer"
          />
        </div>
      </div>
    </div>
  </div>
</template>
