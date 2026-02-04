<script setup lang="ts">
import { useRouter } from 'vue-router';
const router = useRouter();
</script>

<template>
  <div class="focus-layout min-h-screen bg-gray-50 flex flex-col">
    <header class="h-16 bg-white shadow-sm flex items-center justify-between px-6 sticky top-0 z-50">
      <div class="flex items-center gap-2 select-none">
        <img src="https://element-plus.org/images/element-plus-logo.svg" alt="Logo" class="w-6 h-6" />
        <span class="font-bold text-gray-700">Đang làm bài thi</span>
      </div>
      
      <el-button link type="info" @click="router.push('/disc/library')">Thoát</el-button>
    </header>

    <main class="flex-grow container mx-auto p-4 max-w-4xl">
      <router-view />
    </main>
  </div>
</template>